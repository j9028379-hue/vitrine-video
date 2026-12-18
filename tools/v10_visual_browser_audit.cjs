#!/usr/bin/env node
"use strict";

// Browser-rendered V10 live-control audit. It deliberately runs without the
// Android bridge so the browser preview exercises the real HTML controls. The
// native bridge/camera/result contracts are covered by test_v10_native_flow.js.
const fs = require("node:fs");
const path = require("node:path");
const http = require("node:http");
const assert = require("node:assert/strict");
const { chromium: playwright } = require("playwright-core");
const chromiumPackage = require("@sparticuz/chromium");

const root = path.resolve(__dirname, "../vitrine-video-app/src/main/assets/mockup/v10");
const output = path.resolve(__dirname, "../docs/evidence/v10-adaptive-browser");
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

        assert.equal(await activeId(), "s-intro");
        await snap("intro");
        const intro = page.locator("#s-intro");
        const introPoster = intro.locator(".adaptive-intro-poster-image");
        await introPoster.evaluate((image) => image.decode());
        assert.ok(await introPoster.evaluate((image, language) => image.complete && image.naturalWidth > 0 && image.getAttribute("src").includes(language === "en" ? "presentation-accueil-en.webp" : "presentation-accueil.webp"), language), "the localized Accueil poster must load");
        assert.equal(await intro.locator(".adaptive-page > img.presentation-img").count(), 0, "the Accueil poster is owned by its responsive poster frame");
        assert.equal(await intro.locator("#pres-hot-audio").isVisible(), true);
        assert.equal(await intro.locator("#intro-next").isVisible(), true);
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
        assert.equal(await page.locator("#s-presentation-commerce .adaptive-page > img.presentation-img").count(), 0);
        const commerceNextBefore = await page.locator("#com-next").boundingBox();
        await page.locator("#com-pres-hot").click();
        await page.waitForFunction(() => document.querySelector("#com-track")?.hidden === false, null, { timeout: 10000 });
        const commerceNextDuring = await page.locator("#com-next").boundingBox();
        assert.ok(commerceNextBefore && commerceNextDuring && Math.abs(commerceNextBefore.y - commerceNextDuring.y) < 1, "Commerce Next stays fixed when audio starts");
        assert.ok(requestedAudio.some((url) => url.includes(`/${language === "en" ? "en/" : ""}vo-secteur-commerce.mp3`)), "Commerce narration uses the selected language");
        await page.locator("#com-next").click();
        await snap("formats-commerce");
        assert.equal(await page.locator("#s-formats-commerce .adaptive-option").count(), 4);
        assert.equal(await page.locator("#s-formats-commerce .adaptive-option-photo").count(), 4);
        assert.equal(await page.locator("#s-formats-commerce .adaptive-page > img.presentation-img").count(), 0);
        assert.deepEqual(await page.locator("#s-formats-commerce .adaptive-option-title").allInnerTexts(), language === "fr"
          ? ["Présente tes produits", "Montre tes nouveaux articles", "Montre comment utiliser ton produit", "Mets en avant tes promotions"]
          : ["Present your products", "Show your new arrivals", "Show how to use your product", "Feature your promotions"]);
        await page.locator('#s-formats-commerce [data-format="t2"]').click();
        await snap("montre");
        assert.ok(await page.locator("#s-montre .adaptive-template-presenter").evaluate((image) => image.complete && image.naturalWidth > 0));
        assert.ok(await page.locator("#s-montre .adaptive-template-header-art").evaluate((image) => image.complete && image.naturalWidth > 0));
        const montreNextBefore = await page.locator("#montre-next").boundingBox();
        await page.locator("#montre-hot").click();
        await page.waitForFunction(() => document.querySelector("#montre-track")?.hidden === false, null, { timeout: 10000 });
        const montreNextDuring = await page.locator("#montre-next").boundingBox();
        assert.ok(montreNextBefore && montreNextDuring && Math.abs(montreNextBefore.y - montreNextDuring.y) < 1, "template Next stays fixed when audio starts");
        assert.ok(requestedAudio.some((url) => url.includes(`/${language === "en" ? "en/" : ""}vo-montre-t2.mp3`)), "template narration uses the selected language");
        await page.locator("#montre-next").click();
        await snap("questions-top");
        const inputs = page.locator("#s-questions .field:not([hidden]) input");
        for (let index = 0; index < await inputs.count(); index++) await inputs.nth(index).fill(`Visual ${index + 1}`);
        await page.setViewportSize({ width: size.width, height: size.id === "compact" ? 420 : 560 });
        await inputs.last().focus();
        await inputs.last().scrollIntoViewIfNeeded();
        const inputBox = await inputs.last().boundingBox();
        assert.ok(inputBox && inputBox.y >= 0 && inputBox.y + inputBox.height <= (size.id === "compact" ? 420 : 560), "focused question stays visible in reduced-height viewport");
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
        assert.equal(await page.locator("#s-film-intro .adaptive-page > img.film-intro-img").count(), 0);
        await snap("film-intro");

        // Restauration is checked as the same live route at every viewport.
        await goTo("s-presentation-resto");
        await pageVisibleControls("s-presentation-resto");
        assert.equal(await page.locator("#s-presentation-resto .adaptive-showcase-card").count(), 0);
        assert.equal(await page.locator("#s-presentation-resto .adaptive-resto-poster-image").count(), 1);
        assert.equal(await page.locator("#s-presentation-resto .adaptive-resto-poster-image").isVisible(), true);
        await snap("presentation-resto");
        await goTo("s-formats-resto");
        await pageVisibleControls("s-formats-resto");
        assert.equal(await page.locator("#s-formats-resto .adaptive-option").count(), 0);
        assert.equal(await page.locator("#s-formats-resto .adaptive-resto-formats-image").count(), 1);
        assert.equal(await page.locator("#s-formats-resto .adaptive-resto-formats-image").isVisible(), true);
        assert.equal(await page.locator("#s-formats-resto .adaptive-resto-format-hit[data-format]").count(), 4);
        assert.equal(await page.locator("#s-formats-resto .adaptive-resto-format-pointer-mask").count(), 0);
        await snap("formats-resto");

        // Beauty keeps the selected specialty and real per-format narration.
        for (const specialty of ["coiffeur", "coiffeuse", "estheticienne"]) {
          await goTo("s-specialty");
          await page.locator(`#s-specialty [data-specialty="${specialty}"]`).click();
          assert.equal(await activeId(), "s-presentation-beaute");
          assert.equal(await page.locator("#s-presentation-beaute .adaptive-showcase-card").count(), 0);
          assert.equal(await page.locator("#s-presentation-beaute .adaptive-beauty-mascot").count(), 1);
          assert.equal(await page.locator("#s-presentation-beaute .adaptive-beauty-mascot").evaluate((image) => image.complete && image.naturalWidth > 0), true);
          await snap(`presentation-beaute-${specialty}`);
          await goTo("s-formats-beaute");
          assert.equal(await page.locator("#s-formats-beaute .adaptive-option").count(), 3);
          assert.equal(await page.locator("#s-formats-beaute .adaptive-format-audio").count(), 3);
          const expectedVoice = { coiffeur: "vo-presentation-coiffeur.mp3", coiffeuse: "vo-presentation-coiffeuse.mp3", estheticienne: "vo-presentation-esth.mp3" }[specialty];
          await page.locator('#s-formats-beaute [data-beauty-audio-format="b1"]').click();
          await page.waitForTimeout(100);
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
            assert.equal(await page.locator("#s-result .adaptive-result-video").count(), 0, "native output owns the final video preview");
            assert.equal(await page.locator("#s-result #credit-digit-t").evaluate((element) => element.textContent), "3");
            await page.locator("#s-result #result-play").click();
            await page.waitForFunction(() => document.querySelector("#s-result #result-toast")?.classList.contains("is-visible") === true);
            await page.evaluate(() => window.__vitrineCredits.set(2));
            assert.equal(await page.locator("#s-result #credit-digit-t").evaluate((element) => element.textContent), "2");
            await page.evaluate(() => window.__vitrineCredits.set(1));
            assert.equal(await page.locator("#s-result #credit-digit-t").evaluate((element) => element.textContent), "1");
            await page.evaluate(() => window.__vitrineCredits.set(0));
            assert.equal(await page.locator("#s-result #credit-digit-t").evaluate((element) => element.textContent), "0");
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
      "- Viewports: compact 360×800 CSS px and large 430×932 CSS px.",
      "- Languages: French and English at both sizes.",
      "- Contract: approved poster screens (Accueil, Commerce, Restauration, filming setup and base result) remain responsive poster surfaces with real HTML actions; Beauty and Écoute bien keep their approved live reconstructions; Restauration formats use one official poster plus four real hit controls.",
      "- Result contract: the base result keeps its approved poster and defers final video playback to the native renderer; this browser audit makes no native rendering claim.",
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
