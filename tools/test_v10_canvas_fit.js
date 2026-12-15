#!/usr/bin/env node
"use strict";

const assert = require("node:assert/strict");
const fs = require("node:fs");
const vm = require("node:vm");

const htmlPath = "vitrine-video-app/src/main/assets/mockup/v10/index.html";
const html = fs.readFileSync(htmlPath, "utf8");
const start = html.indexOf("  function calculateCanvasFit(");
const end = html.indexOf("\n  function fitDevice()", start);
assert(start >= 0 && end > start, "Could not locate production canvas-fit function");
const functionSource = html.slice(start, end).trim();
const calculateCanvasFit = vm.runInNewContext(
  `const CANVAS_W = 412, CANVAS_H = 892; ${functionSource}; calculateCanvasFit;`,
  {}
);

const cases = [
  { name: "compact portrait", width: 360, height: 800, insets: { top: 24, right: 0, bottom: 24, left: 0 } },
  { name: "standard portrait", width: 393, height: 873, insets: { top: 28, right: 0, bottom: 24, left: 0 } },
  { name: "wide portrait with cutout", width: 432, height: 960, insets: { top: 30, right: 10, bottom: 28, left: 10 } },
  { name: "short window", width: 360, height: 640, insets: { top: 24, right: 0, bottom: 24, left: 0 } },
  { name: "oversized WebView report", width: 980, height: 2000, insets: { top: 0, right: 0, bottom: 0, left: 0 } },
];

for (const testCase of cases) {
  const fit = calculateCanvasFit(testCase.width, testCase.height, testCase.insets, true, false);
  const x = (testCase.width - fit.holderWidth) / 2 + fit.offsetX;
  const y = (testCase.height - fit.holderHeight) / 2 + fit.offsetY;
  const epsilon = 0.02;
  assert(fit.isTouch, `${testCase.name}: native bridge must select touch/native layout`);
  assert(fit.scale > 0 && fit.scale <= 1, `${testCase.name}: scale must be positive and never magnify`);
  assert(x >= testCase.insets.left - epsilon, `${testCase.name}: left edge intrudes into safe inset`);
  assert(y >= testCase.insets.top - epsilon, `${testCase.name}: top edge intrudes into safe inset`);
  assert(x + fit.holderWidth <= testCase.width - testCase.insets.right + epsilon, `${testCase.name}: right edge exceeds safe viewport`);
  assert(y + fit.holderHeight <= testCase.height - testCase.insets.bottom + epsilon, `${testCase.name}: bottom edge exceeds safe viewport`);
  if (testCase.name === "oversized WebView report") {
    assert.equal(fit.scale, 1, "oversized layout viewport must not enlarge the reference canvas");
  }
  console.log(`PASS ${testCase.name}: scale=${fit.scale.toFixed(4)}, ${fit.holderWidth.toFixed(1)}x${fit.holderHeight.toFixed(1)} CSS px, safe=${fit.safeW}x${fit.safeH}`);
}
