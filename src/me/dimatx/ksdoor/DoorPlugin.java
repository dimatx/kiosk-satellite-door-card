package me.dimatx.ksdoor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import me.jxl.kiosk.plugins.KioskPlugin;
import me.jxl.kiosk.plugins.PluginHost;

public final class DoorPlugin implements KioskPlugin {
    private static final Pattern CONTACT = Pattern.compile("binary_sensor\\.[a-z0-9_]+");
    private static final Pattern LOCK = Pattern.compile("lock\\.[a-z0-9_]+");
    private static final int MAX_DOORS = 24;
    private static final int PAGE_SIZE = 3;

    private volatile PluginHost host;
    private ScheduledExecutorService checks;
    private final List<Door> doors = new ArrayList<>();
    private String subscription;
    private volatile String issue;
    private String notice = "";
    private volatile int generation;
    private boolean locking;
    private boolean confirmationPending;
    private long confirmDeadline;
    private int page;
    private int pageCount = 1;

    private static final class Door {
        final String label;
        final String contact;
        final String lock;
        String contactState = "unknown";
        String lockState = "unknown";

        Door(String label, String contact, String lock) {
            this.label = label;
            this.contact = contact;
            this.lock = lock;
        }
    }

    @Override public synchronized void start(PluginHost host, Map<String, Object> settings) {
        this.host = host;
        checks = Executors.newSingleThreadScheduledExecutor();
        configure(settings);
    }

    @Override public synchronized void configure(Map<String, Object> settings) {
        int current = ++generation;
        if (subscription != null) {
            host.haUnsubscribe(subscription);
            subscription = null;
        }
        doors.clear();
        locking = false;
        confirmationPending = false;
        page = 0;
        notice = "";
        issue = null;
        Object value = settings.get("doors");
        if (!(value instanceof List)) {
            issue = "Configure doors in Plugin Manager";
        } else {
            List<?> rows = (List<?>) value;
            if (rows.isEmpty()) issue = "Configure doors in Plugin Manager";
            else if (rows.size() > MAX_DOORS) issue = "Select up to 24 doors";
            else {
                Set<String> used = new HashSet<>();
                for (Object valueRow : rows) {
                    if (!(valueRow instanceof Map)) {
                        issue = "Check door settings";
                        break;
                    }
                    Map<?, ?> row = (Map<?, ?>) valueRow;
                    String label = string(row.get("label")).trim();
                    String contact = string(row.get("contact")).trim();
                    String lock = string(row.get("lock")).trim();
                    if (label.isEmpty() || (contact.isEmpty() && lock.isEmpty())
                            || (!contact.isEmpty() && (!CONTACT.matcher(contact).matches() || !used.add(contact)))
                            || (!lock.isEmpty() && (!LOCK.matcher(lock).matches() || !used.add(lock)))) {
                        issue = "Check door names and entity selections";
                        break;
                    }
                    doors.add(new Door(label, contact, lock));
                }
            }
        }
        if (issue != null) {
            doors.clear();
            publish();
            return;
        }
        issue = "Connecting to Home Assistant";
        publish();
        String key = "doors" + current;
        subscription = key;
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("type", "render_template");
        message.put("template", template());
        host.haSubscribe(key, message, (ok, data, error) -> {
            synchronized (this) {
                if (host == null || current != generation || ok) return;
                issue = "Home Assistant subscription failed";
                notice = "Unable to monitor doors: " + error;
                publish();
            }
        });
    }

    private String template() {
        List<String> expressions = new ArrayList<>();
        for (Door door : doors) {
            expressions.add(door.contact.isEmpty() ? "'none'" : "states('" + door.contact + "')");
            expressions.add(door.lock.isEmpty() ? "'none'" : "states('" + door.lock + "')");
        }
        return "{{ [" + String.join(", ", expressions) + "] | join('|') }}";
    }

    @Override public synchronized void onEvent(String event, Map<String, Object> payload) {
        if (host == null || subscription == null || !event.equals("ks.ha.subscription." + subscription)) return;
        String type = string(payload.get("type"));
        if ("event".equals(type)) {
            Object result = map(payload.get("event")).get("result");
            if (!(result instanceof String)) {
                issue = "Invalid Home Assistant response";
            } else {
                String[] states = ((String) result).split("\\|", -1);
                if (states.length != doors.size() * 2) {
                    issue = "Invalid Home Assistant response";
                } else {
                    issue = null;
                    for (int i = 0; i < doors.size(); i++) {
                        doors.get(i).contactState = states[i * 2];
                        doors.get(i).lockState = states[i * 2 + 1];
                    }
                }
            }
        } else if ("disconnected".equals(type) || "resubscribed".equals(type)) {
            issue = "Connecting to Home Assistant";
        } else if ("ended".equals(type) || "overflow".equals(type) || "too_large".equals(type)) {
            issue = "Door monitoring unavailable";
        } else {
            return;
        }
        publish();
    }

    @Override public synchronized void execute(String command, Map<String, Object> arguments) {
        if ("nextDoorPage".equals(command) || "previousDoorPage".equals(command)) {
            if (!confirmationPending) {
                page = Math.max(0, Math.min(pageCount - 1, page + ("nextDoorPage".equals(command) ? 1 : -1)));
                publish();
            }
            return;
        }
        if ("cancelLockAll".equals(command)) {
            confirmationPending = false;
            notice = "";
            publish();
            return;
        }
        if ("confirmLockAll".equals(command)) {
            if (host == null || !confirmationPending || System.nanoTime() > confirmDeadline) {
                confirmationPending = false;
                if (host != null) {
                    notice = "Confirmation expired; try again";
                    publish();
                }
                return;
            }
            confirmationPending = false;
            beginLockAll();
            return;
        }
        if (!"lockAll".equals(command)) return;
        if (host == null || issue != null || locking) {
            notice = locking ? "A lock request is already in progress" : "Cannot lock: door monitoring unavailable";
            publish();
            return;
        }
        boolean hasLocks = false;
        for (Door door : doors) if (!door.lock.isEmpty()) hasLocks = true;
        if (!hasLocks) {
            notice = "No locks configured";
            publish();
            return;
        }
        confirmationPending = true;
        confirmDeadline = System.nanoTime() + 30_000_000_000L;
        long deadline = confirmDeadline;
        checks.schedule(() -> expireConfirmation(deadline), 30, TimeUnit.SECONDS);
        notice = "";
        publish();
    }

    private synchronized void expireConfirmation(long deadline) {
        if (host == null || !confirmationPending || confirmDeadline != deadline) return;
        confirmationPending = false;
        notice = "Confirmation expired; try again";
        publish();
    }

    private void beginLockAll() {
        if (host == null || issue != null || locking) {
            notice = "Cannot lock: door monitoring unavailable";
            publish();
            return;
        }
        List<String> locks = new ArrayList<>();
        for (Door door : doors) if (!door.lock.isEmpty()) locks.add(door.lock);
        if (locks.isEmpty()) {
            notice = "No locks configured";
            publish();
            return;
        }
        locking = true;
        notice = "Checking locks";
        publish();
        checkLocks(generation, locks, 0, new ArrayList<>(), 0);
    }

    private synchronized void checkLocks(int current, List<String> locks, int index, List<String> targets, int unknown) {
        if (host == null || current != generation) return;
        if (issue != null) {
            finish("Cannot lock: door monitoring unavailable", true);
            return;
        }
        if (index == locks.size()) {
            if (targets.isEmpty()) {
                finish(unknown > 0 ? "No known unlocked locks; " + unknown + " unavailable" : "No unlocked locks", unknown > 0);
                return;
            }
            Map<String, Object> call = new LinkedHashMap<>();
            call.put("type", "call_service");
            call.put("domain", "lock");
            call.put("service", "lock");
            call.put("target", Collections.singletonMap("entity_id", targets));
            int skipped = unknown;
            host.haCall(call, (ok, data, error) -> {
                synchronized (this) {
                    if (host == null || current != generation) return;
                    if (!ok) finish("Lock request failed: " + error, true);
                    else finish("Lock requested; waiting for lock states" + (skipped > 0 ? " \u00b7 " + skipped + " unavailable" : ""), skipped > 0);
                }
            });
            return;
        }
        String id = locks.get(index);
        host.executeCommand("getHaEntityState", Collections.singletonMap("entityId", id), (ok, data, error) -> {
            synchronized (this) {
                if (host == null || current != generation) return;
                Map<?, ?> result = map(data);
                String state = string(result.get("state"));
                boolean available = ok && "available".equals(result.get("status"));
                int nextUnknown = unknown;
                if (available && "unlocked".equals(state)) targets.add(id);
                else if (!available || !"locked".equals(state)) nextUnknown++;
                int remainingUnknown = nextUnknown;
                checks.schedule(() -> checkLocks(current, locks, index + 1, targets, remainingUnknown),
                        130, TimeUnit.MILLISECONDS);
            }
        });
    }

    private void finish(String message, boolean error) {
        locking = false;
        notice = message;
        host.status(message, error);
        publish();
    }

    private void publish() {
        if (host == null) return;
        List<Map<String, Object>> rows = new ArrayList<>();
        List<String> alerts = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        for (Door door : doors) {
            boolean open = !door.contact.isEmpty() && "on".equals(door.contactState);
            boolean unlocked = !door.lock.isEmpty() && "unlocked".equals(door.lockState);
            boolean contactUnknown = !door.contact.isEmpty()
                    && !"on".equals(door.contactState) && !"off".equals(door.contactState);
            boolean lockUnknown = !door.lock.isEmpty()
                    && !"locked".equals(door.lockState) && !"unlocked".equals(door.lockState);
            String contactProblem = "unavailable".equals(door.contactState) ? "unavailable" : "unknown";
            String lockProblem = "unavailable".equals(door.lockState) ? "unavailable" : "unknown";
            String status = open ? "open" : unlocked ? "unlocked"
                    : contactUnknown ? "contact " + contactProblem
                    : lockUnknown ? "lock " + lockProblem
                    : !door.contact.isEmpty() && !door.lock.isEmpty() ? "closed \u00b7 locked"
                    : !door.contact.isEmpty() ? "closed" : "locked";
            if (open || unlocked) alerts.add(door.label + " " + status);
            if (contactUnknown || lockUnknown) {
                warnings.add(door.label + " " + (contactUnknown ? contactProblem : lockProblem));
                if (open || unlocked) {
                    status += contactUnknown ? " \u00b7 contact " + contactProblem : " \u00b7 lock " + lockProblem;
                }
                if (contactUnknown && lockUnknown) {
                    status += " \u00b7 lock " + lockProblem;
                }
            }
            Map<String, Object> row = new HashMap<>();
            row.put("label", door.label);
            row.put("status", issue == null ? status : "unknown");
            row.put("severity", issue != null ? "warning" : open || unlocked ? "alert" : contactUnknown || lockUnknown ? "warning" : "ok");
            row.put("entity", open || contactUnknown || door.lock.isEmpty() ? door.contact : door.lock);
            if (issue == null && (open || unlocked || contactUnknown || lockUnknown)) rows.add(row);
        }
        String severity = !alerts.isEmpty() && issue == null ? "alert"
                : issue != null || !warnings.isEmpty() ? "warning" : "ok";
        String summary = issue != null ? issue : !alerts.isEmpty() ? summarize(alerts)
                : !warnings.isEmpty() ? summarize(warnings) : "All clear";
        Map<String, Object> data = new HashMap<>();
        data.put("severity", severity);
        data.put("summary", summary);
        data.put("monitoringIssue", issue != null);
        data.put("rows", rows);
        pageCount = Math.max(1, (rows.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.min(page, pageCount - 1);
        data.put("page", page);
        data.put("hasIssues", !rows.isEmpty());
        data.put("hasPreviousPage", page > 0);
        data.put("hasNextPage", page + 1 < pageCount);
        data.put("notice", notice);
        data.put("hasLocks", doors.stream().anyMatch(d -> !d.lock.isEmpty()));
        data.put("locking", locking);
        data.put("canLock", issue == null && !locking);
        data.put("confirming", confirmationPending);
        host.publishCardData("doors", data);
    }

    private static String summarize(List<String> values) {
        int shown = Math.min(values.size(), 2);
        return String.join("\n", values.subList(0, shown))
                + (values.size() > shown ? "\n+" + (values.size() - shown) + " more" : "");
    }

    private static String string(Object value) { return value instanceof String ? (String) value : ""; }
    private static Map<?, ?> map(Object value) { return value instanceof Map ? (Map<?, ?>) value : Collections.emptyMap(); }

    @Override public synchronized void stop() {
        generation++;
        host = null;
        subscription = null;
        confirmationPending = false;
        checks.shutdownNow();
        doors.clear();
    }
}
