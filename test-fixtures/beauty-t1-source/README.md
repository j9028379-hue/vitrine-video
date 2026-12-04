# Beauté T1 source-reference snapshot

These files are byte-for-byte snapshots from the official upstream repository at commit
`3eeb52231c54426a0cc160766645668d0db83a99` (`main`):

`https://github.com/bigmisericorde-blip/vitrine-video-beaute-t1-t2-t4`

Newly imported T1 references (SHA-256):

- `T1/MATRICE-LIAISONS-MOTION.md` — `fbe8df627c7c1c8fb066cb3d60ef31fb7f14d99897f2a84d24e453fc34895746`
- `T1/LIAISONS-QUESTIONS-12-ECRANS-MONTAGE.md` — `184553446f1770ad9b7c4814f1c1bde223a05d778b8780ddca5e502908626ccb`
- `T1/ingenierie/recette-video.json` — `1ca65eca9ad9d2cfcc805bbfadda7572c4c080932b3156bdec195250f06206a1`
- `T1/ingenierie/manifest-rushs.json` — `2c026f43472354ab7b07fee73f4b86d77192c4ea36200fcdc0658efbc99e03a0`

The manifest identifies the four sample rushes S1–S4, their SHA-256 values, source clips and
Pexels credits/licence. Those four small source videos are retained under `T1/media/` as test-only
fixtures so the app/engine tests can prove source-to-scene mapping and hash fidelity. They are not
bundled into the APK or production package: production rendering must use the validated CameraX
captures held by the current creation session, never silently substitute sample footage.
