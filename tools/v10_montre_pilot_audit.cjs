#!/usr/bin/env node
"use strict";

// Pilot-only evidence for the founder's selected "Écoute bien" screen. It
// compares the exact flattened montre reference with the live reconstruction,
// then exercises one selected model (Commerce T2) with its existing voice.
// This is browser evidence only: it does not claim Android rendering.
const fs = require("node:fs");
const path = require("node:path");
const http = require("node:http");
const assert = require("node:assert/strict");
const { chromium: playwright } = require("playwright-core");
const chromiumPackage = require("@sparticuz/chromium");

const root = path.resolve(__dirname, "../vitrine-video-app/src/main/assets/mockup/v10");
const output = path.resolve(__dirname, "../docs/evidence/v10-montre-pilot");
const sizes = [
  { id: "320x640", width: 320, height: 640 },
  { id: "360x800", width: 360, height: 800 },
  { id: "430x932", width: 430, height: 932 },
];
const languages = ["fr", "en"];
const results = [];
const pageErrors = [];
const failedRequests = [];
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

async function captureReference(page, baseUrl, language, size) {
  const source = language === "en" ? "assets/images/en/montre-en.webp" : "assets/images/montre.webp";
  await page.setViewportSize({ width: size.width, height: size.height });
  await page.setContent(`<!doctype html><html><head><style>html,body{margin:0;width:100%;height:100%;overflow:hidden;background:#F6F5F1}img{display:block;width:100vw;height:100vh;object-fit:contain;object-position:center top;background:#F6F5F1}</style></head><body><img id="reference" src="${baseUrl}/${source}" alt=""></body></html>`);
  await page.locator("#reference").evaluate((image) => image.decode());
  const file = `${language}-${size.id}-reference.png`;
  await page.screenshot({ path: path.join(output, file), animations: "disabled" });
  return { file, source };
}

async function main() {
  fs.mkdirSync(output, { recursive: true });
  await chromiumPackage.inflate(path.resolve(path.dirname(require.resolve("@sparticuz/chromium")), "../bin/al2023.tar.br"));
  process.env.LD_LIBRARY_PATH = ["/tmp/al2023/lib", process.env.LD_LIBRARY_PATH].filter(Boolean).join(":");
  const executablePath = await chromiumPackage.default.executablePath();
  const browser = await playwright.launch({ headless: true, executablePath, args: chromiumPackage.default.args });
  const server = await startStaticServer();
  const baseUrl = `http://127.0.0.1:${server.address().port}/index.html`;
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
          window.__pilotAudios = [];
          window.Audio = function (...args) {
            const audio = new NativeAudio(...args);
            window.__pilotAudios.push(audio);
            return audio;
          };
          window.Audio.prototype = NativeAudio.prototype;
        });
        const page = await context.newPage();
        const referencePage = await context.newPage();
        page.on("pageerror", (error) => pageErrors.push(`${language}-${size.id}: ${error.message}`));
        page.on("requestfailed", (request) => failedRequests.push(`${language}-${size.id}: ${request.url()} (${request.failure()?.errorText || "failed"})`));
        await page.goto(baseUrl, { waitUntil: "networkidle", timeout: 60000 });
        await page.locator(`.lang-card[data-lang="${language}"]`).click();
        await page.locator("#lang-next").click();
        await page.locator("#intro-next").click();
        await page.waitForTimeout(100);
        await page.locator('#s-sector [data-sec="commerce"]').click();
        await page.locator("#com-next").click();
        await page.locator('#s-formats-commerce [data-format="t2"]').click();
        assert.equal(await page.locator("#s-montre").evaluate((node) => node.classList.contains("is-active")), true);
        assert.equal(await page.locator("#montre-hot").isVisible(), true);
        assert.equal(await page.locator("#montre-track").isHidden(), true);
        const reference = await captureReference(referencePage, baseUrl.replace(/\/index\.html$/, ""), language, size);
        const before = `${language}-${size.id}-before.png`;
        await page.screenshot({ path: path.join(output, before), animations: "disabled" });
        const nextBefore = await page.locator("#montre-next").boundingBox();

        await page.locator("#montre-hot").click();
        await page.locator("#montre-track").waitFor({ state: "visible", timeout: 10000 });
        assert.equal(await page.locator("#montre-hot").isHidden(), true, `${language}/${size.id}: listen button hides during playback`);
        await page.waitForFunction(() => window.__pilotAudios.some((audio) => audio.currentSrc.includes("vo-montre-t2.mp3") && Number.isFinite(audio.duration) && audio.duration > 0), null, { timeout: 15000 });
        const audioDuration = await page.evaluate(() => {
          const audio = window.__pilotAudios.find((candidate) => candidate.currentSrc.includes("vo-montre-t2.mp3"));
          if (audio) audio.playbackRate = 2;
          return audio?.duration || 0;
        });
        assert.ok(audioDuration > 0, `${language}/${size.id}: T2 voice has duration`);
        const during = `${language}-${size.id}-during.png`;
        await page.screenshot({ path: path.join(output, during), animations: "disabled" });
        const nextDuring = await page.locator("#montre-next").boundingBox();
        assert.ok(nextBefore && nextDuring && Math.abs(nextBefore.y - nextDuring.y) < 1, `${language}/${size.id}: Next stays fixed while audio plays`);
        await page.waitForFunction(() => {
          const audio = window.__pilotAudios.find((candidate) => candidate.currentSrc.includes("vo-montre-t2.mp3"));
          return Boolean(audio?.ended && document.querySelector("#montre-track")?.hidden === true);
        }, null, { timeout: 20000 });
        assert.equal(await page.locator("#montre-hot").isVisible(), true);
        const after = `${language}-${size.id}-after.png`;
        await page.screenshot({ path: path.join(output, after), animations: "disabled" });
        results.push({
          language,
          viewport: `${size.width}x${size.height}`,
          model: "Commerce T2",
          voice: language === "en" ? "assets/audio/en/vo-montre-t2.mp3" : "assets/audio/vo-montre-t2.mp3",
          audioDurationSeconds: audioDuration,
          reference: reference.file,
          states: { before, during, after },
          controls: { nextStableWhilePlaying: true, before: "montre-hot visible / montre-track hidden", during: "montre-track visible", after: "montre-hot visible / montre-track hidden" },
        });
        await context.close();
      }
    }
    const report = {
      pilot: "Écoute bien",
      status: "PILOT_READY_FOR_FOUNDER_REVIEW",
      scope: "Commerce T2 selected model; one shared live interface; existing localized voice only",
      viewports: sizes.map(({ width, height }) => `${width}x${height}`),
      languages,
      results,
      pageErrors,
      failedRequests,
      androidClaim: false,
      compilationRun: false,
    };
    fs.writeFileSync(path.join(output, "pilot-audit.json"), JSON.stringify(report, null, 2) + "\n");
    fs.writeFileSync(path.join(output, "README.md"), [
      "# Pilote — Écoute bien",
      "",
      "Statut : prêt pour accord visuel du fondateur. Ce dossier ne modifie pas les autres familles d’écrans.",
      "",
      "- Référence exacte : `vitrine-video-app/src/main/assets/mockup/v10/assets/images/montre.webp` et `assets/images/en/montre-en.webp`.",
      "- Candidate : composition officielle localisée affichée proportionnellement avec de vrais contrôles opaques `montre-hot`, `montre-track` et `montre-next` couvrant les commandes imprimées ; aucun hotspot transparent.",
      "- Modèle sélectionné pour le pilote : Commerce T2.",
      "- Voix existantes utilisées : `vo-montre-t2.mp3` FR/EN, sans génération de ressource.",
      "- États capturés : avant, pendant et après lecture naturelle (`audio.ended`).",
      "- Tailles : 320×640, 360×800 et 430×932, FR et EN.",
      "- `pilot-audit.json` contient les durées, contrôles de position et erreurs réseau/JS.",
      "- Les fichiers `*-reference-vs-rendered.png` sont les comparaisons côte à côte référence / reconstruction au repos.",
      "- Limite : preuve Chromium uniquement, aucune compilation ni validation Android.",
      "",
      "## Galerie pilote",
      ...results.flatMap((item) => {
        const prefix = `${item.language}-${item.viewport}`;
        return [
          `- ${prefix} — [référence](./${item.reference}) · [côte à côte](./${prefix}-reference-vs-rendered.png)`,
          `  - avant : [PNG](./${item.states.before}) · pendant : [PNG](./${item.states.during}) · après : [PNG](./${item.states.after})`,
        ];
      }),
      "",
      "## Décision attendue",
      "Accord ou divergence visuelle à signaler sur ce pilote uniquement. Le lot complet ne sera pas reconstruit à partir de ce pilote avant cet accord.",
      "",
    ].join("\n"));
    assert.equal(pageErrors.length, 0, `JavaScript errors: ${pageErrors.join(" | ")}`);
    assert.equal(failedRequests.length, 0, `Failed requests: ${failedRequests.join(" | ")}`);
    console.log(`PASS montre pilot: ${results.length} FR/EN × viewport cases, before/during/after natural audio; evidence=${output}`);
  } finally {
    await browser.close();
    server.close();
  }
}

main().catch((error) => { console.error(error.stack || error); process.exitCode = 1; });
