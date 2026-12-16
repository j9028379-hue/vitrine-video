#!/usr/bin/env node
"use strict";

// Browser-rendered V10 visual audit. This is deliberately separate from the
// Android instrumentation path: browser navigation to result/pass screens is
// for layout evidence only and does not claim camera or render success.
const fs = require("node:fs");
const path = require("node:path");
const http = require("node:http");
const assert = require("node:assert/strict");
const { pathToFileURL } = require("node:url");
const { chromium: playwright } = require("playwright-core");
const chromiumPackage = require("@sparticuz/chromium");

const root = path.resolve(__dirname, "../vitrine-video-app/src/main/assets/mockup/v10");
const output = path.resolve(__dirname, "../docs/evidence/v10-adaptive-browser");
const chromiumBin = path.resolve(path.dirname(require.resolve("@sparticuz/chromium")), "../bin");
const sizes = [
  { id: "compact", width: 360, height: 800 },
  { id: "large", width: 430, height: 932 },
];
const languages = ["fr", "en"];
const screenshots = [];
const results = [];
const mime = {
  ".html": "text/html; charset=utf-8", ".css": "text/css; charset=utf-8",
  ".js": "text/javascript; charset=utf-8", ".json": "application/json",
  ".webp": "image/webp", ".png": "image/png", ".jpg": "image/jpeg",
  ".mp3": "audio/mpeg", ".mp4": "video/mp4", ".svg": "image/svg+xml",
};

function startStaticServer() {
  return new Promise((resolve, reject) => {
    const server = http.createServer((request, response) => {
      const pathname = decodeURIComponent(new URL(request.url, "http://localhost").pathname);
      const file = path.resolve(root, `.${pathname === "/" ? "/index.html" : pathname}`);
      if (!file.startsWith(root + path.sep) && file !== path.join(root, "index.html")) {
        response.writeHead(403).end("forbidden"); return;
      }
      fs.readFile(file, (error, data) => {
        if (error) { response.writeHead(error.code === "ENOENT" ? 404 : 500).end(); return; }
        response.writeHead(200, { "content-type": mime[path.extname(file).toLowerCase()] || "application/octet-stream", "cache-control": "no-store" });
        response.end(data);
      });
    });
    server.once("error", reject);
    server.listen(0, "127.0.0.1", () => resolve(server));
  });
}

async function main() {
  fs.mkdirSync(output, { recursive: true });
  // The npm-packaged Linux Chromium supplies its own compatible runtime libs;
  // extract that optional bundle because this Debian sandbox lacks libnspr4.
  await chromiumPackage.inflate(path.join(chromiumBin, "al2023.tar.br"));
  process.env.LD_LIBRARY_PATH = ["/tmp/al2023/lib", process.env.LD_LIBRARY_PATH].filter(Boolean).join(":");
  const executablePath = await chromiumPackage.default.executablePath();
  const browser = await playwright.launch({ headless: true, executablePath, args: chromiumPackage.default.args });
  const server = await startStaticServer();
  const baseUrl = `http://127.0.0.1:${server.address().port}/index.html`;
  const pageErrors = [];
  const failedRequests = [];
  try {
    for (const size of sizes) {
      for (const language of languages) {
        const context = await browser.newContext({
          viewport: { width: size.width, height: size.height },
          deviceScaleFactor: 1, isMobile: true, hasTouch: true, locale: language === "fr" ? "fr-FR" : "en-US",
        });
        await context.addInitScript(() => {
          // Layout/native-bridge presence only. No camera, entitlement or render
          // result is faked by this visual-only browser harness.
          window.VitrineAndroid = { onWebReady() {}, setLanguage() {}, recordUiScene() {}, getTestEntitlementJson() { return JSON.stringify({ creditsRemaining: 3, testOnly: true }); } };
        });
        const page = await context.newPage();
        page.on("pageerror", (error) => pageErrors.push(`${size.id}-${language}: ${error.message}`));
        page.on("requestfailed", (request) => failedRequests.push(`${size.id}-${language}: ${request.url()} (${request.failure()?.errorText || "failed"})`));
        await page.goto(baseUrl, { waitUntil: "networkidle", timeout: 60000 });
        await page.locator(".screen.is-active#s-lang").waitFor();
        await page.waitForTimeout(50);
        assert.equal(await page.locator("#vitrine-test-mode-badge").evaluate((badge) => badge.hidden), true, "test notice should not obscure non-entitlement flow screens");
        assert.equal(await page.locator("#vitrine-test-mode-badge").evaluate((badge) => getComputedStyle(badge).display), "none", "hidden test notice must not be forced visible by inline display");
        assert.equal(await page.locator("#vitrine-test-entitlement-details").evaluate((badge) => getComputedStyle(badge).display), "none", "fixed entitlement details must not overlay ordinary flow screens");
        assert.equal(await page.locator("#build-badge").evaluate((badge) => getComputedStyle(badge).display), "none", "desktop iteration stamp must not appear in native/touch app layout");
        await page.locator(`.lang-card[data-lang="${language}"]`).click();
        await page.waitForTimeout(30);

        const snap = async (name, fullPage = false) => {
          await page.evaluate(() => document.fonts?.ready);
          const file = `${size.id}-${language}-${name}.png`;
          await page.screenshot({ path: path.join(output, file), fullPage, animations: "disabled" });
          screenshots.push(file);
          return file;
        };
        const activeId = async () => page.locator(".screen.is-active").getAttribute("id");
        const goTo = async (id) => {
          await page.evaluate((target) => window.__vitrineOfficial.goTo(target, false), id);
          await page.waitForTimeout(40);
          assert.equal(await activeId(), id, `${size.id}/${language}: route ${id} should be active`);
        };
        const pageVisibleControls = async (id) => {
          const data = await page.locator(`#${id} .adaptive-page`).evaluate((root) => ({
            title: root.querySelector(".adaptive-title")?.innerText || "",
            buttons: Array.from(root.querySelectorAll("button")).filter((button) => {
              const r = button.getBoundingClientRect(), style = getComputedStyle(button);
              return style.display !== "none" && style.visibility !== "hidden" && r.width > 0 && r.height > 0;
            }).length,
            text: root.innerText,
          }));
          assert.ok(data.title.trim() || data.text.trim(), `${id} should have readable copy`);
          if (id !== "s-loading") assert.ok(data.buttons > 0, `${id} should have visible real buttons`);
          results.push(`${size.id}/${language}: ${id} visible controls=${data.buttons}${id === "s-loading" ? " (native render progress remains outside WebView)" : ""}`);
          return data;
        };

        await snap("language");
        assert.equal(await page.locator("#s-lang .lang-card.is-selected").getAttribute("data-lang"), language);
        await page.locator("#lang-next").click();
        assert.equal(await activeId(), "s-intro");
        await snap("intro");
        const introIllustration = page.locator("#s-intro .adaptive-official-intro-art img");
        await introIllustration.evaluate((image) => image.decode());
        assert.ok(await introIllustration.evaluate((image) => image.complete && image.naturalWidth > 0 && image.getAttribute("src").includes("adaptive-crops/presenter-commerce.webp")), "the standalone presenter photo must load instead of a flattened presentation screenshot");
        assert.match(await page.locator("#s-intro .adaptive-title").innerText(), language === "fr" ? /Écoute d’abord la présentation/ : /Listen to the presentation first/);
        assert.equal(await page.locator("#s-intro #pres-hot-audio").isVisible(), true, "official narration control must be visible");
        assert.equal(await page.locator("#s-intro #intro-next").isVisible(), true, "official next control must be visible");
        assert.equal(await page.locator("#s-intro .adaptive-hero img").count(), 0, "the invented intro collage must not be rendered");
        await page.locator("#intro-next").click();
        assert.equal(await activeId(), "s-sector");
        await snap("sector");
        await page.locator('#s-sector [data-sec="commerce"]').click();
        assert.equal(await activeId(), "s-presentation-commerce");
        const presentationCards = page.locator("#s-presentation-commerce .adaptive-showcase-card");
        assert.equal(await presentationCards.count(), 3, "commerce presentation must show three separately composed example cards");
        assert.equal(await presentationCards.evaluateAll((cards) => cards.every((card) => getComputedStyle(card.querySelector(".adaptive-showcase-photo")).backgroundImage !== "none")), true, "separate commerce scene crops must be visible rather than a flattened screenshot");
        await presentationCards.first().waitFor({ state: "visible" });
        assert.equal(await presentationCards.first().isVisible(), true, "real interactive example cards must be visible");
        await snap("presentation-commerce");
        const presentationBox = await page.locator("#s-presentation-commerce .adaptive-page").boundingBox();
        assert.ok(presentationBox && presentationBox.x >= -1 && presentationBox.x + presentationBox.width <= size.width + 1, "adaptive screen must stay inside the viewport width");
        await presentationCards.first().click();
        assert.equal(await activeId(), "s-formats-commerce", "an interactive commerce example should continue through the existing template navigation");
        await snap("formats-commerce");
        assert.equal(await page.locator("#s-formats-commerce .adaptive-option-photo").count(), 4, "commerce formats must retain four mockup image crops");
        assert.equal(await page.locator("#s-formats-commerce .adaptive-option-photo").evaluateAll((nodes) => nodes.every((node) => getComputedStyle(node).backgroundImage !== "none")), true, "commerce format images must be visible");
        await page.locator('#s-formats-commerce [data-format="t2"]').click();
        assert.equal(await activeId(), "s-montre");
        await snap("template-preview");
        await page.locator("#montre-next").click();
        assert.equal(await activeId(), "s-questions");
        const questions = page.locator("#s-questions");
        assert.ok(await questions.locator(".field:not([hidden]) input").count() >= 4);
        await snap("questions-top");
        const visibleInputs = questions.locator(".field:not([hidden]) input");
        for (let i = 0; i < await visibleInputs.count(); i++) await visibleInputs.nth(i).fill(`Visual ${i + 1}`);
        // Headless Chromium has no Android IME. Shrinking the visual viewport
        // models the space the software keyboard would occupy, then focuses the
        // last field to test natural scroll/keyboard overlap behavior.
        await page.setViewportSize({ width: size.width, height: size.id === "compact" ? 420 : 560 });
        const lastInput = visibleInputs.last();
        await lastInput.focus();
        await lastInput.scrollIntoViewIfNeeded();
        await page.waitForTimeout(100);
        const qBox = await lastInput.boundingBox();
        assert.ok(qBox && qBox.y >= 0 && qBox.y + qBox.height <= (size.id === "compact" ? 420 : 560), "focused question must remain visible in the keyboard-reduced viewport");
        const scrollTop = await questions.locator(".scroll").evaluate((element) => element.scrollTop);
        await snap("questions-keyboard-scroll");
        results.push(`${size.id}/${language}: focused question visible with reduced-height keyboard viewport; scrollTop=${scrollTop}`);
        await page.setViewportSize({ width: size.width, height: size.height });
        await page.locator("#questions-next").click();
        assert.equal(await activeId(), "s-guide-intro");
        await snap("guide-intro");
        await page.locator("#guide-intro-next").click();
        assert.equal(await activeId(), "s-capture");
        const demo = page.locator("#guide-scene-video, #guide-scene-image img").first();
        await demo.waitFor({ state: "attached", timeout: 10000 });
        await page.waitForTimeout(500);
        const demoSrc = await demo.getAttribute("src");
        await snap("scene-1-guide");
        results.push(`${size.id}/${language}: scene-1 visual media=${demoSrc || "generated scene fallback"}`);

        // Layout-only demonstration of the post-camera review/scene-next view.
        // No camera capture occurs in this browser.
        await page.evaluate(() => { const ui = window.__vitrineOfficial; ui.flow.stage = "review"; ui.renderFlow(); });
        assert.ok(await page.locator("#flow-next").count());
        await snap("scene-1-review-layout");
        await page.locator("#flow-next").click();
        await page.waitForTimeout(50);
        assert.equal(await page.locator("#capture-root .guide-readable-header b").innerText(), language === "fr" ? "Scène 2 / 4" : "Scene 2 / 4");
        await snap("scene-2-guide");

        for (const [id, name, expectedPhotos] of [
          ["s-specialty", "specialty", 3],
          ["s-presentation-resto", "presentation-resto", 0],
          ["s-formats-resto", "formats-resto", 4],
          ["s-presentation-beaute", "presentation-beaute", 0],
          ["s-formats-beaute", "formats-beaute", 3],
        ]) {
          await goTo(id);
          await pageVisibleControls(id);
          const artwork = page.locator(`#${id} .adaptive-hero img`);
          if (await artwork.count()) await artwork.evaluate((image) => image.decode());
          if (expectedPhotos) {
            assert.equal(await page.locator(`#${id} .adaptive-option-photo`).count(), expectedPhotos, `${id} should preserve all reference mockup images`);
            assert.equal(await page.locator(`#${id} .adaptive-option-photo`).evaluateAll((nodes) => nodes.every((node) => getComputedStyle(node).backgroundImage !== "none")), true, `${id} mockup crops must remain visible`);
          } else if (id.startsWith("s-presentation-")) {
            const examples = page.locator(`#${id} .adaptive-showcase-card`);
            assert.equal(await examples.count(), 3, `${id} must use separately rendered scene/example cards`);
            assert.equal(await examples.evaluateAll((cards) => cards.every((card) => getComputedStyle(card.querySelector(".adaptive-showcase-photo")).backgroundImage !== "none")), true, `${id} scene crops must be visible instead of a full flattened reference image`);
          } else {
            assert.ok(await artwork.evaluate((image) => image.complete && image.naturalWidth > 0), `${id} reference artwork must load`);
          }
          await snap(name);
          if (id === "s-specialty") {
            await page.locator('#s-specialty [data-specialty="coiffeur"]').click();
            assert.equal(await activeId(), "s-presentation-beaute", "specialty cards must route through the existing selected specialty flow");
          }
        }
        for (const [specialty, fr, en, expectedPhoto, expectedTemplatePhoto] of [
          ["coiffeur", "Coiffeur", "Barber", "adaptive-crops/beauty-1.webp", "adaptive-crops/beauty-1.webp"],
          ["coiffeuse", "Coiffeuse", "Hairdresser", "adaptive-crops/hairdresser-work.webp", "adaptive-crops/hairdresser-work.webp"],
          ["estheticienne", "Esthéticienne", "Beautician", "adaptive-crops/esthetician-work.webp", "adaptive-crops/esthetician-work.webp"],
        ]) {
          await goTo("s-specialty");
          await page.locator(`#s-specialty [data-specialty="${specialty}"]`).click();
          assert.equal(await activeId(), "s-presentation-beaute");
          await page.waitForTimeout(50);
          assert.equal(await page.locator("#s-presentation-beaute .adaptive-category-banner").innerText(), language === "fr" ? fr : en, `${specialty} must be named in the selected-language banner`);
          assert.ok((await page.locator("#s-presentation-beaute .adaptive-showcase-photo").first().evaluate((node) => getComputedStyle(node).backgroundImage)).includes(expectedPhoto), `${specialty} must display its matching example photo`);
          await snap(`presentation-beaute-${specialty}`);
          await goTo("s-formats-beaute");
          assert.equal(await page.locator("#s-formats-beaute .adaptive-category-banner").innerText(), language === "fr" ? fr : en, `${specialty} template screen must retain its selected specialty label`);
          assert.ok((await page.locator("#s-formats-beaute .adaptive-option-photo").first().evaluate((node) => getComputedStyle(node).backgroundImage)).includes(expectedTemplatePhoto), `${specialty} template cards must use the same specialty’s image set`);
          await snap(`formats-beaute-${specialty}`);
        }

        await goTo("s-abonnement");
        await pageVisibleControls("s-abonnement");
        const testBadge = page.locator("#vitrine-test-mode-badge");
        assert.equal(await testBadge.evaluate((badge) => badge.hidden), false, "test notice should be shown on the Pass/credit screen");
        assert.equal(await testBadge.evaluate((badge) => badge.parentElement.closest("#s-abonnement") != null), true, "test notice should be part of the page flow rather than a fixed overlay");
        assert.equal(await testBadge.evaluate((badge) => getComputedStyle(badge).position), "static", "test notice must not overlay the screen controls");
        const entitlementDetails = page.locator("#vitrine-test-entitlement-details");
        assert.equal(await entitlementDetails.evaluate((badge) => badge.hidden), false, "offline-credit details should accompany the Pass/credit screens");
        assert.equal(await entitlementDetails.evaluate((badge) => getComputedStyle(badge).position), "static", "offline-credit details must remain in document flow");
        assert.equal(await entitlementDetails.evaluate((badge) => badge.parentElement.closest("#s-abonnement") != null), true, "offline-credit details belong to the active screen, not the viewport");
        assert.match(await testBadge.innerText(), language === "fr" ? /AUCUN PAIEMENT/ : /NO REAL PAYMENT/);
        const aboTrack = page.locator("#s-abonnement #abo-track");
        assert.equal(await aboTrack.evaluate((element) => element.hidden), true);
        assert.equal(await aboTrack.evaluate((element) => getComputedStyle(element).display), "none", "hidden audio track must not be forced visible by display:flex");
        await snap("subscription-audio-idle");
        await page.locator("#s-abonnement #abo-audio").click();
        await page.waitForFunction(() => !document.querySelector("#s-abonnement #abo-track")?.hidden, null, { timeout: 5000 });
        await snap("subscription-audio-playing");
        await page.locator("#abo-audio-el").evaluate((audio) => audio.dispatchEvent(new Event("ended")));
        assert.equal(await aboTrack.evaluate((element) => element.hidden), true, "audio transport should hide at end");
        await goTo("s-pays");
        await pageVisibleControls("s-pays");
        await snap("country-pass");
        for (const id of ["s-abo-choix", "s-payer", "s-no-network", "s-loading", "s-result"]) {
          await goTo(id);
          await pageVisibleControls(id);
          await snap(id.replace(/^s-/, ""));
        }
        await context.close();
      }
    }
    assert.deepEqual(pageErrors, [], `browser pages should have no JavaScript errors: ${pageErrors.join(" | ")}`);
    const essentialFailedRequests = failedRequests.filter((item) => !/\.mp3\b|\.mp4\b/.test(item));
    assert.deepEqual(essentialFailedRequests, [], `essential page/image requests should succeed: ${essentialFailedRequests.join(" | ")}`);
    const report = [
      "# V10 responsive browser visual audit",
      "",
      "- Environment: headless Chromium via Playwright; touch/mobile viewport emulation; static local HTTP preview.",
      "- Viewports: compact 360×800 CSS px and large 430×932 CSS px.",
      "- Languages: French and English, each at both sizes.",
      "- Keyboard: browser has no Android IME; focused-input fit was checked after reducing viewport height to 420 px / 560 px. This is not a physical keyboard test.",
      "- Camera/render: review/results routes are visual layout evidence only; no physical camera, successful capture, RenderProgress, or render completion is simulated or claimed.",
      "- Screenshot files: " + screenshots.length,
      "- JavaScript errors: 0",
      "- Essential failed requests: 0",
      "",
      "## Screenshots",
      ...screenshots.map((file) => `- [${file}](./${file})`),
      "",
      "## Route checks",
      ...results.map((entry) => `- ${entry}`),
      "",
    ].join("\n");
    fs.writeFileSync(path.join(output, "README.md"), report);
    fs.writeFileSync(path.join(output, "audit-results.txt"), results.join("\n") + "\n");
    console.log(`PASS browser visual audit: ${screenshots.length} screenshots, ${results.length} route/layout checks, 0 JS errors; evidence=${output}`);
  } finally {
    await browser.close();
    await new Promise((resolve) => server.close(resolve));
  }
}

main().catch((error) => { console.error(error); process.exitCode = 1; });
