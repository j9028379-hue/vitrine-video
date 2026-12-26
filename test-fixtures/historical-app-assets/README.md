# Historical host-test fixtures — never packaged

These files are inputs for the historical Kotlin unit tests only. They are not
Android assets and are never copied into `vitrine-video-app/src/main/assets` or
the generated Lot 17 asset tree.

- `mockup/`: the archived pre-V17 HTML/CSS/bridge and media used by the old
  contract tests, extracted byte-for-byte from Git commit `781b3b2667ae18704f0f1ceaa3ceb06646556b37`.
- `packages/BEAUTE-T1-1.0.1.zip`: the historical Beauty contract with its sealed music library,
  assembled only for the host tests. It is not an operational APK package.
- The other package/music/V17 entries are relative symlinks to the current
  operational inputs, so the old host tests can use one asset root.

The production baseline remains exactly eight ZIPs and the frozen V17 tree.
Do not use this directory as a source set for an APK, emulator, or physical
device test.
