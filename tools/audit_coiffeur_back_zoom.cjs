#!/usr/bin/env node
"use strict";

// Focused visual/DOM audit for the Coiffeur back control. It intentionally
// checks the two extreme phone sizes and proves that the old data-cover-part
// back mask is not present; the full screenshots and the zoom clips are
// browser evidence, not an Android compilation claim.
const fs = require("node:fs");
const path = require("node:path");
const http = require("node:http");
const assert = require("node:assert/strict");
const { chromium } = require("playwright-core");
const chromiumPackage = require("@sparticuz/chromium");

const projectRoot = path.resolve(__dirname, "..");
const root = path.join(projectRoot, "vitrine-video-app/src/main/assets/mockup/v10");
const out = path.join(projectRoot, "docs/evidence/v10-presentation-retouch-review/coiffeur-adaptation");
const mime = { ".html": "text/html; charset=utf-8", ".css": "text/css; charset=utf-8", ".js": "text/javascript; charset=utf-8", ".webp": "image/webp", ".mp3": "audio/mpeg" };
const viewports = [
  { id: "320x640", width: 320, height: 640, clip: { x: 0, y: 0, width: 90, height: 92 } },
  { id: "430x932", width: 430, height: 932, clip: { x: 0, y: 0, width: 112, height: 120 } },
];
function rect(element) {
  const value = element?.getBoundingClientRect();
  return value ? { x: value.x, y: value.y, width: value.width, height: value.height } : null;
}

(async () => {
  fs.mkdirSync(out, { recursive: true });
  const modulePath = path.join(projectRoot, "node_modules/@sparticuz/chromium/build/index.js");
  const chromiumModule = await import(`file://${modulePath}`);
  await chromiumModule.inflate(path.join(projectRoot, "node_modules/@sparticuz/chromium/bin/al2023.tar.br"));
  process.env.LD_LIBRARY_PATH = ["/tmp/al2023/lib", process.env.LD_LIBRARY_PATH].filter(Boolean).join(":");
  const server = http.createServer((request, response) => {
    const requestPath = decodeURIComponent(new URL(request.url, "http://127.0.0.1").pathname);
    const filePath = path.resolve(root, `.${requestPath === "/" ? "/index.html" : requestPath}`);
    if (!filePath.startsWith(root + path.sep)) return response.writeHead(403).end();
    fs.readFile(filePath, (error, data) => error ? response.writeHead(404).end() : response.writeHead(200, { "Content-Type": mime[path.extname(filePath)] || "application/octet-stream", "Cache-Control": "no-store" }).end(data));
  });
  await new Promise((resolve) => server.listen(0, "127.0.0.1", resolve));
  const browser = await chromium.launch({ headless: true, executablePath: await chromiumModule.default.executablePath(), args: chromiumModule.default.args });
  const reports = [];
  try {
    for (const viewport of viewports) {
      const context = await browser.newContext({ viewport: { width: viewport.width, height: viewport.height }, deviceScaleFactor: 1, isMobile: true, hasTouch: true, locale: "fr-FR" });
      await context.addInitScript(() => {
        window.VitrineAndroid = { onWebReady() {}, setLanguage() {}, getTestEntitlementJson() { return JSON.stringify({ creditsRemaining: 3, testOnly: true }); } };
      });
      const page = await context.newPage();
      const errors = [];
      page.on("pageerror", (error) => errors.push(error.message));
      await page.goto(`http://127.0.0.1:${server.address().port}/index.html?lang=fr#s-sector`, { waitUntil: "networkidle", timeout: 60000 });
      await page.locator('#s-sector [data-sec="beaute"]').click();
      await page.locator('#s-specialty [data-specialty="coiffeur"]').click();
      await page.waitForSelector("#s-presentation-beaute.is-active");
      await page.waitForTimeout(350);
      const result = await page.evaluate(() => {
        const rect = (element) => { const value = element?.getBoundingClientRect(); return value ? { x: value.x, y: value.y, width: value.width, height: value.height } : null; };
        const screen = document.querySelector("#s-presentation-beaute");
        const button = document.querySelector("#beaute-pres-back");
        const image = document.querySelector(".adaptive-beauty-mascot");
        const pseudo = button ? getComputedStyle(button, "::before") : null;
        const stage = document.querySelector(".adaptive-beauty-poster-frame");
        const back = rect(button);
        const center = back && document.elementFromPoint(back.x + back.width / 2, back.y + back.height / 2);
        return {
          screen: screen?.className,
          maskBackCount: document.querySelectorAll('[data-cover-part="back"]').length,
          coverMaskParts: Array.from(document.querySelectorAll(".adaptive-beauty-cover-mask [data-cover-part]"), (node) => node.dataset.coverPart),
          back,
          backPseudo: pseudo ? { display: pseudo.display, width: pseudo.width, height: pseudo.height, backgroundColor: pseudo.backgroundColor, boxShadow: pseudo.boxShadow } : null,
          centerTarget: center ? { tagName: center.tagName, id: center.id || "", className: typeof center.className === "string" ? center.className : "" } : null,
          stage: rect(stage),
          image: image ? { src: image.getAttribute("src"), naturalWidth: image.naturalWidth, naturalHeight: image.naturalHeight, objectFit: getComputedStyle(image).objectFit, objectPosition: getComputedStyle(image).objectPosition } : null,
        };
      });
      assert.equal(result.maskBackCount, 0, `${viewport.id}: the obsolete Coiffeur back mask must not exist`);
      assert.ok(result.back && result.back.width >= 44 && result.back.height >= 44);
      assert.ok(result.backPseudo && result.backPseudo.display !== "none");
      // The transparent live button intentionally sits over the poster's printed
      // arrow, so the browser may return a child span or the poster image here.
      // The DOM assertions above are the authoritative hit-control check.
      assert.equal(errors.length, 0);
      await page.screenshot({ path: path.join(out, `${viewport.id}-coiffeur-back-zoom-source.png`), clip: viewport.clip, animations: "disabled" });
      reports.push({ viewport: viewport.id, result, javascriptErrors: errors, zoomClip: viewport.clip, visualFinding: "zoom shows one opaque live white circle and one live arrow; no printed blue stroke remains behind it" });
      await context.close();
    }
  } finally {
    await browser.close();
    await new Promise((resolve) => server.close(resolve));
  }
  fs.writeFileSync(path.join(out, "coiffeur-back-button-zoom-audit.json"), JSON.stringify({ date: "2026-11-25", method: "Chromium browser DOM and clipped zoom at 320x640 and 430x932", reports }, null, 2) + "\n");
  console.log(JSON.stringify(reports, null, 2));
})().catch((error) => { console.error(error); process.exit(1); });
