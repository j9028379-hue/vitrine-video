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
        const requestedAudio = [];
        page.on("pageerror", (error) => pageErrors.push(`${size.id}-${language}: ${error.message}`));
        page.on("request", (request) => { if (/\.mp3(?:\?|$)/.test(request.url())) requestedAudio.push(request.url()); });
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
          // Wait beyond the 340 ms screen transition before capturing evidence;
          // screenshots must not preserve the outgoing screen as a transition fragment.
          await page.waitForTimeout(450);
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
            text: root.innerText || "",
            accessible: Array.from(root.querySelectorAll("[aria-label],img[alt]"), (node) => node.getAttribute("aria-label") || node.getAttribute("alt") || "").join(" "),
          }));
          assert.ok(data.title.trim() || data.text.trim() || data.accessible.trim(), `${id} should have readable copy`);
          if (id !== "s-loading") assert.ok(data.buttons > 0, `${id} should have visible real buttons`);
          results.push(`${size.id}/${language}: ${id} visible controls=${data.buttons}${id === "s-loading" ? " (native render progress remains outside WebView)" : ""}`);
          return data;
        };

        await snap("language");
        assert.equal(await page.locator("#s-lang .lang-card.is-selected").getAttribute("data-lang"), language);
        await page.locator("#lang-next").click();
        assert.equal(await activeId(), "s-intro");
        await snap("intro");
        const introIllustration = page.locator("#s-intro .adaptive-intro-poster-image");
        await introIllustration.evaluate((image) => image.decode());
        assert.ok(await introIllustration.evaluate((image, language) => image.complete && image.naturalWidth > 0 && image.getAttribute("src").includes(language === "en" ? "presentation-accueil-en.webp" : "presentation-accueil.webp"), language), "the localized approved Accueil poster must load");
        assert.equal(await page.locator("#s-intro #pres-hot-audio").isVisible(), true, "official narration control must be visible");
        assert.equal(await page.locator("#s-intro #intro-next").isVisible(), true, "official next control must be visible");
        assert.equal(await page.locator("#s-intro .adaptive-intro-poster-frame").count(), 1, "the approved Accueil poster frame must remain intact");
        await page.locator("#intro-next").click();
        assert.equal(await activeId(), "s-sector");
        await snap("sector");
        await page.locator('#s-sector [data-sec="commerce"]').click();
        assert.equal(await activeId(), "s-presentation-commerce");
        const commercePoster = page.locator("#s-presentation-commerce .adaptive-commerce-poster-image");
        await commercePoster.evaluate((image) => image.decode());
        assert.ok(await commercePoster.evaluate((image, language) => image.complete && image.naturalWidth > 0 && image.getAttribute("src").includes(language === "en" ? "presentation-commerce-en.webp" : "presentation-commerce.webp"), language), "Commerce must show the localized mascot presentation poster");
        assert.equal(await page.locator("#s-presentation-commerce .adaptive-showcase-card").count(), 0, "Commerce presentation must precede the existing four-card format list");
        assert.equal(await page.locator("#s-presentation-commerce #com-pres-hot").isVisible(), true, "Commerce narration must remain a real control");
        assert.equal(await page.locator("#s-presentation-commerce #com-next").isVisible(), true, "Commerce next must remain a real control");
        await snap("presentation-commerce");
        const commerceNextBeforeAudio = await page.locator("#com-next").boundingBox();
        await page.locator("#com-pres-hot").click();
        await page.waitForFunction(() => document.querySelector("#com-track")?.hidden === false, null, { timeout: 10000 });
        const commerceNextDuringAudio = await page.locator("#com-next").boundingBox();
        assert.ok(commerceNextBeforeAudio && commerceNextDuringAudio && Math.abs(commerceNextBeforeAudio.y-commerceNextDuringAudio.y)<1, "commerce Suivant must not move when playback controls appear");
        assert.ok(requestedAudio.some((url) => url.includes(`/${language === "en" ? "en/" : ""}vo-secteur-commerce.mp3`)), "the localized official Commerce narration must play from its separate command");
        await page.locator("#com-next").click();
        assert.equal(await activeId(), "s-formats-commerce", "Commerce poster next must continue through the existing template navigation");
        await snap("formats-commerce");
        const commerceTitle = (await page.locator("#s-formats-commerce .adaptive-title").innerText()).replace(/\s+/g, " ").trim();
        assert.equal(commerceTitle, language === "fr" ? "Crée des vidéos pour vendre plus !" : "Create videos to sell more!", "commerce format headline must match the official localized wording");
        const commerceCardTitles = await page.locator("#s-formats-commerce .adaptive-option-title").allInnerTexts();
        assert.deepEqual(commerceCardTitles, language === "fr"
          ? ["Présente tes produits", "Montre tes nouveaux articles", "Montre comment utiliser ton produit", "Mets en avant tes promotions"]
          : ["Present your products", "Show your new arrivals", "Show how to use your product", "Feature your promotions"], "commerce choices must match the four official localized labels and order");
        assert.equal(await page.locator("#s-formats-commerce .adaptive-reference-callout").isVisible(), false, "the commerce page must not add a subtitle absent from the official composition");
        assert.equal(await page.locator("#s-formats-commerce .adaptive-option").count(), 4, "commerce formats must remain four separately interactive cards");
        assert.equal(await page.locator("#s-formats-commerce .adaptive-option-photo").count(), 4, "commerce formats must retain four mockup image crops");
        assert.equal(await page.locator("#s-formats-commerce .adaptive-option-photo").evaluateAll((nodes) => nodes.every((node) => getComputedStyle(node).backgroundImage !== "none")), true, "commerce format images must be visible");
        await page.locator('#s-formats-commerce [data-format="t2"]').click();
        assert.equal(await activeId(), "s-montre");
        await snap("montre");
        const montrePresenter = page.locator("#s-montre .adaptive-template-presenter");
        await montrePresenter.evaluate((image) => image.decode());
        assert.ok(await montrePresenter.evaluate((image) => image.complete && image.naturalWidth > 0), "the shared template-preview screen must show its approved presenter artwork");
        const montreHeader = page.locator("#s-montre .adaptive-template-header-art");
        await montreHeader.evaluate((image) => image.decode());
        assert.ok(await montreHeader.evaluate((image) => image.complete && image.naturalWidth > 0), "the shared preview must use the official isolated brand-header artwork");
        assert.equal(await page.locator("#s-montre #montre-hot").isVisible(), true, "the original real narration action must remain visible");
        assert.equal(await page.locator("#s-montre #montre-next").isVisible(), true, "the original real next action must remain visible");
        assert.equal(await page.locator("#s-montre #montre-back").evaluate((button) => button.getBoundingClientRect().width), 70, "the printed header arrow must have one transparent real hit target");
        assert.equal(await page.locator("#s-montre .presentation-img").isVisible(), false, "the flattened poster remains stashed while the shared live interface is shown");
        const nextBeforeAudio = await page.locator("#montre-next").boundingBox();
        await page.locator("#montre-hot").click();
        await page.waitForFunction(() => document.querySelector("#montre-track")?.hidden === false, null, { timeout: 10000 });
        const nextDuringAudio = await page.locator("#montre-next").boundingBox();
        assert.ok(nextBeforeAudio && nextDuringAudio && Math.abs(nextBeforeAudio.y-nextDuringAudio.y)<1, "Suivant must stay fixed when audio transport controls appear");
        assert.ok(requestedAudio.some((url) => url.includes(`/${language === "en" ? "en/" : ""}vo-montre-t2.mp3`)), "the official localized template voice must be requested when the real listen button is tapped");
        results.push(`${size.id}/${language}: real Play command opened the transport and requested the official localized T2 voice`);
        await page.locator("#montre-toggle").click();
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
        assert.equal(await page.locator("#s-guide-intro .guide-intro-speaker").isVisible(), true, "guide intro must preserve the official orange audio-speaker symbol");
        assert.equal(await page.locator("#s-guide-intro .adaptive-guide-presenter").count(), 0, "guide intro must not replace its official audio symbol with a presenter photo");
        assert.equal(await page.locator("#guide-intro-next").isVisible(), true, "the guide intro must retain its real continue action");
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
        assert.equal(await page.locator("#flow-recap-btn").isVisible(), true, "scene 1 audio command must be visible before the video review action");
        assert.doesNotMatch(await page.locator("#flow-recap-btn").innerText(), /ÉCOUTER|LISTEN/);
        const reviewNextBefore = await page.locator("#flow-next").boundingBox();
        await page.locator("#flow-recap-btn").click();
        await page.waitForTimeout(80);
        assert.ok(requestedAudio.some((url) => url.includes(`/${language === "en" ? "en/" : ""}vo-recap-scene1.mp3`)), "scene 1 review command must request the localized recap audio");
        const reviewNextAfter = await page.locator("#flow-next").boundingBox();
        assert.ok(reviewNextBefore && reviewNextAfter && Math.abs(reviewNextBefore.y-reviewNextAfter.y)<1, "scene review next action must remain fixed while its audio plays");
        await page.locator("#flow-recap-btn").click();
        await page.waitForTimeout(40);
        await snap("scene-1-review-layout");
        await page.locator("#flow-next").click();
        await page.waitForTimeout(50);
        assert.equal(await page.locator("#capture-root .guide-readable-header b").innerText(), language === "fr" ? "Scène 2 / 4" : "Scene 2 / 4");
        await snap("scene-2-guide");
        await goTo("s-film-intro");
        await pageVisibleControls("s-film-intro");
        assert.equal(await page.locator("#film-intro-start").isVisible(), true, "scene setup must expose the real start-recording control");
        assert.ok(await page.locator("#film-intro-back").evaluate((button) => button.getBoundingClientRect().width >= 42), "filming back target must remain comfortably tappable");
        const filmPoster=page.locator("#s-film-intro .adaptive-film-poster-image");
        await filmPoster.evaluate((image)=>image.decode());
        assert.ok(await filmPoster.evaluate((image, language)=>image.complete&&image.naturalWidth>0&&image.getAttribute("src").includes(language === "en" ? "scene-film-intro-en.webp" : "scene-film-intro.webp"),language),"filming introduction must retain the approved localized poster");
        assert.equal(await page.locator("#s-film-intro #film-intro-back").isVisible(), true);
        assert.equal(await page.locator("#s-film-intro #film-intro-start").isVisible(), true);
        await snap("film-intro");

        for (const [id, name, expectedPhotos] of [
          ["s-specialty", "specialty", 3],
          ["s-presentation-resto", "presentation-resto", "poster"],
          ["s-formats-resto", "formats-resto", "poster"],
          ["s-presentation-beaute", "presentation-beaute", 0],
          ["s-formats-beaute", "formats-beaute", 3],
        ]) {
          await goTo(id);
          await pageVisibleControls(id);
          const artwork = page.locator(`#${id} .adaptive-hero img`);
          if (await artwork.count()) await artwork.evaluate((image) => image.decode());
          if (expectedPhotos === "poster") {
            const poster = page.locator(`#${id} ${id === "s-presentation-resto" ? ".adaptive-resto-poster-frame" : ".adaptive-resto-formats-frame"}`);
            const posterImage = page.locator(`#${id} ${id === "s-presentation-resto" ? ".adaptive-resto-poster-image" : ".adaptive-resto-formats-image"}`);
            assert.equal(await poster.count(), 1, `${id} must keep one reference poster frame`);
            assert.equal(await posterImage.count(), 1, `${id} must keep one reference poster image`);
            await posterImage.evaluate((image) => image.decode());
            assert.ok(await posterImage.evaluate((image) => image.complete && image.naturalWidth > 0), `${id} reference artwork must load`);
            assert.equal(await page.locator(`#${id} .adaptive-showcase-card`).count(), 0, `${id} must not reintroduce invented example cards`);
            const actionSelector = id === "s-presentation-resto" ? "#resto-pres-hot, #resto-next" : "#s-formats-resto .adaptive-resto-format-hit";
            assert.ok(await page.locator(actionSelector).count() > 0, `${id} must retain its real interactive actions`);
            assert.equal(await page.locator(actionSelector).evaluateAll((nodes) => nodes.every((node) => { const r = node.getBoundingClientRect(), s = getComputedStyle(node); return s.display !== "none" && s.visibility !== "hidden" && r.width > 0 && r.height > 0; })), true, `${id} real actions must be visible`);
          } else if (expectedPhotos) {
            assert.equal(await page.locator(`#${id} .adaptive-option-photo`).count(), expectedPhotos, `${id} should preserve all reference mockup images`);
            assert.equal(await page.locator(`#${id} .adaptive-option-photo`).evaluateAll((nodes) => nodes.every((node) => getComputedStyle(node).backgroundImage !== "none")), true, `${id} mockup crops must remain visible`);
          } else if (id === "s-presentation-beaute") {
            // Beauty is intentionally the approved full-poster composition: the
            // three validated specialties use the reference artwork itself, not
            // the former invented example-card list.
            const poster = page.locator("#s-presentation-beaute .adaptive-beauty-poster-frame");
            const mascot = page.locator("#s-presentation-beaute .adaptive-beauty-mascot");
            assert.equal(await poster.count(), 1, "beauty presentation must keep one reference poster frame");
            assert.equal(await mascot.count(), 1, "beauty presentation must keep one reference artwork image");
            await mascot.evaluate((image) => image.decode());
            assert.ok(await mascot.evaluate((image) => image.complete && image.naturalWidth > 0), "beauty reference artwork must load");
            assert.equal(await page.locator("#s-presentation-beaute .adaptive-showcase-card").count(), 0, "validated beauty presentation must not reintroduce invented example cards");
            assert.equal(await page.locator("#beaute-pres-hot").isVisible(), true, "beauty presentation must retain its real listen action");
            assert.equal(await page.locator("#beaute-pres-next").isVisible(), true, "beauty presentation must retain its real next action");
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
        for (const [specialty, fr, en, badgeFr, badgeEn, expectedPoster, expectedTemplatePhoto] of [
          ["coiffeur", "Coiffeur", "Barber", "Coiffure", "Hairdressing", "presentation-references/coiffeur-fr.webp", "adaptive-crops/beauty-1.webp"],
          ["coiffeuse", "Coiffeuse", "Hairdresser", "Coiffure", "Hairdressing", "presentation-references/coiffeuse-fr.webp", "adaptive-crops/hairdresser-work.webp"],
          ["estheticienne", "Esthéticienne", "Beautician", "Esthétique", "Beauty", "presentation-references/estheticienne-fr.webp", "adaptive-crops/esthetician-work.webp"],
        ]) {
          await goTo("s-specialty");
          await page.locator(`#s-specialty [data-specialty="${specialty}"]`).click();
          assert.equal(await activeId(), "s-presentation-beaute");
          await page.waitForTimeout(50);
          assert.equal(await page.locator("#s-presentation-beaute .adaptive-presentation-badge").innerText(), language === "fr" ? badgeFr : badgeEn, `${specialty} must be named in the selected-language badge`);
          const posterImage = page.locator("#s-presentation-beaute .adaptive-beauty-mascot");
          assert.equal(await posterImage.count(), 1, `${specialty} must keep one reference poster image`);
          assert.ok((await posterImage.getAttribute("src")).includes(expectedPoster), `${specialty} must display its matching reference poster`);
          assert.equal(await page.locator("#s-presentation-beaute .adaptive-showcase-card").count(), 0, `${specialty} must not reintroduce example cards on the validated poster screen`);
          await snap(`presentation-beaute-${specialty}`);
          await goTo("s-formats-beaute");
          assert.equal(await page.locator("#s-formats-beaute .adaptive-category-banner").innerText(), language === "fr" ? fr : en, `${specialty} template screen must retain its selected specialty label`);
          assert.ok((await page.locator("#s-formats-beaute .adaptive-option-photo").first().evaluate((node) => getComputedStyle(node).backgroundImage)).includes(expectedTemplatePhoto), `${specialty} template cards must use the same specialty’s image set`);
          assert.deepEqual(await page.locator("#s-formats-beaute .adaptive-option-title").allInnerTexts(), language === "fr"
            ? ["Ton travail", "Présente ton salon", "Visite guidée du salon"]
            : ["Your work", "Show your salon", "Guided salon tour"], "beauty formats must use the official localized labels, never internal template IDs");
          assert.equal(await page.locator("#s-formats-beaute .adaptive-option").evaluateAll((cards) => cards.some((card) => /T[124]/.test(card.innerText))), false, "beauty screen must not display legacy template labels");
          await snap(`formats-beaute-${specialty}`);
          const expectedFormatVoice = {
            coiffeur: "vo-presentation-coiffeur.mp3",
            coiffeuse: "vo-presentation-coiffeuse.mp3",
            estheticienne: "vo-presentation-esth.mp3",
          }[specialty];
          for (const code of ["b1", "b2", "b4"]) {
            await page.locator(`#s-formats-beaute [data-beauty-audio-format="${code}"]`).click();
            await page.waitForTimeout(120);
            assert.ok(requestedAudio.some((url) => url.includes(`/${language === "en" ? "en/" : ""}${expectedFormatVoice}`)), `${specialty}/${code} must request its associated official ${language.toUpperCase()} voice`);
            await page.locator(`#s-formats-beaute [data-beauty-audio-format="${code}"]`).click();
          }
          await page.locator('#s-formats-beaute [data-format="b1"]').click();
          assert.equal(await activeId(), "s-montre", "one format-card tap must select and continue without a hidden second-tap audio action");
          assert.equal(await page.evaluate(() => window.__vitrineOfficial.state.format), "b1");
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
        assert.equal(await page.locator("#s-pays .adaptive-country-region").count(), 5, "country picker must preserve the official five geographic groups in live HTML");
        assert.equal(await page.locator("#s-pays .pays-hot").count(), 15, "all 15 country controls must remain individually selectable");
        assert.equal(await page.locator("#s-pays .adaptive-hero img").count(), 0, "country selection must not show a flattened map screenshot");
        await snap("country-pass");
        for (const id of ["s-abo-choix", "s-payer", "s-no-network", "s-loading", "s-result", "s-result-express", "s-result-pro", "s-fin-abo"]) {
          await goTo(id);
          await pageVisibleControls(id);
          if (id === "s-abo-choix") {
            assert.equal(await page.locator("#s-abo-choix .adaptive-pass-summary").isVisible(), true, "Pass choices must use responsive live content, not the full reference screenshot");
            assert.equal(await page.locator("#s-abo-choix .adaptive-pass-option").count(), 2, "both interactive Pass choices must remain available");
            assert.equal(await page.locator("#s-abo-choix .adaptive-hero img").count(), 0, "no flattened Pass mockup may appear in the reconstructed view");
          }
          if (id === "s-result") {
            const poster=page.locator("#s-result .adaptive-result-poster-image");
            assert.equal(await poster.count(), 1, "base result must keep the approved result poster");
            await poster.evaluate((image)=>image.decode());
            assert.ok(await poster.evaluate((image, language)=>image.complete&&image.naturalWidth>0&&image.getAttribute("src").includes(language === "en" ? "video-result-en.webp" : "video-result.webp"),language));
            assert.equal(await page.locator("#s-result .adaptive-result-preview").count(), 0, "base result must not replace the original poster with a generic dashboard");
            assert.equal(await page.locator("#s-result .adaptive-result-hotspot").count(), 4, "base result must keep four real poster targets");
            assert.equal(await page.locator("#s-result #vitrine-test-mode-badge").evaluate((node)=>getComputedStyle(node).display), "none", "technical test strips must not invade the result poster");
            assert.equal(await page.locator("#s-result #credit-digit").evaluate((node)=>getComputedStyle(node).display), "none", "the dynamic credit node must stay available without painting a second number over the poster badge");
          } else if (id.includes("result")) {
            assert.equal(await page.locator(`#${id} .adaptive-result-preview`).isVisible(), true, `${id} must present a live preview panel`);
            assert.equal(await page.locator(`#${id} .adaptive-result-preview-play`).isVisible(), true, `${id} must retain its real preview control`);
            assert.equal(await page.locator(`#${id} .adaptive-hero img`).count(), 0, `${id} must not show a flattened reference screenshot`);
            const layout = await page.locator(`#${id} .adaptive-page`).evaluate((root) => {
              const frame = root.querySelector(".adaptive-result-preview-frame").getBoundingClientRect();
              const actions = [...root.querySelectorAll(".adaptive-result-actions .adaptive-option")].map((button) => button.getBoundingClientRect());
              return { frameBottom: frame.bottom, actionTops: actions.map((rect) => rect.top) };
            });
            assert.ok(layout.actionTops.every((top) => top >= layout.frameBottom - 1), `${id} action cards must follow, not overlap, the preview panel`);
            if (id === "s-result-express" || id === "s-result-pro") {
              const nativeSaveId = id === "s-result-express" ? "vitrine-save-express" : "vitrine-save-pro";
              await page.locator(`#${nativeSaveId}`).waitFor({ state: "attached" });
              assert.equal(await page.locator(`#${id} .adaptive-result-actions #${nativeSaveId}`).count(), 1, `${id} native save control must be placed in the responsive result actions`);
            }
          }
          await snap(id.replace(/^s-/, ""));
        }
        // Capture the unadapted V10 screen source as a true before/reference
        // render for flow pages that do not have a standalone mockup image.
        for (const id of ["s-questions", "s-guide-intro", "s-montre", "s-abo-choix", "s-result"]) {
          const referencePage = await browser.newPage({ viewport: { width: size.width, height: size.height }, deviceScaleFactor: 1, isMobile: true, hasTouch: true, locale: language === "fr" ? "fr-FR" : "en-US" });
          await referencePage.route("**/adaptive-v10-ui.js*", (route) => route.abort());
          await referencePage.addInitScript(() => {
            window.VitrineAndroid = { onWebReady() {}, setLanguage() {}, recordUiScene() {}, getTestEntitlementJson() { return JSON.stringify({ creditsRemaining: 3, testOnly: true }); } };
          });
          await referencePage.goto(baseUrl, { waitUntil: "networkidle", timeout: 60000 });
          if(id === "s-montre"){
            const officialPoster=language === "en" ? "assets/images/en/montre-en.webp" : "assets/images/montre.webp";
            await referencePage.setContent(`<html><head><style>html,body{width:100%;height:100%;margin:0;overflow:hidden;background:#fff}img{display:block;width:100%;height:100%;object-fit:fill}</style></head><body><img src="${officialPoster}" alt="Official localized template-preparation mockup"></body></html>`,{waitUntil:"load"});
            await referencePage.locator("img").evaluate((image)=>image.decode());
            assert.ok(await referencePage.locator("img").evaluate((image)=>image.complete&&image.naturalWidth>0),`${language} official template mockup must load for the reference comparison`);
          } else {
            await referencePage.evaluate(({ lang, target }) => {
              window.__vitrineOfficial.state.lang = lang;
              window.__vitrineOfficial.applyLanguage();
              window.__vitrineOfficial.goTo(target, false);
            }, { lang: language, target: id });
            await referencePage.waitForTimeout(40);
          }
          const referenceFile = `reference-${size.id}-${language}-${id.slice(2)}.png`;
          await referencePage.screenshot({ path: path.join(output, referenceFile), animations: "disabled" });
          screenshots.push(referenceFile);
          await referencePage.close();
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
      "- Transition settling: each screenshot waits 450 ms after navigation, beyond the 340 ms CSS transition.",
      "- Keyboard: browser has no Android IME; focused-input fit was checked after reducing viewport height to 420 px / 560 px. This is not a physical keyboard test.",
      "- Comparison baseline: original V10 pages with the adaptive script disabled were captured for Questions, guide intro, preview setup, Pass choice and result screens; standalone official FR/EN artwork is compared directly in comparison.html.",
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
