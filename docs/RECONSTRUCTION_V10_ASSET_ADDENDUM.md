# V10 reconstruction asset addendum

After the original 241-asset integration audit, six independent WebP images from the verified V10 Drive archive were restored for real sector and specialty cards. The UI uses these as cropped, responsive thumbnails; the image files themselves are byte-identical to the official archive source (not generated replacements):

- `assets/images/commerce.webp`
- `assets/images/coiffure.webp`
- `assets/images/resto.webp`
- `assets/images/specialty-coiffeur.webp`
- `assets/images/specialty-coiffeuse.webp`
- `assets/images/specialty-estheticienne.webp`

Their combined uncompressed size is 236,620 bytes. Other recovered standalone images were inspected but are not included because the rebuilt screens do not reference them. The pin manifest now has 259 entries (the previous 256, minus three retired specialty screenshot crops no longer used, plus these six); `tools/v10_apk_media_audit.py` verifies their source and APK hashes along with the exact inventory. Existing optimized MP3/MP4 counts and protected package hashes are unchanged.

This is an asset/UI addendum only. It does not certify an APK build, device rendering, perceptual equivalence, or physical-device behavior.
