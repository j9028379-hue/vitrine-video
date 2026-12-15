#!/usr/bin/env node
"use strict";

const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const { JSDOM, VirtualConsole } = require("jsdom");

const root = path.resolve(__dirname, "..");
const mockupDir = path.join(root, "vitrine-video-app/src/main/assets/mockup/v10");
const htmlPath = path.join(mockupDir, "index.html");
const bridgePath = path.join(mockupDir, "android-v10-bridge.js");
const bridgeSource = fs.readFileSync(bridgePath, "utf8");
const bridgeTag = '<script src="android-v10-bridge.js" defer></script>';
let html = fs.readFileSync(htmlPath, "utf8");
assert.ok(html.includes(bridgeTag), "the official page must include the Android bridge");
// Inline the exact production bridge in jsdom: resource loading is disabled, but
// its actual initialization and callbacks still execute against the real page.
html = html.replace(bridgeTag, () => `<script>${bridgeSource}</script>`);

const nativeCameraCalls = [];
const jsErrors = [];
const virtualConsole = new VirtualConsole();
virtualConsole.on("jsdomError", (error) => jsErrors.push(error));

const dom = new JSDOM(html, {
  url: "https://appassets.vitrinevideo.local/mockup/v10/index.html#s-guide-intro",
  runScripts: "dangerously",
  pretendToBeVisual: true,
  virtualConsole,
  beforeParse(window) {
    window.VitrineAndroid = {
      openSceneCamera(sceneIndex) { nativeCameraCalls.push(sceneIndex); },
      onWebReady() { window.__nativeWebReady = true; },
    };
    window.matchMedia = () => ({ matches: true, addEventListener() {}, removeEventListener() {} });
    window.scrollTo = () => {};
    window.HTMLMediaElement.prototype.load = function () {};
    window.HTMLMediaElement.prototype.play = function () { return Promise.resolve(); };
    window.HTMLMediaElement.prototype.pause = function () {};
  },
});

function assertNoMockRecording() {
  const { document, __vitrineOfficial: ui } = dom.window;
  assert.equal(ui.flow.stage, "guide", "native capture must leave the WebView in guide state");
  assert.equal(ui.flow.timer, null, "the simulated recording interval must not start");
  assert.equal(document.querySelector("#flow-time"), null, "mock recording timer UI must not render");
  assert.equal(document.querySelector(".rec"), null, "mock recording screen must not render");
}

(async () => {
  try {
    await new Promise((resolve) => setTimeout(resolve, 0));
    const { window } = dom;
    const { document } = window;

    assert.deepEqual(jsErrors, [], "the UI and bridge must initialize without JavaScript errors");
    assert.ok(window.__vitrineOfficial, "the official UI state must be exported from its declaring scope");
    assert.ok(window.VitrineNativeCallback, "the Android bridge must register its callbacks");
    assert.equal(window.__nativeWebReady, true, "the bridge must signal WebView readiness");

    // Enter the actual capture screen from the guide introduction and use its
    // visible Start button, not a helper function or a source-text assertion.
    document.querySelector("#guide-intro-next").click();
    assert.equal(window.__vitrineOfficial.flow.scene, 0);
    document.querySelector("#flow-start").click();
    assert.deepEqual(nativeCameraCalls, [0], "scene 1 Start must invoke the native CameraX entry");
    assertNoMockRecording();

    // This is the same JS callback MainActivity invokes after native camera
    // validation/review returns to a scene guide.
    window.VitrineNativeCallback.goToSceneGuide(1);
    assert.equal(window.__vitrineOfficial.flow.scene, 1, "native validation return must select scene 2");
    assert.equal(window.__vitrineOfficial.flow.stage, "guide");
    assert.ok(document.querySelector("#flow-start"), "the next scene's real Start button must be rendered");
    document.querySelector("#flow-start").click();
    assert.deepEqual(nativeCameraCalls, [0, 1], "scene 2 Start must also invoke native camera capture");
    assertNoMockRecording();
    assert.deepEqual(jsErrors, [], "the full two-scene interaction must remain error-free");

    console.log("PASS: UI + Android bridge initialize, scene 1 and scene 2 call native capture, native guide return works, and no mock recording timer/UI appears.");
  } finally {
    dom.window.close();
  }
})().catch((error) => {
  console.error(error);
  process.exitCode = 1;
});
