const assert = require("node:assert/strict");
const { readFileSync } = require("node:fs");
const { join } = require("node:path");
const { test } = require("node:test");

const root = join(__dirname, "..");
const manifest = JSON.parse(readFileSync(join(root, "kiosk-satellite-plugin.json")));
const summary = JSON.parse(readFileSync(join(root, "assets", "cards", "door.json")));
const settings = manifest.dashboard.cards[0].settings;

function appearance({ config = {}, healthy = false, alert = [], warning = [], doors = [{}] }) {
  const vars = { config, healthy, alert, warning, doors, skin: { text: "text", muted: "muted" } };
  const evaluate = (expression) => Function(...Object.keys(vars), "len", `return (${expression.slice(1)});`)(
    ...Object.values(vars), (value) => value.length
  );
  vars.green = evaluate(summary.let.green);
  vars.red = evaluate(summary.let.red);
  vars.colored = evaluate(summary.let.colored);
  const children = summary.child.children;
  return {
    card: evaluate(summary.fill),
    icon: evaluate(children[0].fill),
    count: evaluate(children[1].color),
    label: evaluate(children[2].children[0].color),
    text: evaluate(children[2].children[1].color),
    detail: evaluate(children[2].children[2].color),
  };
}

test("existing cards retain their full-card defaults", () => {
  for (const key of ["healthy_background", "alert_background"]) {
    assert.equal(settings.find((setting) => setting.key === key).default, "full");
  }
  assert.equal(appearance({ healthy: true }).card, "#174C35");
  assert.equal(appearance({ alert: [{}] }).card, "#842029");
});

test("card title defaults to the mode and accepts a custom name", () => {
  const setting = settings.find((item) => item.key === "title");
  assert.equal(setting.type, "text");
  assert.equal(setting.default, "");
  const expression = summary.child.children[2].children[0].text.slice(1);
  const title = Function("config", "mode", `return (${expression});`);
  assert.equal(title({}, "open"), "Doors");
  assert.equal(title({ title: "" }, "locks"), "Locks");
  assert.equal(title({}, "combined"), "Doors and locks");
  assert.equal(title({ title: "Windows" }, "open"), "Windows");
  assert.equal(title({ title: "Gates" }, "combined"), "Gates");
});

test("icon-only alert uses neutral text even with a concurrent warning", () => {
  const result = appearance({
    config: { alert_background: "icon" }, alert: [{}], warning: [{}],
  });
  assert.deepEqual(result, {
    card: null, icon: "#842029", count: "text", label: "muted",
    text: "text", detail: "text",
  });
});

test("green icon and amber warnings remain independent of alert setting", () => {
  const green = appearance({ config: { healthy_background: "icon", alert_background: "icon" }, healthy: true });
  assert.equal(green.card, null);
  assert.equal(green.icon, "#174C35");
  assert.equal(green.text, "text");
  const warning = appearance({ config: { alert_background: "icon" }, warning: [{}] });
  assert.equal(warning.card, "#624410");
  assert.equal(warning.text, "#FFFFFF");
});

function summaryText({ mode = "locks", doors, alert = [], warning = [], unlocked = [], states = {} }) {
  const vars = {
    mode, doors, alert, warning, unlocked,
    len: (value) => value.length,
    filter: (values, predicate) => values.filter(predicate),
    contains: (values, value) => values.includes(value),
    slice: (value, start, end) => value.slice(start, end),
    map: (values, fn) => values.map(fn),
    join: (values, separator) => values.join(separator),
    str: String,
    state: (entity) => states[entity],
  };
  const evaluate = (expression) => Function(...Object.keys(vars), `return (${expression.slice(1)});`)(
    ...Object.values(vars)
  );
  for (const key of ["more", "alert_names", "warning_names", "transition_names", "issue_names"]) {
    vars[key] = evaluate(summary.let[key]);
  }
  const block = summary.child.children[2].children[2];
  return { items: evaluate(block.items), text: evaluate(block.text) };
}

test("fit-aware summary orders and deduplicates alerts, warnings and transitions", () => {
  const garage = { label: "Garage interior", lock: "garage" };
  const front = { label: "Front", lock: "front" };
  const side = { label: "Side", lock: "side" };
  const result = summaryText({
    doors: [side, front, garage], alert: [garage], warning: [garage, front],
    unlocked: [garage, side], states: { garage: "jammed", front: "unavailable", side: "locking" },
  });
  assert.deepEqual(result.items, ["Garage interior jammed", "Front lock unavailable", "Side locking"]);
  assert.equal(result.text, result.items.join(", "));
  assert.deepEqual(summaryText({ doors: [front], states: { front: "locked" } }),
    { items: [], text: "All locked" });
});

test("fit-aware summary keeps full names and all 24 configured issues", () => {
  const doors = Array.from({ length: 24 }, (_, i) => ({ label: `Long door name ${i} beyond twenty-four characters`, lock: `lock${i}` }));
  const result = summaryText({ doors, alert: doors });
  assert.equal(result.items.length, 24);
  assert.equal(result.items[0], doors[0].label);
  assert.equal(result.items[23], doors[23].label);
});

test("oversized imported configurations retain the total issue count", () => {
  const doors = Array.from({ length: 25 }, (_, i) => ({ label: `Door ${i}`, lock: `lock${i}` }));
  assert.deepEqual(summaryText({ doors, alert: doors }), { items: [], text: "Door 0 and 24 more" });
});
