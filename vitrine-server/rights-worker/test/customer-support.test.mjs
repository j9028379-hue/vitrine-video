import test from "node:test";
import assert from "node:assert/strict";

import { contract, server } from "./support.mjs";

function desk() {
  const host = server();
  const { sqlite } = host.env.DB;
  return {
    sqlite,
    set: (kind, target = "", message = null) => sqlite.prepare("INSERT INTO support_settings (kind, target, first_message) VALUES (?, ?, ?)").run(kind, target, message),
    read: () => host.call("GET", "/v2/support"),
  };
}

test("a new line changes the support at once, without identity, and keeps the history", async () => {
  const { set, read, sqlite } = desk();
  set("whatsapp", "22900000001");
  assert.deepEqual((await read()).body.support, { revision: 1, kind: "whatsapp", url: "https://wa.me/22900000001", promise: null });
  set("whatsapp", "22900000002", "Bonjour, j'ai une question & un problème");
  const url = new URL((await read()).body.support.url);
  assert.deepEqual([url.pathname, url.searchParams.get("text")], ["/22900000002", "Bonjour, j'ai une question & un problème"]);
  for (const [kind, target, expected] of [["link", "https://m.me/vitrine.example", "https://m.me/vitrine.example"], ["phone", "22900000001", "tel:+22900000001"], ["email", "aide@example.com", "mailto:aide@example.com"]]) {
    set(kind, target);
    assert.equal((await read()).body.support.url, expected);
  }
  assert.equal(sqlite.prepare("SELECT COUNT(*) n FROM support_settings").get().n, 5);
});

test("closed on purpose is different from not configured", async () => {
  const { set, read } = desk();
  assert.deepEqual([(await read()).status, (await read()).body.error], [503, "support_not_configured"]);
  set("off");
  assert.deepEqual([(await read()).status, (await read()).body.support], [200, null]);
});

test("typing mistakes are refused by the database, the rest is never sent to phones", async () => {
  const { set, read } = desk();
  for (const [kind, target] of [["whatsapp", "+22900000001"], ["whatsapp", "229 00 00 00 01"], ["whatsapp", "0022900000001"], ["whatsapp", ""], ["phone", "123"],
    ["link", "http://example.com"], ["link", "javascript:alert(1)"], ["link", "https://a b.com"], ["link", "https://me@example.com"], ["email", "aide"], ["off", "x"], ["sms", "22900000001"]]) {
    assert.throws(() => set(kind, target), /constraint/i, `${kind} ${target}`);
  }
  assert.throws(() => set("phone", "22900000001", "message"), /constraint/i);
  set("link", "https://example.com:8443/");
  assert.deepEqual([(await read()).status, (await read()).body.error], [503, "support_misconfigured"]);
});

test("the phrase can be changed, in both languages together", async () => {
  const { sqlite, read } = desk();
  const add = sqlite.prepare("INSERT INTO support_settings (kind, target, promise_fr, promise_en) VALUES ('whatsapp', '22900000001', ?, ?)");
  add.run("Nouvelle phrase", "New phrase");
  assert.deepEqual((await read()).body.support.promise, { fr: "Nouvelle phrase", en: "New phrase" });
  assert.throws(() => add.run("Une seule", null), /constraint/i);
  assert.throws(() => add.run("x".repeat(161), "ok"), /constraint/i);
});

test("support message matches the document", async () => {
  const { set, read } = desk();
  set("whatsapp", "22900000000");
  assert.deepEqual((await read()).body, contract.support.response);
  assert.equal(contract.support.path, "/v2/support");
});
