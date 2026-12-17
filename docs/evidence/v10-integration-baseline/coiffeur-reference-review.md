# Hair and beauty presentation — browser review

## Coiffeur: six browser captures

| Viewport | Before | During | After |
|---|---|---|---|
| 430 × 932 | [PNG](430x932-coiffeur-reference-before.png) | [PNG](430x932-coiffeur-reference-during.png) | [PNG](430x932-coiffeur-reference-after.png) |
| 320 × 640 | [PNG](320x640-coiffeur-reference-before.png) | [PNG](320x640-coiffeur-reference-during.png) | [PNG](320x640-coiffeur-reference-after.png) |

## Shared-screen regression evidence

Browser captures at 320 × 640, plus machine-readable checks:

- [Coiffeuse presentation](320x640-coiffeuse-presentation.png)
- [Esthéticienne presentation](320x640-estheticienne-presentation.png)
- [Specialty browser-check results](beauty-specialty-browser-check.json)

Both specialties loaded their corresponding official image, displayed the correct category badge and real Listen/Next controls, and had no page errors. The baked listen/next artwork and promotional copy are covered by the live replacements. Their slightly lower artwork positions are handled with specialty-specific overlay offsets.

## Coiffeur layout and controls

- The official 831 × 1893 Coiffeur poster is shown with `object-fit: contain`, not stretched. The presenter, his gesture, and salon remain together. The aspect ratio leaves about 10 px on each side at 430 × 932 and 20 px at 320 × 640.
- The printed badge and promotional panel are covered by live replacements. The poster's orange listen graphic is covered by the real Listen button; while playing, that same slot is occupied by the real player. The printed Next artwork is covered by the live Next button, which remains at identical measured coordinates before, during, and after playback. A small white mask under the bottom controls hides the poster's printed pointing-hand decoration; it is not interactive.
- Browser playback selected `vo-presentation-coiffeur.mp3` and reached its `ended` state at 12.434 seconds at both viewport sizes. The Listen control returned afterward, and no page or failed-request errors were recorded.
- `node tools/test_v10_native_flow.js` passed.

## Voice-content limitation

This is a **technical playback check**, not a human listening or speech-transcription check. I did not independently hear or transcribe the words, so I cannot certify that the spoken content itself is the intended Coiffeur explanation. The player selected the Coiffeur-named audio asset and browser playback completed; those facts alone do not prove the recording's wording.

No final compilation was run.
