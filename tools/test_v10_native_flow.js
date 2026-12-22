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
const adaptivePath = path.join(mockupDir, "adaptive-v10-ui.js");
const adaptiveCssPath = path.join(mockupDir, "adaptive-v10-ui.css");
const nativeMainPath = path.join(root, "vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt");
const nativeMainSource = fs.readFileSync(nativeMainPath, "utf8");
const bridgeSource = fs.readFileSync(bridgePath, "utf8");
const adaptiveSource = fs.readFileSync(adaptivePath, "utf8");
const adaptiveCssSource = fs.readFileSync(adaptiveCssPath, "utf8");
const bridgeTag = '<script src="android-v10-bridge.js" defer></script>';
const adaptiveTag = '<script src="adaptive-v10-ui.js" defer></script>';
let html = fs.readFileSync(htmlPath, "utf8");
assert.ok(html.includes(bridgeTag), "the official page must include the Android bridge");
assert.ok(html.includes(adaptiveTag), "the official page must include the adaptive UI controller");
// Snapshot the official controls and source images before responsive hydration;
// every identified action and visual must still exist inside its screen after it.
const sourceInventory = `<script>window.__v10SourceInventory = Object.fromEntries(Array.from(document.querySelectorAll(".screen")).map(screen => [screen.id, { controls: Array.from(screen.querySelectorAll("button,input,textarea,select")).map(el => el.id).filter(Boolean), images: Array.from(screen.querySelectorAll("img")).map(img => img.getAttribute("data-img-fr") || img.getAttribute("src")).filter(Boolean) }]));</script>`;
html = html.replace(adaptiveTag, () => `${sourceInventory}<script>${adaptiveSource}</script>`);
html = html.replace(bridgeTag, () => `<script>${bridgeSource}</script>`);

const nativeCameraCalls = [];
const selectedPackages = [];
const savedResponses = [];
const jsErrors = [];
const virtualConsole = new VirtualConsole();
virtualConsole.on("jsdomError", (error) => jsErrors.push(error));

const dom = new JSDOM(html, {
  url: "https://appassets.vitrinevideo.local/mockup/v10/index.html#s-sector",
  runScripts: "dangerously",
  pretendToBeVisual: true,
  virtualConsole,
  beforeParse(window) {
    window.VitrineAndroid = {
      openSceneCamera(sceneIndex) { nativeCameraCalls.push(sceneIndex); },
      onTemplateSelected(templateId) { selectedPackages.push(templateId); },
      saveResponses(json) { savedResponses.push(JSON.parse(json)); },
      onWebReady() { window.__nativeWebReady = true; window.VitrineNativeCallback.markNativeRestoreComplete(); },
    };
    window.matchMedia = () => ({ matches: true, addEventListener() {}, removeEventListener() {} });
    window.scrollTo = () => {};
    window.HTMLMediaElement.prototype.load = function () {};
    window.HTMLMediaElement.prototype.play = function () { return Promise.resolve(); };
    window.HTMLMediaElement.prototype.pause = function () {};
  },
});

function assertNoMockRecording(targetDom = dom) {
  const { document, __vitrineOfficial: ui } = targetDom.window;
  assert.equal(ui.flow.stage, "guide", "native capture must leave the WebView in guide state");
  assert.equal(ui.flow.timer, null, "the simulated recording interval must not start");
  assert.equal(document.querySelector("#flow-time"), null, "mock recording timer UI must not render");
  assert.equal(document.querySelector(".rec"), null, "mock recording screen must not render");
}

async function verifyRestoredTemplateAnswers() {
  const errors = [];
  let nativePreviewOpenCalls = 0;
  const consoleForCase = new VirtualConsole();
  consoleForCase.on("jsdomError", (error) => errors.push(error));
  const domWithRestore = new JSDOM(html, {
    url: "https://appassets.vitrinevideo.local/mockup/v10/index.html#s-sector",
    runScripts: "dangerously",
    pretendToBeVisual: true,
    virtualConsole: consoleForCase,
    beforeParse(window) {
      window.CSS = { escape(value) { return String(value); } };
      window.VitrineAndroid = {
        onWebReady() { window.VitrineNativeCallback.markNativeRestoreComplete(); },
        hasValidatedScene(sceneIndex) { return sceneIndex < 2; },
        isAllScenesValidated() { return false; },
        recordUiScene() {},
        openFinalPreview() { nativePreviewOpenCalls += 1; },
      };
      window.matchMedia = () => ({ matches: true, addEventListener() {}, removeEventListener() {} });
      window.scrollTo = () => {};
      window.HTMLMediaElement.prototype.load = function () {};
      window.HTMLMediaElement.prototype.play = function () { return Promise.resolve(); };
      window.HTMLMediaElement.prototype.pause = function () {};
    },
  });
  try {
    await new Promise((resolve) => setTimeout(resolve, 0));
    domWithRestore.window.VitrineNativeCallback.restoreSessionUi({
      templateId: "BEAUTE-COIFFEUSE-T2",
      screenId: "s-capture",
      sceneIndex: 2,
      allScenesValidated: false,
      responses: { salon: "Atelier Awa", ville: "Kandi", contact: "12345", prix: "5000" },
    });
    const ui = domWithRestore.window.__vitrineOfficial;
    assert.equal(ui.state.sector, "beaute");
    assert.equal(ui.state.specialty, "coiffeuse");
    assert.equal(ui.state.format, "b2");
    assert.equal(ui.flow.template, "b2");
    assert.equal(ui.flow.scene, 2, "restoration must return to the saved scene, not reset to scene 1");
    assert.equal(ui.state.answers["q-nom"], "Atelier Awa");
    assert.equal(ui.state.answers["q-quartier"], "Kandi");
    const typedContext = {
      screenId: "s-questions", lang: "en", sector: "commerce", specialty: null, format: "t2",
      templateId: "COMMERCE-T2", inputs: { "q-nom": "Boutique Awa", "q-produit": "Sac" }, sceneIndex: 0,
    };
    domWithRestore.window.VitrineNativeCallback.restoreSessionUi({
      screenId: "s-questions", templateId: "COMMERCE-T2", sceneIndex: 0,
      responses: { nom: "Boutique Awa", produit: "Sac" }, uiStateJson: JSON.stringify(typedContext),
    });
    assert.equal(domWithRestore.window.document.querySelector(".screen.is-active")?.id, "s-questions");
    assert.equal(domWithRestore.window.document.documentElement.lang, "en", "restore keeps the selected language");
    assert.equal(domWithRestore.window.document.querySelector("#q-nom").value, "Boutique Awa", "restore keeps partially typed values");
    const finalContext = { ...typedContext, screenId: "s-questions", templateId: "COMMERCE-T2" };
    domWithRestore.window.VitrineNativeCallback.restoreSessionUi({
      screenId: "s-result", templateId: "COMMERCE-T2", sceneIndex: 0,
      responses: {}, uiStateJson: JSON.stringify(finalContext), restoreLatestResult: true,
    });
    assert.equal(domWithRestore.window.document.querySelector(".screen.is-active")?.id, "s-result", "final result/preview route restores without replaying questions");
    domWithRestore.window.document.querySelector("#result-play").click();
    assert.equal(nativePreviewOpenCalls, 1, "the user Play control invokes the native final-video player");
    assert.deepEqual(errors, []);
  } finally {
    domWithRestore.window.close();
  }
}

function verifyBeautyVoiceInventory() {
  const audioRoot = path.join(mockupDir, "assets/audio");
  const exists = (relative) => fs.existsSync(path.join(audioRoot, relative));
  const presentationFiles = [
    "vo-presentation-coiffeur.mp3", "en/vo-presentation-coiffeur.mp3",
    "vo-presentation-coiffeuse.mp3", "en/vo-presentation-coiffeuse.mp3",
    "vo-presentation-esth.mp3", "en/vo-presentation-esth.mp3",
  ];
  presentationFiles.forEach((file) => assert.equal(exists(file), true, `Beauty presentation voice exists: ${file}`));
  ["b1-coiffeur", "b1-estheticienne", "b2-coiffeur", "b4-commun-scene1-guide-v2"].forEach((stem) => {
    const file = stem.includes("scene1") ? stem : `${stem}-scene1-guide`;
    assert.equal(exists(`${file}.mp3`), true, `Beauty guide voice exists: ${file}.mp3`);
    if (!file.startsWith("b4-")) assert.equal(exists(`en/${file}.mp3`), true, `English Beauty guide voice exists: en/${file}.mp3`);
  });
  assert.equal(exists("b1-coiffeuse-scene1-guide.mp3"), false, "no dedicated B1 Coiffeuse guide voice is present");
  assert.equal(exists("en/b1-coiffeuse-scene1-guide.mp3"), false, "no dedicated English B1 Coiffeuse guide voice is present");
  assert.equal(exists("b2-coiffeuse-scene1-guide.mp3"), false, "no dedicated B2 Coiffeuse guide voice is present");
  assert.equal(exists("en/b2-coiffeuse-scene1-guide.mp3"), false, "no dedicated English B2 Coiffeuse guide voice is present");
  assert.equal(exists("b2-estheticienne-scene1-guide.mp3"), false, "no dedicated B2 Esthéticienne guide voice is present");
  assert.equal(exists("en/b2-estheticienne-scene1-guide.mp3"), false, "no dedicated English B2 Esthéticienne guide voice is present");
  const audit = {
    missingDedicatedBanks: ["b1/coiffeuse", "b2/coiffeuse", "b2/estheticienne"],
    fallbacks: { "b1/coiffeuse": "b1/coiffeur", "b2/coiffeuse": "b2/coiffeur", "b2/estheticienne": "b2/coiffeur" },
    generated: false,
  };
  assert.deepEqual(audit.missingDedicatedBanks, ["b1/coiffeuse", "b2/coiffeuse", "b2/estheticienne"]);
  assert.equal(audit.generated, false, "the voice audit must not generate replacement assets");
}

async function verifyResultCreditsAndActions() {
  const errors = [];
  const vc = new VirtualConsole();
  vc.on("jsdomError", (error) => errors.push(error));
  const resultDom = new JSDOM(html, {
    url: "https://appassets.vitrinevideo.local/mockup/v10/index.html#s-result",
    runScripts: "dangerously",
    pretendToBeVisual: true,
    virtualConsole: vc,
    beforeParse(window) {
      window.matchMedia = () => ({ matches: true, addEventListener() {}, removeEventListener() {} });
      window.scrollTo = () => {};
      window.HTMLMediaElement.prototype.load = function () {};
      window.HTMLMediaElement.prototype.play = function () { this.dataset.playCalled = "true"; return Promise.resolve(); };
      window.HTMLMediaElement.prototype.pause = function () {};
    },
  });
  try {
    await new Promise((resolve) => setTimeout(resolve, 0));
    const { document } = resultDom.window;
    const result = document.querySelector("#s-result");
    assert.ok(result.querySelector(".adaptive-result-poster-image"), "result retains its approved poster");
    assert.equal(result.querySelectorAll(".adaptive-result-video").length, 0, "the native renderer owns the final video preview");
    assert.equal(result.querySelector("#credit-digit-t").textContent, "3");
    result.querySelector("#result-play").click();
    await Promise.resolve();
    assert.equal(result.querySelector("#result-toast").classList.contains("is-visible"), true, "Preview action reports that native rendering is required");
    result.querySelector("#result-whatsapp").click();
    assert.equal(result.querySelector("#credit-digit-t").textContent, "2", "share spends one credit");
    result.querySelector("#result-save").click();
    assert.equal(result.querySelector("#credit-digit-t").textContent, "2", "repeated save of the same video is free");
    result.querySelector("#result-whatsapp").click();
    assert.equal(result.querySelector("#credit-digit-t").textContent, "2", "repeated share of the same video is free");
    resultDom.window.__vitrineCredits.beginVideo();
    result.querySelector("#result-save").click();
    assert.equal(result.querySelector("#credit-digit-t").textContent, "1", "a distinct browser video uses one additional credit");
    result.querySelector("#result-restart").click();
    assert.equal(document.querySelector(".screen.is-active")?.id, "s-formats-commerce", "restart returns to a usable format picker");
    assert.deepEqual(errors, []);
  } finally {
    resultDom.window.close();
  }
}

async function verifyBeautyFormatSelection() {
  const selected = [];
  const errors = [];
  const consoleForCase = new VirtualConsole();
  consoleForCase.on("jsdomError", (error) => errors.push(error));
  const testDom = new JSDOM(html, {
    url: "https://appassets.vitrinevideo.local/mockup/v10/index.html#s-sector",
    runScripts: "dangerously",
    pretendToBeVisual: true,
    virtualConsole: consoleForCase,
    beforeParse(window) {
      window.VitrineAndroid = {
        onTemplateSelected(templateId) { selected.push(templateId); },
        onWebReady() { window.VitrineNativeCallback.markNativeRestoreComplete(); },
      };
      window.matchMedia = () => ({ matches: true, addEventListener() {}, removeEventListener() {} });
      window.scrollTo = () => {};
      window.HTMLMediaElement.prototype.load = function () {};
      window.HTMLMediaElement.prototype.play = function () { return Promise.resolve(); };
      window.HTMLMediaElement.prototype.pause = function () {};
      window.__createdAudios = [];
      const NativeAudio = window.Audio;
      window.Audio = function () { const player = new NativeAudio(); window.__createdAudios.push(player); return player; };
    },
  });
  try {
    await new Promise((resolve) => setTimeout(resolve, 0));
    const { document } = testDom.window;
    document.querySelector('#s-sector [data-sec="beaute"]').click();
    document.querySelector('#s-specialty [data-specialty="coiffeuse"]').click();
    await new Promise((resolve) => setTimeout(resolve, 0));
    const presentation=document.querySelector("#s-presentation-beaute");
    assert.equal(presentation.querySelectorAll(".adaptive-showcase-card").length,0,"Beauty presentation keeps one approved responsive composition without duplicate cards");
    assert.ok(presentation.querySelector(".adaptive-beauty-mascot"),"Beauty presentation must retain the selected specialty reference artwork");
    assert.ok(presentation.querySelector(".adaptive-presentation-message"),"Beauty presentation must retain its live accessible message");
    assert.equal(presentation.querySelector(".adaptive-beauty-mascot").dataset.imgFr.includes("coiffeuse-fr.webp"),true,"Coiffeuse reference artwork must switch to the selected specialty");
    const presentationAudio=presentation.querySelector("#beaute-pres-hot");
    const presentationTrack=presentation.querySelector("#beaute-pres-track");
    assert.ok(presentationAudio,"the official presentation has a real, accessible Listen control");
    presentationAudio.click();
    await new Promise((resolve) => setTimeout(resolve, 0));
    const coiffeuseVoice=testDom.window.__createdAudios.find(player => player.src.includes("vo-presentation-coiffeuse.mp3"));
    assert.ok(coiffeuseVoice,"the Coiffeuse presentation must play the specialty-specific voice file");
    assert.equal(presentationAudio.hidden,true,"the Listen button is replaced while the player is active");
    assert.equal(presentationTrack.hidden,false,"the player occupies the same control slot during playback");
    coiffeuseVoice.dispatchEvent(new testDom.window.Event("ended"));
    assert.equal(presentationAudio.hidden,false,"the Listen button returns after the narration ends");
    assert.equal(presentationTrack.hidden,true,"the player hides after the narration ends");
    const presentationNext=presentation.querySelector("#beaute-pres-next");
    assert.ok(presentationNext.querySelector(".adaptive-action-label")&&presentationNext.querySelector("svg"),"Suivant remains a real button with its visible arrow");
    presentationNext.click();
    await new Promise((resolve) => setTimeout(resolve, 0));
    const format = document.querySelector('#s-formats-beaute [data-format="b2"]');
    const title=format.querySelector(".adaptive-option-title");
    assert.equal(title.textContent,"Présente ton salon","beauty cards must show the official service label rather than an internal T-code");
    assert.equal(format.querySelector(".adaptive-code"),null,"beauty template IDs must not be shown as user-facing labels");
    const audio=document.querySelector('#s-formats-beaute [data-beauty-audio-format="b2"]');
    assert.ok(audio,"each beauty format needs a separate real audio control");
    audio.click();
    await new Promise((resolve) => setTimeout(resolve, 0));
    assert.match(document.querySelector("#s-formats-beaute")?.textContent||title.textContent,/Pause|Lire les explications/);
    assert.ok(testDom.window.__createdAudios.some(player => player.src.includes("vo-presentation-coiffeuse.mp3")), "a Coiffeuse specialty must load the Coiffeuse voice regardless of b1/b2/b4 model code");
    format.click();
    assert.deepEqual(selected, ["BEAUTE-COIFFEUSE-T2"], `one card tap must commit the selected package (seen ${selected.join(",")}; state ${testDom.window.__vitrineOfficial.state.sector}/${testDom.window.__vitrineOfficial.state.specialty}/${testDom.window.__vitrineOfficial.state.format}; screen ${document.querySelector(".screen.is-active")?.id})`);
    assert.equal(document.querySelector(".screen.is-active")?.id,"s-montre","model selection keeps the official Écoute bien screen next");
    assert.deepEqual(errors, []);
  } finally {
    testDom.window.close();
  }
}

async function verifyBeautyVoiceFollowsSpecialty() {
  const voiceBySpecialty = {
    coiffeur: "vo-presentation-coiffeur.mp3",
    coiffeuse: "vo-presentation-coiffeuse.mp3",
    estheticienne: "vo-presentation-esth.mp3",
  };
  const tierByFormat = { b1: "T1", b2: "T2", b4: "T4" };
  const cases = Object.entries(voiceBySpecialty).flatMap(([specialty, voice]) =>
    Object.entries(tierByFormat).map(([format, tier]) => ({
      specialty, format, voice, packageId: `BEAUTE-${specialty.toUpperCase()}-${tier}`,
    })));

  for (const item of cases) {
    const selected = [];
    const errors = [];
    const vc = new VirtualConsole();
    vc.on("jsdomError", error => errors.push(error));
    const testDom = new JSDOM(html, {
      url: "https://appassets.vitrinevideo.local/mockup/v10/index.html#s-sector",
      runScripts: "dangerously",
      pretendToBeVisual: true,
      virtualConsole: vc,
      beforeParse(window) {
        window.VitrineAndroid = { onTemplateSelected(id) { selected.push(id); }, onWebReady() { window.VitrineNativeCallback.markNativeRestoreComplete(); } };
        window.matchMedia = () => ({ matches: true, addEventListener() {}, removeEventListener() {} });
        window.scrollTo = () => {};
        window.HTMLElement.prototype.scrollIntoView = function () {};
        window.HTMLMediaElement.prototype.load = function () {};
        window.HTMLMediaElement.prototype.play = function () { return Promise.resolve(); };
        window.HTMLMediaElement.prototype.pause = function () {};
        window.__createdAudios = [];
        const NativeAudio = window.Audio;
        window.Audio = function () { const audio = new NativeAudio(); window.__createdAudios.push(audio); return audio; };
      },
    });
    try {
      await new Promise(resolve => setTimeout(resolve, 0));
      const { document } = testDom.window;
      document.querySelector('#s-sector [data-sec="beaute"]').click();
      document.querySelector(`#s-specialty [data-specialty="${item.specialty}"]`).click();
      document.querySelector("#beaute-pres-next").click();
      const audioControl = document.querySelector(`#s-formats-beaute [data-beauty-audio-format="${item.format}"]`);
      assert.ok(audioControl, `${item.specialty}/${item.format}: format audio control exists`);
      audioControl.click();
      await new Promise(resolve => setTimeout(resolve, 0));
      assert.ok(testDom.window.__createdAudios.some(audio => audio.src.includes(item.voice)),
        `${item.specialty} must load ${item.voice}, not the voice implied by ${item.format}`);
      document.querySelector(`#s-formats-beaute [data-format="${item.format}"]`).click();
      assert.deepEqual(selected, [item.packageId], "one model tap must select the expected specialty package");
      assert.deepEqual(errors, []);
    } finally {
      testDom.window.close();
    }
  }
}

async function verifyAllDisplayedQuestionFieldsRequired() {
  const commerceCases = ["t1", "t2", "t3", "t4"].map(format => ({
    sector: "commerce", format, expectedPackage: `COMMERCE-${format.toUpperCase()}`,
  }));
  const restoCases = ["r1", "r2", "r3", "r4"].map((format, index) => ({
    sector: "resto", format, expectedPackage: `RESTAURATION-T${index === 3 ? 5 : index + 1}`,
  }));
  const beautyCases = ["coiffeur", "coiffeuse", "estheticienne"].flatMap(specialty =>
    ["b1", "b2", "b4"].map(format => ({
      sector: "beaute", specialty, format,
      expectedPackage: `BEAUTE-${specialty.toUpperCase()}-${({ b1: "T1", b2: "T2", b4: "T4" })[format]}`,
    })));
  const cases = [...commerceCases, ...restoCases, ...beautyCases];
  const questionnaireInventory = JSON.parse(fs.readFileSync(
    path.join(root, "docs/checkpoints/MISSION_B_V17/questionnaire_inventory.json"),
    "utf8"
  ));
  const questionnaireByPackage = new Map(questionnaireInventory.packages.map(pkg => [pkg.template_id, pkg]));
  const packageIdForQuestionnaire = (item) => {
    if (item.sector === "beaute") return ({ b1: "BEAUTE-T1-ADAPTE", b2: "BEAUTE-T2", b4: "BEAUTE-T4-ADAPTE" })[item.format];
    return item.expectedPackage;
  };
  const uiKeyForQuestion = (item, inputId) => {
    const common = { "q-nom": "nom", "q-produit": "produit", "q-prix": "prix", "q-quartier": "quartier", "q-whatsapp": "whatsapp", "q-accroche": "accroche" };
    if (item.sector === "beaute") return ({ "q-nom": "salon", "q-quartier": "ville", "q-whatsapp": "contact", "q-prix": "prix" })[inputId];
    if (item.sector === "commerce" && item.format === "t3" && inputId === "q-accroche") return "demonstration";
    if (item.sector === "commerce" && item.format === "t4") return ({ "q-nom": "commerce", "q-produit": "produit", "q-prix": "habituel", "q-promo": "promo", "q-fin": "fin", "q-quartier": "localisation", "q-whatsapp": "whatsapp" })[inputId];
    if (item.sector === "resto" && item.format === "r4") return ({ "q-nom": "nom", "q-produit": "offre", "q-accroche": "contenu", "q-prix": "prix", "q-whatsapp": "whatsapp", "q-quartier": "quartier" })[inputId];
    return common[inputId];
  };
  for (const item of cases) {
    const savedResponses = [];
    const selected = [];
    const errors = [];
    const vc = new VirtualConsole();
    vc.on("jsdomError", error => errors.push(error));
    const testDom = new JSDOM(html, {
      url: "https://appassets.vitrinevideo.local/mockup/v10/index.html#s-sector",
      runScripts: "dangerously",
      pretendToBeVisual: true,
      virtualConsole: vc,
      beforeParse(window) {
        window.VitrineAndroid = {
          onTemplateSelected(id) { selected.push(id); },
          saveResponses(json) { savedResponses.push(JSON.parse(json)); },
          onWebReady() { window.VitrineNativeCallback.markNativeRestoreComplete(); },
        };
        window.matchMedia = () => ({ matches: true, addEventListener() {}, removeEventListener() {} });
        window.scrollTo = () => {};
        window.HTMLElement.prototype.scrollIntoView = function () {};
        window.HTMLMediaElement.prototype.load = function () {};
        window.HTMLMediaElement.prototype.play = function () { return Promise.resolve(); };
        window.HTMLMediaElement.prototype.pause = function () {};
      },
    });
    try {
      await new Promise(resolve => setTimeout(resolve, 0));
      const { document } = testDom.window;
      document.querySelector(`#s-sector [data-sec="${item.sector}"]`).click();
      if (item.sector === "beaute") {
        document.querySelector(`#s-specialty [data-specialty="${item.specialty}"]`).click();
        document.querySelector("#beaute-pres-next").click();
      } else if (item.sector === "commerce") document.querySelector("#com-next").click();
      else document.querySelector("#resto-next").click();
      document.querySelector(`#${item.sector === "beaute" ? "s-formats-beaute" : item.sector === "resto" ? "s-formats-resto" : "s-formats-commerce"} [data-format="${item.format}"]`).click();
      document.querySelector("#montre-next").click();
      assert.equal(document.querySelector(".screen.is-active")?.id, "s-questions", `${item.sector}/${item.format}: model selection reaches questions`);
      const allQuestions = Array.from(document.querySelectorAll("#s-questions input"));
      const visible = allQuestions.filter(input => !input.closest(".field").hidden);
      const hidden = allQuestions.filter(input => input.closest(".field").hidden);
      hidden.forEach(input => { input.value = `IGNORED ${input.id}`; });
      assert.ok(visible.length >= 3, `${item.sector}/${item.format}: visible question fields exist`);
      const packageId = packageIdForQuestionnaire(item);
      const packageContract = questionnaireByPackage.get(packageId);
      assert.ok(packageContract, `${item.sector}/${item.format}: questionnaire inventory covers ${packageId}`);
      const sourceQuestions = new Map((packageContract.form_source?.questions || []).map(question => [question.key, question]));
      visible.forEach(input => {
        const sourceKey = uiKeyForQuestion(item, input.id);
        const sourceQuestion = sourceQuestions.get(sourceKey);
        assert.ok(sourceQuestion, `${item.sector}/${item.format}: source questionnaire covers ${input.id} -> ${sourceKey}`);
        const expectedRequired = sourceQuestion.required !== false;
        assert.equal(input.required, expectedRequired, `${item.sector}/${item.format}/${input.id}: UI required flag follows package contract`);
        if (input.required) assert.ok(!/facultatif|optional/i.test(input.closest(".field").textContent), `${input.id}: required field must not be labelled optional`);
      });

      const requiredVisible = visible.filter(input => input.required);
      requiredVisible[0].value = "   ";
      document.querySelector("#questions-next").click();
      assert.equal(document.querySelector(".screen.is-active")?.id, "s-questions", "spaces-only answers must not advance");
      assert.equal(document.activeElement, requiredVisible[0], "the first missing field is focused");
      assert.equal(document.querySelector("#questions-required-note").hidden, false, "a simple missing-fields message is visible");

      const entered = item.sector === "commerce" && item.format === "t3" ? requiredVisible : visible;
      entered.forEach(input => {
        input.value = `Réponse ${input.id}`;
        input.dispatchEvent(new testDom.window.Event("input", { bubbles: true }));
      });
      document.querySelector("#questions-next").click();
      assert.equal(document.querySelector(".screen.is-active")?.id, "s-guide-intro", `${item.sector}/${item.format}: package-required answers allow continuation`);
      assert.deepEqual(Object.keys(testDom.window.__vitrineOfficial.state.answers).sort(), visible.map(input => input.id).sort(), "only currently displayed fields are included in the answer payload");
      assert.ok(Object.values(testDom.window.__vitrineOfficial.state.answers).every(value => !String(value).startsWith("IGNORED ")), "hidden field values are not included in saved answers");
      assert.deepEqual(selected, [item.expectedPackage], "the selected model/package contract is preserved");
      assert.ok(savedResponses.length > 0, "answers are sent to the native response mapper while typing");
      const last = savedResponses.at(-1);
      assert.ok(Object.values(last).some(value => String(value).startsWith("Réponse ")), "entered values reach the response payload");
      if (item.sector === "commerce" && item.format === "t3") {
        assert.equal(last.prix, "", "commerce/t3 optional price remains blank and no value is invented");
        assert.equal(testDom.window.__vitrineOfficial.state.answers["q-prix"], "", "commerce/t3 optional price is visible but non-blocking");
      }
      assert.deepEqual(errors, []);
    } finally {
      testDom.window.close();
    }
  }
}

async function verifyVoicePlaybackUiLifecycle() {
  const errors = [];
  const vc = new VirtualConsole();
  vc.on("jsdomError", error => errors.push(error));
  const testDom = new JSDOM(html, {
    url: "https://appassets.vitrinevideo.local/mockup/v10/index.html#s-intro",
    runScripts: "dangerously",
    pretendToBeVisual: true,
    virtualConsole: vc,
    beforeParse(window) {
      window.VitrineAndroid = { onWebReady() { window.VitrineNativeCallback.markNativeRestoreComplete(); } };
      window.matchMedia = () => ({ matches: true, addEventListener() {}, removeEventListener() {} });
      window.scrollTo = () => {};
      window.HTMLElement.prototype.scrollIntoView = function () {};
      window.HTMLMediaElement.prototype.load = function () {};
      window.HTMLMediaElement.prototype.play = function () { return Promise.resolve(); };
      window.HTMLMediaElement.prototype.pause = function () {};
      window.__createdAudios = [];
      class FakeAudio extends window.EventTarget {
        constructor() { super(); this.dataset = {}; this.paused = true; this.ended = false; this.currentTime = 0; this.duration = 12; this.error = null; this._src = ""; this.preload = "none"; }
        set src(value) { this._src = String(value); this.currentTime = 0; this.ended = false; }
        get src() { return this._src; }
        getAttribute(name) { return name === "src" ? this._src : null; }
        play() { this.paused = false; this.ended = false; this.dispatchEvent(new window.Event("play")); this.dispatchEvent(new window.Event("playing")); return Promise.resolve(); }
        pause() { if (!this.paused) { this.paused = true; this.dispatchEvent(new window.Event("pause")); } }
        finish() { this.currentTime = this.duration; this.ended = true; this.paused = true; this.dispatchEvent(new window.Event("ended")); }
        dispatchEvent(event) { const result = super.dispatchEvent(event); const handler = this[`on${event.type}`]; if (typeof handler === "function") handler.call(this, event); return result; }
      }
      window.Audio = function () { const audio = new FakeAudio(); window.__createdAudios.push(audio); return audio; };
    },
  });
  try {
    await new Promise(resolve => setTimeout(resolve, 0));
    const { document } = testDom.window;
    testDom.window.__vitrineOfficial.goTo("s-intro", false);
    const audio = testDom.window.__createdAudios.find(player => player.src.includes("vo-accueil-presentation.mp3"));
    assert.ok(audio, "home voice source is constructed");
    const playButton = document.querySelector("#pres-hot-audio");
    const toggle = document.querySelector("#pres-toggle");
    playButton.click();
    await Promise.resolve();
    assert.equal(audio.paused, false, "explicit Play starts the media");
    assert.equal(toggle.dataset.audioState, "playing", "button state follows the actual play event");
    audio.currentTime = 4;
    audio.dispatchEvent(new testDom.window.Event("timeupdate"));
    document.querySelector("#s-intro").classList.add("test-layout-class");
    await new Promise(resolve => setTimeout(resolve, 0));
    assert.equal(audio.paused, false, "unrelated class changes while staying on the screen must not interrupt the voice");
    toggle.click();
    assert.equal(audio.paused, true, "Pause stops playback");
    assert.equal(toggle.dataset.audioState, "paused", "button reflects pause event");
    toggle.click();
    await Promise.resolve();
    assert.equal(audio.paused, false, "Play resumes after pause");
    assert.equal(audio.currentTime, 4, "pause/resume preserves the position");
    audio.finish();
    assert.equal(toggle.dataset.audioState, "ended", "ended state is visible after the media finishes");
    assert.equal(toggle.innerHTML, "▶", "finished media returns to the Play control");
    playButton.click();
    await Promise.resolve();
    assert.equal(audio.currentTime, 0, "replay from end starts at zero");
    testDom.window.__vitrineOfficial.goTo("s-sector", false);
    await new Promise(resolve => setTimeout(resolve, 0));
    assert.equal(audio.paused, true, "leaving the screen stops the old voice");
    assert.equal(audio.currentTime, 0, "leaving resets the old screen voice rather than overlapping the next screen");
    assert.deepEqual(errors, []);
  } finally {
    testDom.window.close();
  }
}

async function verifyCaptureFailSafe(nativeBridge) {
  const errors = [];
  const consoleForCase = new VirtualConsole();
  consoleForCase.on("jsdomError", (error) => errors.push(error));
  const testDom = new JSDOM(html, {
    url: "https://appassets.vitrinevideo.local/mockup/v10/index.html#s-capture",
    runScripts: "dangerously",
    pretendToBeVisual: true,
    virtualConsole: consoleForCase,
    beforeParse(window) {
      if (nativeBridge) window.VitrineAndroid = nativeBridge;
      window.matchMedia = () => ({ matches: true, addEventListener() {}, removeEventListener() {} });
      window.scrollTo = () => {};
      window.HTMLMediaElement.prototype.load = function () {};
      window.HTMLMediaElement.prototype.play = function () { return Promise.resolve(); };
      window.HTMLMediaElement.prototype.pause = function () {};
    },
  });
  try {
    await new Promise((resolve) => setTimeout(resolve, 0));
    testDom.window.document.querySelector("#flow-start").click();
    assertNoMockRecording(testDom);
    assert.ok(testDom.window.document.querySelector("#native-capture-unavailable"), "camera failure must be visible without discarding the guide state");
    assert.deepEqual(errors, [], "missing/failed native bridge must not raise a page exception");
  } finally {
    testDom.window.close();
  }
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
    assert.match(nativeMainSource, /sessionManager\.onRenderSucceededAndVerified\(mp4File, privateLocation\)[\s\S]{0,700}showFinalResult\(result, mp4File/, "a verified Android render must hand the private MP4 to the official WebView result page");
    assert.doesNotMatch(nativeMainSource, /OverlayState\.FINAL_PLAYER|finalOverlay|finTextureView/, "the final result must not create a second native video surface");
    assert.match(nativeMainSource, /privateContentUri\(mp4File\)[\s\S]{0,1200}VitrineNativeCallback\.showFinalResult/, "the WebView must receive the FileProvider URI after native verification");
    assert.match(nativeMainSource, /notifyWebOutputResult\(\"no_credit\"\)[\s\S]{0,300}notifyWebOutputResult\(\"offline\"\)/, "no-credit/offline results must remain WebView-owned");
    assert.doesNotMatch(nativeMainSource, /finOutputStatusText[\s\S]{0,600}val playerFrame/, "native save/share feedback must not be positioned on a removed final player");
    for (const method of ["requestVideoSave", "requestVideoShare"]) {
      const body = nativeMainSource.slice(nativeMainSource.indexOf(`private fun ${method}()`));
      assert.ok(body.indexOf('reservation.status == "no_credit"') < body.indexOf("hasValidatedNetwork()"), `${method} must prioritize no-credit/paywall feedback before the network check`);
    }
    assert.match(bridgeSource, /function showNetworkScreen\(returnTo\)[\s\S]{0,500}return true;/, "WebView must defer output-network handling to native so paywall screens remain reachable");
    assert.match(fs.readFileSync(htmlPath,"utf8"), /html\.is-native-app input, html\.is-native-app textarea[\s\S]*?user-select:text/, "native text selection remains enabled in editable fields");
    assert.equal(document.querySelector(".screen.is-active")?.id, "s-sector", "the requested sector deep link should remain active after responsive hydration");
    const adaptiveScreens = ["s-intro", "s-sector", "s-specialty", "s-presentation-commerce", "s-formats-commerce", "s-presentation-resto", "s-formats-resto", "s-presentation-beaute", "s-formats-beaute", "s-montre", "s-abonnement", "s-pays", "s-abo-choix", "s-payer", "s-result", "s-no-network", "s-film-intro"];
    adaptiveScreens.forEach((id) => {
      const screen = document.getElementById(id);
      assert.ok(screen?.querySelector(".adaptive-page"), `${id} must render real responsive content`);
      assert.ok(screen.querySelectorAll("button,input,textarea,select").length > 0, `${id} must expose original real controls`);
      assert.equal(screen.querySelector(".adaptive-page > img.presentation-img, .adaptive-page > img.load-img, .adaptive-page > img.result-img"), null, `${id} must not expose a source image as the page surface`);
      assert.equal(screen.querySelectorAll(".presentation-hot,.res-hot").length, 0, `${id} must not leave transparent poster hotspots in the visible UI`);
    });
    Object.entries(window.__v10SourceInventory).forEach(([id, inventory]) => {
      const screen = document.getElementById(id);
      const finalControlIds = new Set(Array.from(screen.querySelectorAll("button,input,textarea,select"), (element) => element.id));
      inventory.controls.forEach((controlId) => assert.ok(finalControlIds.has(controlId), `${id} must retain original control #${controlId}`));
      const finalImagePaths = Array.from(screen.querySelectorAll("img")).flatMap((image) => [image.getAttribute("src"), image.getAttribute("data-src-armed"), image.getAttribute("data-img-fr"), image.getAttribute("data-img-en")]).filter(Boolean);
      inventory.images.forEach((source) => {
        const sourceName = path.basename(source.split("?")[0]);
        assert.ok(finalImagePaths.some((value) => value.split("?")[0].endsWith(sourceName)), `${id} must retain original visual ${sourceName}`);
      });
    });
    const intro = document.querySelector("#s-intro .adaptive-page");
    const introPoster = document.querySelector("#s-intro .adaptive-intro-poster-image");
    assert.ok(introPoster?.dataset.imgFr?.includes("presentation-accueil.webp") && introPoster?.dataset.imgEn?.includes("presentation-accueil-en.webp"), "the welcome screen must retain both localized approved posters");
    assert.equal(introPoster?.hidden, false, "the Accueil poster owns the responsive poster frame");
    assert.equal(document.querySelector("#s-intro .adaptive-page > img.presentation-img"), null, "the Accueil poster must not be a direct page child outside its frame");
    assert.ok(intro.querySelector("#pres-hot-audio") && intro.querySelector("#intro-next"), "welcome audio and next controls must remain real visible HTML controls");
    assert.ok(intro.querySelector("#pres-track"), "the original audio transport must remain available");
    const commercePresentation = document.querySelector("#s-presentation-commerce .adaptive-page");
    assert.equal(commercePresentation.querySelectorAll(".adaptive-showcase-card").length,0,"Commerce presentation keeps the approved poster without duplicate cards");
    assert.ok(commercePresentation.querySelector(".adaptive-commerce-poster-image") && commercePresentation.querySelector("#com-pres-hot") && commercePresentation.querySelector("#com-next"), "Commerce poster and real controls must remain");
    const restoPresentation = document.querySelector("#s-presentation-resto .adaptive-page");
    assert.equal(restoPresentation.querySelectorAll(".adaptive-showcase-card").length,0,"Restauration presentation keeps the approved poster without duplicate cards");
    assert.ok(restoPresentation.querySelector(".adaptive-resto-poster-image"),"Restauration presentation poster must remain visible");
    const restoFormats = document.querySelector("#s-formats-resto .adaptive-page");
    const restoFormatButtons = restoFormats.querySelectorAll(".adaptive-resto-format-hit[data-format]");
    assert.equal(restoFormatButtons.length,4,"Restauration must expose four real format controls");
    assert.ok(Array.from(restoFormatButtons).every((button) => button.querySelector(".adaptive-resto-format-label") && button.querySelector("svg")),"Restauration controls must carry visible label and arrow content");
    assert.equal(restoFormats.querySelectorAll(".adaptive-resto-format-pointer-mask").length,0,"Restauration must not use pointer cleanup masks");
    assert.ok(restoFormats.querySelector(".adaptive-resto-formats-image"),"Restauration format picker must retain the approved flattened reference");
    const commerceFormats = document.querySelector("#s-formats-commerce .adaptive-page");
    assert.equal(commerceFormats.querySelector(".adaptive-title").textContent, "Crée des vidéos pour vendre plus !", "commerce template title must match the official French reference exactly");
    assert.deepEqual(Array.from(commerceFormats.querySelectorAll(".adaptive-option-title"), (node) => node.textContent), ["Présente tes produits", "Montre tes nouveaux articles", "Montre comment utiliser ton produit", "Mets en avant tes promotions"], "commerce cards must follow the official French text and order");
    assert.equal(commerceFormats.querySelectorAll(".adaptive-option").length, 4, "commerce cards must remain individually interactive");
    assert.ok(document.querySelector("#s-guide-intro .guide-intro-speaker"), "guide intro must preserve the official orange speaker symbol");
    assert.equal(document.querySelector("#s-guide-intro .adaptive-guide-presenter"), null, "guide intro must not replace its official audio symbol with a presenter photo");
    const montrePoster = document.querySelector("#s-montre .adaptive-template-poster-image");
    assert.ok(montrePoster && !montrePoster.hidden && montrePoster.closest(".adaptive-template-poster-frame"), "template preparation must keep the exact official poster in its proportional frame");
    assert.ok(document.querySelector("#s-montre #montre-hot") && document.querySelector("#s-montre #montre-track") && document.querySelector("#s-montre #montre-next"), "template preparation must retain real listen, player and next actions");
    assert.equal(montrePoster.closest(".adaptive-media-stash"), null, "the official poster must be the visible visual layer, not a hidden-only provenance asset");
    assert.ok(document.querySelector("#s-film-intro .adaptive-film-poster-image"), "filming setup must use the approved localized poster visual");
    assert.ok(document.querySelector("#s-film-intro #film-intro-back") && document.querySelector("#s-film-intro #film-intro-start"), "filming setup must retain its real back and start controls");
    assert.ok(document.querySelector("#s-abo-choix .adaptive-pass-option") && !document.querySelector("#s-abo-choix .adaptive-hero img"), "Pass options must remain live controls and must not display a flattened mockup");
    assert.ok(document.querySelector("#s-result .adaptive-result-poster-image"), "result page must retain its approved poster");
    assert.equal(document.querySelectorAll("#s-result .adaptive-result-video").length, 0, "native output owns the final result video");
    assert.ok(document.querySelector("#s-result #result-play"), "result page must retain its real preview action");
    const resultCredit = document.querySelector("#s-result .adaptive-result-credit");
    assert.ok(resultCredit && resultCredit.querySelector("#credit-digit-t"), "result credit state must remain dynamic in the poster DOM");
    assert.equal(document.querySelector("#s-result-express .adaptive-title").textContent, "Ta publicité est prête !", "French Express result title must match the live result design");
    assert.equal(document.querySelector("#s-result-pro .adaptive-title").textContent, "Ta publicité est prête !", "French PRO result title must match the live result design");
    assert.match(document.querySelector("#s-result-express .adaptive-result-entitlement").textContent, /24 heures simulées/, "Express result must disclose the actual simulated duration");
    assert.match(document.querySelector("#s-result-pro .adaptive-result-entitlement").textContent, /30 jours simulés/, "PRO result must disclose the actual simulated duration");
    assert.equal(document.querySelectorAll("#s-pays .adaptive-country-region").length, 5, "country picker must rebuild its five regions as responsive groups");
    assert.equal(document.querySelectorAll("#s-pays .pays-hot").length, 15, "country picker must preserve all 15 existing selectable countries");
    assert.match(fs.readFileSync(htmlPath, "utf8"), /bindAudio\(new Audio\(\), "assets\/audio\/vo-accueil-presentation\.mp3\?v=1797500000"\)/, "the official French presentation voice binding must remain intact");
    assert.match(fs.readFileSync(htmlPath, "utf8"), /"vo-accueil-presentation\.mp3": "assets\/audio\/en\/vo-accueil-presentation\.mp3/, "the official English presentation voice mapping must remain intact");
    const aboAudioButton = document.querySelector("#s-abonnement .adaptive-page #abo-audio");
    const aboAudioTrack = document.querySelector("#s-abonnement .adaptive-page #abo-track");
    assert.ok(aboAudioButton, "the rebuilt subscription screen must retain its real audio voice button");
    assert.equal(aboAudioButton.closest(".adaptive-footer") != null, true, "the subscription audio control must remain in the visible page footer");
    assert.equal(aboAudioTrack.hidden, true, "subscription transport must start hidden before playback");
    assert.match(adaptiveCssSource, /\.adaptive-audio\[hidden\]\s*\{\s*display\s*:\s*none\s*!important\s*;/, "hidden audio transports must override the adaptive display:flex rule");
    const result = document.querySelector("#s-result");
    const creditText = () => result.querySelector("#credit-digit-t")?.textContent;
    assert.equal(creditText(), "3", "result begins with three visible gift credits");
    window.__vitrineCredits.set(2); assert.equal(creditText(), "2", "two-credit state is rendered");
    window.__vitrineCredits.set(1); assert.equal(creditText(), "1", "one-credit state is rendered");
    window.__vitrineCredits.set(0); assert.equal(creditText(), "0", "zero-credit state is rendered");
    window.__vitrineCredits.set(3);
    assert.equal(document.querySelectorAll("#s-result .adaptive-result-video").length, 0, "the browser result does not claim a native video preview");
    document.querySelector('.lang-card[data-lang="en"]').click();
    await new Promise((resolve) => setTimeout(resolve, 0));
    assert.match(document.querySelector('#s-sector [data-sec="commerce"]').textContent, /General\s*retail/i, "sector cards must update to English");
    assert.equal(document.querySelector("#s-result-express .adaptive-title").textContent, "Your ad is ready!", "English Express result title must match the live result design");
    assert.equal(document.querySelector("#s-result-pro .adaptive-title").textContent, "Your ad is ready!", "English PRO result title must match the live result design");
    assert.match(document.querySelector("#s-result-pro .adaptive-result-entitlement").textContent, /30 simulated days/, "English PRO duration must be localized");
    assert.match(document.querySelector("#abo-audio-el").getAttribute("src"), /assets\/audio\/en\/vo-abonnement\.mp3/, "the subscription narration source must switch to English");
    aboAudioButton.click();
    await new Promise((resolve) => setTimeout(resolve, 0));
    assert.equal(aboAudioTrack.hidden, false, "the subscription transport must appear after the voice begins");
    document.querySelector("#abo-audio-el").dispatchEvent(new window.Event("ended"));
    assert.equal(aboAudioTrack.hidden, true, "the subscription transport must hide again at end of playback");
    document.querySelector('.lang-card[data-lang="fr"]').click();
    await new Promise((resolve) => setTimeout(resolve, 0));
    assert.match(document.querySelector('#s-sector [data-sec="commerce"]').textContent, /Commerce/i, "sector cards must update back to French");
    assert.match(document.querySelector("#abo-audio-el").getAttribute("src"), /assets\/audio\/vo-abonnement\.mp3/, "the subscription narration source must switch back to French");
    window.VitrineNativeCallback.showCaptureUnavailable();
    assert.ok(document.querySelector("#native-capture-unavailable"), "native camera errors must be surfaced in the UI");

    // Select an actual format through the visible v10 UI and verify both its
    // native package identity and merchant responses cross the JavaScript bridge.
    document.querySelector('#s-sector [data-sec="commerce"]').click();
    document.querySelector("#com-next").click();
    document.querySelector('#s-formats-commerce [data-format="t2"]').click();
    await new Promise((resolve) => setTimeout(resolve, 0));
    assert.ok(selectedPackages.includes("COMMERCE-T2"), `the selected T2 UI must request the matching native package (seen ${selectedPackages.join(",")}; state ${window.__vitrineOfficial.state.sector}/${window.__vitrineOfficial.state.format})`);
    document.querySelector("#montre-next").click();
    document.querySelectorAll("#s-questions .field:not([hidden]) input").forEach((input, index) => {
      input.value = `Valeur ${index + 1}`;
      input.dispatchEvent(new window.Event("input", { bubbles: true }));
    });
    document.querySelector("#questions-next").click();
    await new Promise((resolve) => setTimeout(resolve, 0));
    assert.equal(document.querySelector(".screen.is-active")?.id, "s-guide-intro", "completed form should reach the guide intro");
    assert.ok(savedResponses.length > 0, "merchant answers must be saved before capture starts");
    assert.equal(savedResponses.at(-1).nom, "Valeur 1");
    assert.equal(savedResponses.at(-1).produit, "Valeur 2");

    // Start through the visible capture screen, not a helper function or a
    // source-text assertion.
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

    verifyBeautyVoiceInventory();
    await verifyResultCreditsAndActions();
    await verifyBeautyFormatSelection();
    await verifyBeautyVoiceFollowsSpecialty();
    await verifyAllDisplayedQuestionFieldsRequired();
    await verifyVoicePlaybackUiLifecycle();
    await verifyRestoredTemplateAnswers();
    await verifyCaptureFailSafe(null);
    await verifyCaptureFailSafe({ openSceneCamera() { throw new Error("bridge unavailable"); } });

    console.log("PASS: visible UI selects matching Commerce/Beauty packages, saves/restores answers and scene; scenes 1/2 call native capture across native guide return; absent/throwing camera bridges show an error and never start mock recording.");
  } finally {
    dom.window.close();
  }
})().catch((error) => {
  console.error(error);
  process.exitCode = 1;
});
