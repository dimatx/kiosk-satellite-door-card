package me.dimatx.ksdoor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import me.jxl.kiosk.plugins.PluginHost;

public final class DoorPluginTest {
    static final class Host implements PluginHost {
        Map<String, Object> card;
        Map<String, Object> subscription;
        String subscriptionKey;
        final Map<String, Map<String, Object>> states = new HashMap<>();
        final List<Map<String, Object>> calls = new ArrayList<>();
        CommandCallback serviceCallback;
        final CountDownLatch sent = new CountDownLatch(1);

        @Override public void publishCardData(String key, Map<String, Object> data) { card = data; }
        @Override public void haSubscribe(String key, Map<String, Object> message, CommandCallback callback) {
            subscriptionKey = key;
            subscription = message;
            callback.onResult(true, null, null);
        }
        @Override public void haUnsubscribe(String key) {}
        @Override public void executeCommand(String command, Map<String, Object> arguments, CommandCallback callback) {
            assert "getHaEntityState".equals(command);
            Map<String, Object> state = states.get(arguments.get("entityId"));
            callback.onResult(state != null, state, state == null ? "missing" : null);
        }
        @Override public void haCall(Map<String, Object> message, CommandCallback callback) {
            calls.add(message);
            serviceCallback = callback;
            sent.countDown();
        }
        @Override public void showWindow(String title, String message, String button) { throw new AssertionError("Unexpected window"); }
        @Override public void hideWindow() { throw new AssertionError("Unexpected window"); }
        @Override public void log(String message) {}
        @Override public void status(String message, boolean error) {}
    }

    static Map<String, Object> door(String label, String contact, String lock) {
        Map<String, Object> row = new HashMap<>();
        row.put("label", label);
        row.put("contact", contact);
        row.put("lock", lock);
        return row;
    }

    static Map<String, Object> settings(Map<String, Object>... doors) {
        return Collections.singletonMap("doors", Arrays.asList(doors));
    }

    static void event(DoorPlugin plugin, Host host, String result) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "event");
        payload.put("event", Collections.singletonMap("result", result));
        plugin.onEvent("ks.ha.subscription." + host.subscriptionKey, payload);
    }

    static Map<String, Object> state(String state) {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "available");
        result.put("state", state);
        return result;
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        Host host = new Host();
        DoorPlugin plugin = new DoorPlugin();
        plugin.start(host, settings(
                door("Front door", "binary_sensor.front", "lock.front"),
                door("Garage", "binary_sensor.garage", "lock.garage"),
                door("Porch", "", "lock.porch")));
        assert "warning".equals(host.card.get("severity"));
        assert "Connecting to Home Assistant".equals(host.card.get("summary"));
        assert Boolean.FALSE.equals(host.card.get("canLock"));
        plugin.execute("lockAll", Collections.emptyMap());
        assert Boolean.FALSE.equals(host.card.get("confirming"));
        assert host.calls.isEmpty();
        assert "render_template".equals(host.subscription.get("type"));
        assert ((String) host.subscription.get("template")).contains("states('lock.front')");

        event(plugin, host, "on|unlocked|off|unavailable|none|locked");
        assert "alert".equals(host.card.get("severity"));
        assert "Front door open".equals(host.card.get("summary"));
        List<Map<String, Object>> rows = (List<Map<String, Object>>) host.card.get("rows");
        assert "open".equals(rows.get(0).get("status"));
        assert "lock unavailable".equals(rows.get(1).get("status"));
        event(plugin, host, "on|unlocked|off|unlocked|none|unlocked");
        assert "Front door open\nGarage unlocked\n+1 more".equals(host.card.get("summary"));

        event(plugin, host, "off|locked|off|unavailable|none|locked");
        assert "warning".equals(host.card.get("severity"));
        assert "Garage unavailable".equals(host.card.get("summary"));
        event(plugin, host, "off|locked|off|locked|none|locked");
        assert "ok".equals(host.card.get("severity"));
        assert "All clear".equals(host.card.get("summary"));
        assert ((List<?>) host.card.get("rows")).isEmpty();
        event(plugin, host, "invalid");
        assert "warning".equals(host.card.get("severity"));
        plugin.execute("lockAll", Collections.emptyMap());
        assert host.calls.isEmpty();

        event(plugin, host, "on|unlocked|off|unknown|none|locked");
        host.states.put("lock.front", state("unlocked"));
        host.states.put("lock.garage", state("unavailable"));
        host.states.put("lock.porch", state("locked"));
        plugin.execute("confirmLockAll", Collections.emptyMap());
        assert host.calls.isEmpty();
        plugin.execute("lockAll", Collections.emptyMap());
        assert Boolean.TRUE.equals(host.card.get("confirming")) && host.calls.isEmpty();
        plugin.execute("cancelLockAll", Collections.emptyMap());
        assert Boolean.FALSE.equals(host.card.get("confirming"));
        plugin.execute("confirmLockAll", Collections.emptyMap());
        assert host.calls.isEmpty();
        plugin.execute("lockAll", Collections.emptyMap());
        assert Boolean.TRUE.equals(host.card.get("confirming"));
        plugin.execute("confirmLockAll", Collections.emptyMap());
        assert host.sent.await(5, TimeUnit.SECONDS);
        assert host.calls.size() == 1;
        Map<String, Object> call = host.calls.get(0);
        assert "lock".equals(call.get("domain")) && "lock".equals(call.get("service"));
        assert Collections.singletonList("lock.front").equals(((Map<?, ?>) call.get("target")).get("entity_id"));
        plugin.execute("lockAll", Collections.emptyMap());
        assert host.calls.size() == 1;
        assert Boolean.FALSE.equals(host.card.get("confirming"));
        host.serviceCallback.onResult(true, null, null);
        assert ((String) host.card.get("notice")).contains("1 unavailable");
        assert "alert".equals(host.card.get("severity"));

        plugin.onEvent("ks.ha.subscription." + host.subscriptionKey, Collections.singletonMap("type", "disconnected"));
        assert "warning".equals(host.card.get("severity"));
        rows = (List<Map<String, Object>>) host.card.get("rows");
        assert rows.isEmpty();
        plugin.execute("lockAll", Collections.emptyMap());
        assert host.calls.size() == 1;

        plugin.configure(settings(door("Bad", "binary_sensor.a", ""), door("Duplicate", "binary_sensor.a", "")));
        assert "warning".equals(host.card.get("severity"));
        assert ((String) host.card.get("summary")).contains("Check door");

        List<Map<String, Object>> many = new ArrayList<>();
        List<String> readings = new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            many.add(door("Door " + i, "binary_sensor.door_" + i, "lock.door_" + i));
            readings.add("off");
            readings.add("locked");
        }
        plugin.configure(Collections.singletonMap("doors", many));
        event(plugin, host, String.join("|", readings));
        assert "ok".equals(host.card.get("severity"));
        assert ((List<?>) host.card.get("rows")).isEmpty();
        readings.set(46, "on");
        readings.set(47, "unlocked");
        event(plugin, host, String.join("|", readings));
        assert "Door 23 open".equals(host.card.get("summary"));
        assert ((List<?>) host.card.get("rows")).size() == 1;
        for (int i = 0; i < 3; i++) readings.set(i * 2, "on");
        event(plugin, host, String.join("|", readings));
        assert ((List<?>) host.card.get("rows")).size() == 4;
        assert Boolean.TRUE.equals(host.card.get("hasNextPage"));
        plugin.execute("nextDoorPage", Collections.emptyMap());
        assert Integer.valueOf(1).equals(host.card.get("page"));
        assert Boolean.TRUE.equals(host.card.get("hasPreviousPage"));
        readings.set(46, "off");
        readings.set(47, "locked");
        event(plugin, host, String.join("|", readings));
        assert Integer.valueOf(0).equals(host.card.get("page"));
        many.add(door("Door 24", "binary_sensor.door_24", ""));
        plugin.configure(Collections.singletonMap("doors", many));
        assert "Select up to 24 doors".equals(host.card.get("summary"));
        plugin.stop();
    }
}
