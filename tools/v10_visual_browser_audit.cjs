#!/usr/bin/env node
"use strict";

// Browser-rendered V10 live-control audit. It deliberately runs without the
// Android bridge so the browser preview exercises the real HTML controls. Audio
// checks use natural media completion at an accelerated playback rate; they do
// not claim Android audio or native output behavior. The native bridge/camera/
// result contracts are covered by test_v10_native_flow.js.
const fs = require("node:fs");
const path = require("node:path");
const http = require("node:http");
const assert = require("node:assert/strict");
const { chromium: playwright } = require("playwright-core");
const chromiumPackage = require("@sparticuz/chromium");

const root = path.resolve(__dirname, "../vitrine-video-app/src/main/assets/mockup/v10");
const output = path.resolve(__dirname, "../docs/evidence/v10-adaptive-browser");
const sizes = [
  { id: "small", width: 320, height: 640 },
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
      if (!file.startsWith(root + path.sep)) return response.writeHead(403).end("forbidden");
      fs.readFile(file, (error, data) => {
        if (error) return response.writeHead(error.code === "ENOENT" ? 404 : 500).end();
        response.writeHead(200, { "content-type": mime[path.extname(file).toLowerCase()] || "application/octet-stream", "cache-control": "no-store" });
        response.end(data);
      });
    });
    server.once("error", reject);
    server.listen(0, "127.0.0.1", () => resolve(server));
  });
}

function visibleRect(rect) {
  return Boolean(rect && rect.width > 0 && rect.height > 0);
}
function noPosterSurface(screen) {
  return screen.querySelectorAll(".adaptive-page > img.presentation-img, .adaptive-page > img.result-img, .adaptive-page > img.load-img, .presentation-hot, .res-hot").length === 0;
}

async function main() {
  fs.mkdirSync(output, { recursive: true });
  await chromiumPackage.inflate(path.resolve(path.dirname(require.resolve("@sparticuz/chromium")), "../bin/al2023.tar.br"));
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
          deviceScaleFactor: 1,
          isMobile: true,
          hasTouch: true,
          locale: language === "fr" ? "fr-FR" : "en-US",
        });
        await context.addInitScript(() => {
          const NativeAudio = window.Audio;
          window.__auditAudios = [];
          window.Audio = function (...args) {
            const audio = new NativeAudio(...args);
            window.__auditAudios.push(audio);
            return audio;
          };
          window.Audio.prototype = NativeAudio.prototype;
          // No VitrineAndroid here: browser actions must reach the local live UI.
        });
        const page = await context.newPage();
        const requestedAudio = [];
        page.on("pageerror", (error) => pageErrors.push(`${size.id}-${language}: ${error.message}`));
        page.on("request", (request) => { if (/\.(mp3|mp4)(?:\?|$)/.test(request.url())) requestedAudio.push(request.url()); });
        page.on("requestfailed", (request) => failedRequests.push(`${size.id}-${language}: ${request.url()} (${request.failure()?.errorText || "failed"})`));
        await page.goto(baseUrl, { waitUntil: "networkidle", timeout: 60000 });
        assert.equal(await page.locator(".screen.is-active#s-lang").count(), 1, `${size.id}/${language}: language route is visible`);
        await page.locator(`.lang-card[data-lang="${language}"]`).click();
        await page.locator("#lang-next").click();

        const snap = async (name) => {
          await page.waitForTimeout(450);
          await page.evaluate(() => document.fonts?.ready);
          const file = `${size.id}-${language}-${name}.png`;
          await page.screenshot({ path: path.join(output, file), animations: "disabled" });
          screenshots.push(file);
          return file;
        };
        const activeId = async () => page.locator(".screen.is-active").getAttribute("id");
        const goTo = async (id) => {
          await page.evaluate((target) => window.__vitrineOfficial.goTo(target, false), id);
          await page.waitForTimeout(50);
          assert.equal(await activeId(), id, `${size.id}/${language}: route ${id} should be active`);
        };
        const pageVisibleControls = async (id) => {
          const data = await page.locator(`#${id} .adaptive-page`).evaluate((root) => ({
            title: root.querySelector(".adaptive-title")?.innerText || "",
            buttons: Array.from(root.querySelectorAll("button")).filter((button) => {
              const rect = button.getBoundingClientRect(), style = getComputedStyle(button);
              return !button.hidden && style.display !== "none" && style.visibility !== "hidden" && rect.width > 0 && rect.height > 0;
            }).length,
            text: root.innerText || "",
            image: Array.from(root.querySelectorAll("img")).some((image) => !image.hidden && image.complete && image.naturalWidth > 0),
          }));
          assert.ok(data.title.trim() || data.text.trim() || data.image, `${id} should have readable copy or a loaded approved poster`);
          if (!["s-loading"].includes(id)) assert.ok(data.buttons > 0, `${id} should expose visible real buttons`);
          results.push(`${size.id}/${language}: ${id} live controls=${data.buttons}`);
          return data;
        };
        const completeSpokenAudio = async ({ button, track, fragment, label }) => {
          await page.locator(button).click();
          await page.waitForFunction((needle) => window.__auditAudios.some((candidate) => candidate.currentSrc.includes(needle) && Number.isFinite(candidate.duration) && candidate.duration > 0), fragment, { timeout: 15000 });
          const duration = await page.evaluate((needle) => {
            const audio = window.__auditAudios.find((candidate) => candidate.currentSrc.includes(needle));
            if (audio) audio.playbackRate = 8;
            return audio?.duration || 0;
          }, fragment);
          assert.ok(duration > 0, `${label}: localized audio has real duration`);
          await page.waitForFunction(({ needle, trackSelector }) => {
            const audio = window.__auditAudios.find((candidate) => candidate.currentSrc.includes(needle));
            return Boolean(audio?.ended && (!trackSelector || document.querySelector(trackSelector)?.hidden === true));
          }, { needle: fragment, trackSelector: track }, { timeout: 20000 });
          assert.equal(await page.locator(button).isVisible(), true, `${label}: audio control remains available after natural ended`);
          return duration;
        };
        const assertPaintedControls = async (screenId, selector) => {
          const controls = await page.locator(`#${screenId}`).evaluate((screen, controlSelector) => Array.from(screen.querySelectorAll(controlSelector)).map((button) => {
            const style = getComputedStyle(button);
            return {
              display: style.display,
              opacity: style.opacity,
              color: style.color,
              backgroundColor: style.backgroundColor,
              backgroundImage: style.backgroundImage,
            };
          }), selector);
          assert.ok(controls.length > 0, `${size.id}/${language}: ${screenId} has live controls to inspect`);
          assert.ok(controls.every((control) => control.display !== "none" && control.opacity !== "0" && control.color !== "rgba(0, 0, 0, 0)" && (control.backgroundImage !== "none" || control.backgroundColor !== "rgba(0, 0, 0, 0)")), `${size.id}/${language}: ${screenId} live controls are painted, not transparent hitboxes`);
        };
        const assertPosterSurface = async (screenId, imageSelector, options = {}) => {
          const data = await page.locator(`#${screenId}`).evaluate((screen, details) => {
            const surface = screen.querySelector(details.singleComposition ? ".adaptive-template-poster-viewport" : ".adaptive-poster-edge-surface");
            const edge = screen.querySelector(".adaptive-poster-edge-extension");
            const image = screen.querySelector(details.selector);
            const frame = image?.closest(".adaptive-template-poster-frame, section");
            const surfaceBox = surface?.getBoundingClientRect();
            const frameBox = frame?.getBoundingClientRect();
            return {
              loaded: Boolean(image?.complete && image?.naturalWidth > 0),
              objectFit: image ? getComputedStyle(image).objectFit : "",
              edge: Boolean(edge),
              source: edge?.dataset.posterSource || "",
              background: surface ? getComputedStyle(surface).backgroundImage : "none",
              surfaceWidth: surfaceBox?.width || 0,
              surfaceHeight: surfaceBox?.height || 0,
              frameWidth: frameBox?.width || 0,
              frameHeight: frameBox?.height || 0,
              scrollHeight: surface?.scrollHeight || 0,
              clientHeight: surface?.clientHeight || 0,
              overflowY: surface ? getComputedStyle(surface).overflowY : "",
            };
          }, { selector: imageSelector, singleComposition: Boolean(options.singleComposition) });
          assert.equal(data.loaded, true, `${size.id}/${language}: ${screenId} poster resource is loaded`);
          assert.ok(data.surfaceWidth > 0 && data.surfaceHeight > 0 && data.frameWidth > 0 && data.frameHeight > 0, `${size.id}/${language}: ${screenId} surface and composition are measurable`);
          if (options.singleComposition) {
            assert.equal(data.edge, false, `${size.id}/${language}: ${screenId} does not create a second image layer`);
            assert.ok(Math.abs(data.surfaceWidth - data.frameWidth) < 1, `${size.id}/${language}: ${screenId} composition reaches the surface width`);
            assert.ok(data.frameHeight >= data.surfaceHeight - 1, `${size.id}/${language}: ${screenId} keeps the full-height composition available by scroll`);
            assert.ok(data.scrollHeight >= data.clientHeight && data.overflowY !== "hidden", `${size.id}/${language}: ${screenId} exposes the complete composition through a scrollable viewport`);
          } else {
            assert.equal(data.edge, true, `${size.id}/${language}: ${screenId} has a declared decorative layer`);
            assert.ok(data.background.includes("gradient"), `${size.id}/${language}: ${screenId} side treatment is a declared source-derived gradient, not a generic band`);
          }
          return data;
        };
        const completeBeautyFormatAudio = async ({ button, fragment, label }) => {
          const formatCode = await page.locator(button).getAttribute("data-beauty-audio-format");
          assert.ok(formatCode, `${label}: format audio control carries its format code`);
          await page.locator(button).click();
          await page.waitForFunction(({ needle, code }) => {
            const matches = window.__auditAudios.filter((candidate) => candidate.dataset.format === code && candidate.currentSrc.includes(needle));
            const audio = matches[matches.length - 1];
            return Boolean(audio && Number.isFinite(audio.duration) && audio.duration > 0);
          }, { needle: fragment, code: formatCode }, { timeout: 15000 });
          const duration = await page.evaluate(({ needle, code }) => {
            const matches = window.__auditAudios.filter((candidate) => candidate.dataset.format === code && candidate.currentSrc.includes(needle));
            const audio = matches[matches.length - 1];
            if (audio) audio.playbackRate = 8;
            return audio?.duration || 0;
          }, { needle: fragment, code: formatCode });
          await page.waitForFunction(({ needle, code, selector }) => {
            const matches = window.__auditAudios.filter((candidate) => candidate.dataset.format === code && candidate.currentSrc.includes(needle));
            const audio = matches[matches.length - 1];
            const button = document.querySelector(selector);
            return Boolean(audio?.ended && button?.getAttribute("aria-pressed") === "false");
          }, { needle: fragment, code: formatCode, selector: button }, { timeout: 20000 });
          assert.ok(duration > 0, `${label}: format audio has real duration`);
          return duration;
        };

        assert.equal(await activeId(), "s-intro");
        await snap("intro");
        const intro = page.locator("#s-intro");
        const introPoster = intro.locator(".adaptive-intro-poster-image");
        await introPoster.evaluate((image) => image.decode());
        assert.ok(await introPoster.evaluate((image, language) => image.complete && image.naturalWidth > 0 && image.getAttribute("src").includes(language === "en" ? "presentation-accueil-en.webp" : "presentation-accueil.webp"), language), "the localized Accueil poster must load");
        await assertPosterSurface("s-intro", ".adaptive-intro-poster-image");
        assert.equal(await intro.locator(".adaptive-page > img.presentation-img").count(), 0, "the Accueil poster is owned by its responsive poster frame");
        assert.equal(await intro.locator(".adaptive-page > .adaptive-header").evaluate((header) => getComputedStyle(header).display), "none", "Accueil must not reintroduce the legacy header band");
        const introFrame = await intro.locator(".adaptive-intro-poster-frame").boundingBox();
        assert.ok(introFrame && introFrame.y <= 1 && introFrame.height >= size.height - 2, "Accueil poster owns the full viewport without a white band");
        assert.equal(await intro.locator("#pres-hot-audio").isVisible(), true);
        assert.equal(await intro.locator("#intro-next").isVisible(), true);
        const introAudioDuration = await completeSpokenAudio({ button: "#pres-hot-audio", track: "#pres-track", fragment: `vo-accueil-presentation.mp3`, label: `${size.id}/${language} Accueil voice` });
        await page.locator("#intro-next").click();
        await snap("sector");

        await page.locator('#s-sector [data-sec="commerce"]').click();
        assert.equal(await activeId(), "s-presentation-commerce");
        await page.waitForTimeout(450);
        assert.equal(await page.locator("#s-presentation-commerce .adaptive-showcase-card").count(), 0);
        const commercePoster = page.locator("#s-presentation-commerce .adaptive-commerce-poster-image");
        assert.equal(await commercePoster.count(), 1);
        assert.equal(await commercePoster.isVisible(), true);
        assert.ok((await commercePoster.getAttribute("src")).includes(language === "en" ? "presentation-commerce-en.webp" : "presentation-commerce.webp"));
        await assertPosterSurface("s-presentation-commerce", ".adaptive-commerce-poster-image");
        assert.equal(await page.locator("#s-presentation-commerce .adaptive-page > img.presentation-img").count(), 0);
        const commerceNextBefore = await page.locator("#com-next").boundingBox();
        await page.locator("#com-pres-hot").click();
        await page.waitForFunction(() => document.querySelector("#com-track")?.hidden === false, null, { timeout: 10000 });
        const commerceNextDuring = await page.locator("#com-next").boundingBox();
        assert.ok(commerceNextBefore && commerceNextDuring && Math.abs(commerceNextBefore.y - commerceNextDuring.y) < 1, "Commerce Next stays fixed when audio starts");
        await page.waitForFunction((needle) => window.__auditAudios.some((candidate) => candidate.currentSrc.includes(needle) && Number.isFinite(candidate.duration) && candidate.duration > 0), "vo-secteur-commerce.mp3", { timeout: 15000 });
        const commerceAudioDuration = await page.evaluate(() => {
          const audio = window.__auditAudios.find((candidate) => candidate.currentSrc.includes("vo-secteur-commerce.mp3"));
          if (audio) audio.playbackRate = 8;
          return audio?.duration || 0;
        });
        await page.waitForFunction(() => {
          const audio = window.__auditAudios.find((candidate) => candidate.currentSrc.includes("vo-secteur-commerce.mp3"));
          return Boolean(audio?.ended && document.querySelector("#com-track")?.hidden === true);
        }, null, { timeout: 20000 });
        assert.ok(commerceAudioDuration > 0, `${size.id}/${language} Commerce voice has real duration`);
        assert.equal(await page.locator("#com-pres-hot").isVisible(), true, `${size.id}/${language} Commerce voice returns after natural ended`);
        assert.ok(requestedAudio.some((url) => url.includes(`/${language === "en" ? "en/" : ""}vo-secteur-commerce.mp3`)), "Commerce narration uses the selected language");
        await page.locator("#com-next").click();
        await snap("formats-commerce");
        assert.equal(await page.locator("#s-formats-commerce .adaptive-option").count(), 4);
        assert.equal(await page.locator("#s-formats-commerce .adaptive-option-photo").count(), 4);
        assert.equal(await page.locator("#s-formats-commerce .adaptive-page > img.presentation-img").count(), 0);
        assert.deepEqual(await page.locator("#s-formats-commerce .adaptive-option-title").allInnerTexts(), language === "fr"
          ? ["Présente tes produits", "Montre tes nouveaux articles", "Montre comment utiliser ton produit", "Mets en avant tes promotions"]
          : ["Present your products", "Show your new arrivals", "Show how to use your product", "Feature your promotions"]);
        if (size.id === "small") {
          const commerceScroll = page.locator("#s-formats-commerce .adaptive-scroll");
          const commerceScrollState = await commerceScroll.evaluate((node) => ({ scrollHeight: node.scrollHeight, clientHeight: node.clientHeight }));
          if (commerceScrollState.scrollHeight > commerceScrollState.clientHeight + 1) {
            await commerceScroll.evaluate((node) => { node.scrollTop = node.scrollHeight; });
            await snap("formats-commerce-bottom");
            assert.equal(await page.locator('#s-formats-commerce [data-format="t4"]').isVisible(), true, "Commerce T4 remains reachable by explicit scroll on 320×640");
            await commerceScroll.evaluate((node) => { node.scrollTop = 0; });
          }
        }
        await page.locator('#s-formats-commerce [data-format="t2"]').click();
        await snap("montre");
        assert.ok(await page.locator("#s-montre .adaptive-template-poster-image").evaluate((image, language) => image.complete && image.naturalWidth > 0 && image.getAttribute("src").includes(language === "en" ? "montre-en.webp" : "montre.webp"), language), "Écoute bien keeps the exact localized official poster");
        await assertPosterSurface("s-montre", ".adaptive-template-poster-image", { singleComposition: true });
        await assertPaintedControls("s-montre", ".adaptive-template-poster-back,#montre-hot,#montre-next");
        assert.equal(await page.locator("#s-montre .adaptive-template-poster-frame").evaluate((frame) => { const image = frame.querySelector(".adaptive-template-poster-image"); const box = frame.getBoundingClientRect(); return image && box.width > 0 && box.height > 0 && getComputedStyle(image).objectFit === "contain"; }), true, "Écoute bien uses one proportional poster frame");
        const montreListenBox = await page.locator("#montre-hot").boundingBox();
        const montreNextBox = await page.locator("#montre-next").boundingBox();
        assert.ok(montreListenBox && montreNextBox && montreNextBox.y - (montreListenBox.y + montreListenBox.height) <= 42, "Écoute bien keeps the validated compact gap without a white band");
        const montreNextBefore = montreNextBox;
        await page.locator("#montre-hot").click();
        await page.waitForFunction(() => document.querySelector("#montre-track")?.hidden === false, null, { timeout: 10000 });
        assert.equal(await page.locator("#montre-hot").isHidden(), true, "Écoute bien hides the live listen control while playing");
        const montreNextDuring = await page.locator("#montre-next").boundingBox();
        assert.ok(montreNextBefore && montreNextDuring && Math.abs(montreNextBefore.y - montreNextDuring.y) < 1, "template Next stays fixed when audio starts");
        await page.waitForFunction((needle) => window.__auditAudios.some((candidate) => candidate.currentSrc.includes(needle) && Number.isFinite(candidate.duration) && candidate.duration > 0), "vo-montre-t2.mp3", { timeout: 15000 });
        const montreAudioDuration = await page.evaluate(() => {
          const audio = window.__auditAudios.find((candidate) => candidate.currentSrc.includes("vo-montre-t2.mp3"));
          if (audio) audio.playbackRate = 8;
          return audio?.duration || 0;
        });
        await page.waitForFunction(() => {
          const audio = window.__auditAudios.find((candidate) => candidate.currentSrc.includes("vo-montre-t2.mp3"));
          return Boolean(audio?.ended && document.querySelector("#montre-track")?.hidden === true);
        }, null, { timeout: 15000 });
        assert.ok(montreAudioDuration > 0, `${size.id}/${language} selected template voice has real duration`);
        assert.equal(await page.locator("#montre-hot").isVisible(), true, `${size.id}/${language} selected template voice returns after natural ended`);
        assert.ok(requestedAudio.some((url) => url.includes(`/${language === "en" ? "en/" : ""}vo-montre-t2.mp3`)), "template narration uses the selected language");
        await page.locator("#montre-next").click();
        await snap("questions-top");
        const inputs = page.locator("#s-questions .field:not([hidden]) input");
        for (let index = 0; index < await inputs.count(); index++) await inputs.nth(index).fill(`Visual ${index + 1}`);
        const reducedHeight = size.id === "small" ? 360 : size.id === "compact" ? 420 : 560;
        await page.setViewportSize({ width: size.width, height: reducedHeight });
        await inputs.last().focus();
        await inputs.last().scrollIntoViewIfNeeded();
        const inputBox = await inputs.last().boundingBox();
        assert.ok(inputBox && inputBox.y >= 0 && inputBox.y + inputBox.height <= reducedHeight, "focused question stays visible in reduced-height viewport");
        await page.setViewportSize({ width: size.width, height: size.height });
        await page.locator("#questions-next").click();
        assert.equal(await activeId(), "s-guide-intro");
        await page.locator("#guide-intro-next").click();
        assert.equal(await activeId(), "s-capture");
        await snap("scene-1-guide");
        await goTo("s-film-intro");
        await pageVisibleControls("s-film-intro");
        assert.equal(await page.locator("#s-film-intro .adaptive-film-poster-image").count(), 1);
        assert.equal(await page.locator("#s-film-intro .adaptive-film-poster-image").isVisible(), true);
        await assertPosterSurface("s-film-intro", ".adaptive-film-poster-image");
        assert.equal(await page.locator("#s-film-intro .adaptive-page > img.film-intro-img").count(), 0);
        await snap("film-intro");

        // Restauration is checked as the same live route at every viewport.
        await goTo("s-presentation-resto");
        await pageVisibleControls("s-presentation-resto");
        assert.equal(await page.locator("#s-presentation-resto .adaptive-showcase-card").count(), 0);
        assert.equal(await page.locator("#s-presentation-resto .adaptive-resto-poster-image").count(), 1);
        assert.equal(await page.locator("#s-presentation-resto .adaptive-resto-poster-image").isVisible(), true);
        await assertPosterSurface("s-presentation-resto", ".adaptive-resto-poster-image");
        await snap("presentation-resto");
        await goTo("s-formats-resto");
        await pageVisibleControls("s-formats-resto");
        assert.equal(await page.locator("#s-formats-resto .adaptive-option").count(), 0);
        assert.equal(await page.locator("#s-formats-resto .adaptive-resto-formats-image").count(), 1);
        assert.equal(await page.locator("#s-formats-resto .adaptive-resto-formats-image").isVisible(), true);
        await assertPosterSurface("s-formats-resto", ".adaptive-resto-formats-image");
        assert.equal(await page.locator("#s-formats-resto .adaptive-resto-format-hit[data-format]").count(), 4);
        assert.equal(await page.locator("#s-formats-resto .adaptive-resto-format-pointer-mask").count(), 0);
        const restoResponsive = await page.locator("#s-formats-resto").evaluate((screen) => {
          const viewport = screen.querySelector(".adaptive-resto-formats-viewport");
          const vr = viewport.getBoundingClientRect();
          const controls = Array.from(screen.querySelectorAll(".adaptive-resto-format-hit[data-format]"));
          return {
            viewport: { y: vr.y, bottom: vr.bottom, height: vr.height },
            boxes: controls.map((button) => { const r = button.getBoundingClientRect(); const s = getComputedStyle(button); return { y: r.y, bottom: r.bottom, width: r.width, height: r.height, color: s.color, background: s.backgroundImage, opacity: s.opacity }; }),
            scrollHeight: viewport.scrollHeight,
            clientHeight: viewport.clientHeight,
          };
        });
        assert.ok(restoResponsive.boxes.every((box) => box.width > 0 && box.height > 0 && box.opacity !== "0" && box.background !== "none"), "Restauration format actions must be visible painted controls");
        const fourthResto = restoResponsive.boxes[3];
        assert.ok((fourthResto.bottom <= restoResponsive.viewport.bottom + 1) || restoResponsive.scrollHeight > restoResponsive.clientHeight + 1, "Restauration fourth action is visible or scroll is explicit");
        await snap("formats-resto");

        // Beauty keeps the selected specialty and real per-format narration.
        for (const specialty of ["coiffeur", "coiffeuse", "estheticienne"]) {
          await goTo("s-specialty");
          await page.locator(`#s-specialty [data-specialty="${specialty}"]`).click();
          assert.equal(await activeId(), "s-presentation-beaute");
          assert.equal(await page.locator("#s-presentation-beaute .adaptive-showcase-card").count(), 0);
          assert.equal(await page.locator("#s-presentation-beaute .adaptive-beauty-mascot").count(), 1);
          assert.equal(await page.locator("#s-presentation-beaute .adaptive-beauty-mascot").evaluate((image) => image.complete && image.naturalWidth > 0), true);
          await assertPosterSurface("s-presentation-beaute", ".adaptive-beauty-mascot");
          const expectedVoice = { coiffeur: "vo-presentation-coiffeur.mp3", coiffeuse: "vo-presentation-coiffeuse.mp3", estheticienne: "vo-presentation-esth.mp3" }[specialty];
          const beautyPresentationDuration = await completeSpokenAudio({ button: "#beaute-pres-hot", track: "#beaute-pres-track", fragment: expectedVoice, label: `${size.id}/${language} ${specialty} presentation voice` });
          assert.ok(beautyPresentationDuration > 0);
          await snap(`presentation-beaute-${specialty}`);
          await goTo("s-formats-beaute");
          assert.equal(await page.locator("#s-formats-beaute .adaptive-option").count(), 3);
          assert.equal(await page.locator("#s-formats-beaute .adaptive-format-audio").count(), 3);
          const beautyFormatButton = '#s-formats-beaute [data-beauty-audio-format="b1"]';
          const beautyFormatDuration = await completeBeautyFormatAudio({ button: beautyFormatButton, fragment: expectedVoice, label: `${size.id}/${language} ${specialty} format voice` });
          assert.ok(beautyFormatDuration > 0);
          assert.ok(requestedAudio.some((url) => url.includes(`/${language === "en" ? "en/" : ""}${expectedVoice}`)), `${specialty} uses its available ${language.toUpperCase()} voice`);
          await page.locator('#s-formats-beaute [data-format="b1"]').click();
          assert.equal(await activeId(), "s-montre");
        }

        // Generic pass/result routes must also remain live and scrollable.
        for (const id of ["s-abonnement", "s-pays", "s-abo-choix", "s-payer", "s-no-network", "s-loading", "s-result", "s-result-express", "s-result-pro", "s-fin-abo"]) {
          await goTo(id);
          await pageVisibleControls(id);
          assert.equal(await page.locator(`#${id} .adaptive-page > img.presentation-img, #${id} .adaptive-page > img.result-img, #${id} .adaptive-page > img.load-img`).count(), 0, `${id} has no flattened page surface`);
          if (id === "s-result") {
            assert.equal(await page.locator("#s-result .adaptive-result-poster-image").count(), 1, "the base result keeps its approved poster");
            assert.equal(await page.locator("#s-result .adaptive-result-poster-image").isVisible(), true);
            await assertPosterSurface("s-result", ".adaptive-result-poster-image");
            await assertPaintedControls("s-result", ".adaptive-result-hotspot");
            assert.equal(await page.locator("#s-result .adaptive-result-video").count(), 0, "native output owns the final video preview");
            assert.equal(await page.locator("#s-result #credit-digit-t").evaluate((element) => element.textContent), "3");
            assert.equal(await page.locator("#s-result #credit-digit").isVisible(), true, "the live balance digit is visible over the approved badge");
            await page.locator("#s-result #result-play").click();
            await page.waitForFunction(() => document.querySelector("#s-result #result-toast")?.classList.contains("is-visible") === true);
            await page.locator("#s-result #result-save").click();
            await page.waitForTimeout(60);
            assert.equal(await page.evaluate(() => window.__vitrineCredits.get()), 2, "first successful browser output uses one credit");
            await page.locator("#s-result #result-whatsapp").click();
            await page.locator("#s-result #result-save").click();
            assert.equal(await page.evaluate(() => window.__vitrineCredits.get()), 2, "repeated share/save of one browser video never uses a second credit");
            await page.evaluate(() => { window.__vitrineOfficial.state.abonne = "express"; window.__vitrineCredits.beginVideo(); });
            await page.locator("#s-result #result-save").click();
            await page.evaluate(() => { window.__vitrineOfficial.state.abonne = null; window.__vitrineOfficial.state.dejaAbonne = true; });
            await page.locator("#s-result #result-whatsapp").click();
            assert.equal(await page.evaluate(() => window.__vitrineCredits.get()), 2, "Pass output remains unlocked after simulated expiry");
            await page.evaluate(() => { window.__vitrineOfficial.state.dejaAbonne = false; window.__vitrineCredits.beginVideo(); });
            await page.locator("#s-result #result-save").click();
            assert.equal(await page.evaluate(() => window.__vitrineCredits.get()), 1, "a genuinely new browser video uses the next credit");
            await page.evaluate(() => window.__vitrineCredits.set(3));
            for (const balance of [3, 2, 1, 0]) {
              await page.evaluate((value) => window.__vitrineCredits.set(value), balance);
              assert.equal(await page.locator("#s-result #credit-digit-t").evaluate((element) => element.textContent), String(balance));
              await snap(`result-credits-${balance}`);
            }
            await page.evaluate(() => window.__vitrineCredits.set(3));
          } else if (id.includes("result")) {
            assert.equal(await page.locator(`#${id} .adaptive-result-video`).count(), 0, `${id} waits for the native final video`);
            assert.equal(await page.locator(`#${id} .adaptive-result-preview-play`).count(), 1, `${id} has a real preview control`);
          }
          await snap(id.replace(/^s-/, ""));
        }

        await context.close();
      }
    }
    assert.deepEqual(pageErrors, [], `browser pages should have no JavaScript errors: ${pageErrors.join(" | ")}`);
    const essentialFailedRequests = failedRequests.filter((item) => !/\.(mp3|mp4)\b/.test(item));
    assert.deepEqual(essentialFailedRequests, [], `essential page/image requests should succeed: ${essentialFailedRequests.join(" | ")}`);
    const report = [
      "# V10 responsive browser live-control audit", "",
      "- Environment: headless Chromium via Playwright; touch/mobile viewport emulation; static local HTTP preview.",
      "- Viewports: small 320×640, compact 360×800 and large 430×932 CSS px.",
      "- Languages: French and English at all three sizes.",
      "- Contract: approved artwork and compositions remain in place, but actions are rebuilt as visible HTML controls; Restauration formats use the contained official planche plus four painted live buttons, never transparent hitboxes. No new showcase cards replace the validated presentation screens.",
      "- Surface contract: each family chooses its own ratio-safe treatment. Where a clean decorative field exists, it uses a source-derived gradient without copied face, logo, text, pointer or CTA; for the flattened Écoute bien poster, no side field is used and the full-width composition scrolls vertically when needed. Live poster controls are painted DOM controls rather than transparent hitboxes. The pilot records the measured resource, surface, frame and control geometry separately.",
      "- Diagnostic: see EDGE-SURFACE-DIAGNOSTIC.md for measured geometry, resource ratios, source distinctions and the per-family side treatment.",
      "- Audio contract: localized browser media files are loaded and allowed to reach a natural ended event at 8× playback for evidence; this proves the browser simulation only, not Android audio output.",
      "- Result contract: the base result keeps its approved poster, renders the real 3/2/1/0 balance digit over the printed default, and defers final video playback to the native renderer; this browser audit makes no native rendering claim.",
      "- Credit contract: the browser ledger shares one output identity across repeated Save/Share and simulated Pass expiry; a new video receives a new identity.",
      `- Screenshot files: ${screenshots.length}`, "- JavaScript errors: 0", "- Essential failed requests: 0", "",
      "## Screenshots", ...screenshots.map((file) => `- [${file}](./${file})`), "",
      "## Route checks", ...results.map((entry) => `- ${entry}`), "",
    ].join("\n");
    fs.writeFileSync(path.join(output, "README.md"), report);
    fs.writeFileSync(path.join(output, "audit-results.txt"), results.join("\n") + "\n");
    console.log(`PASS browser live audit: ${screenshots.length} screenshots, ${results.length} route/layout checks, 0 JS errors; evidence=${output}`);
  } finally {
    await browser.close();
    await new Promise((resolve) => server.close(resolve));
  }
}

main().catch((error) => { console.error(error); process.exitCode = 1; });
