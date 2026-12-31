const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const vm = require("node:vm");

const html = fs.readFileSync("radar.html", "utf8");
function between(start, end) {
  const a = html.indexOf(start);
  const b = html.indexOf(end, a);
  assert.notEqual(a, -1, "missing source marker: " + start);
  assert.notEqual(b, -1, "missing source marker: " + end);
  return html.slice(a, b);
}
const validationSource = between("function realDate(", "let locked=false");
const mergeSource = between("function same(", "async function save()");
const core = vm.runInNewContext(validationSource + "\n" + mergeSource + "\n({realDate, valid, applyLocalChanges})");

const blank = () => ({ clients: [], promises: [], captures: [] });
const client = (id, name) => ({ id, name, company: "", notes: "", created: 1 });

test("rejects impossible calendar dates", () => {
  assert.equal(core.realDate("2026-02-31"), false);
  assert.equal(core.realDate("2024-02-29"), true);
  assert.equal(core.realDate("2026-13-01"), false);
});

test("validates imported promise dates strictly", () => {
  const data = blank();
  data.promises.push({id:"p1",title:"Call",clientId:"",due:"2026-02-31",owner:"You",details:"",done:false,created:1});
  assert.equal(core.valid(data, true), false);
  assert.equal(core.valid(data, false), true);
});

test("preserves independent concurrent additions", () => {
  const base = blank();
  const latest = blank(); latest.clients.push(client("a", "A"));
  const local = blank(); local.clients.push(client("b", "B"));
  const result = core.applyLocalChanges(latest, base, local);
  assert.deepEqual(Array.from(result.clients, x => x.id).sort(), ["a", "b"]);
});

test("applies a delete without removing a concurrent new record", () => {
  const base = blank(); base.clients.push(client("a", "A"));
  const latest = blank(); latest.clients.push(client("a", "A"), client("b", "B"));
  const local = blank();
  const result = core.applyLocalChanges(latest, base, local);
  assert.deepEqual(Array.from(result.clients, x => x.id), ["b"]);
});

test("rejects conflicting edits to the same record", () => {
  const base = blank(); base.clients.push(client("a", "A"));
  const latest = blank(); latest.clients.push(client("a", "changed in tab 2"));
  const local = blank(); local.clients.push(client("a", "changed in tab 1"));
  assert.throws(() => core.applyLocalChanges(latest, base, local), /conflict/);
});

test("rejects deleting a record changed in another tab", () => {
  const base = blank(); base.clients.push(client("a", "A"));
  const latest = blank(); latest.clients.push(client("a", "changed"));
  assert.throws(() => core.applyLocalChanges(latest, base, blank()), /conflict/);
});
