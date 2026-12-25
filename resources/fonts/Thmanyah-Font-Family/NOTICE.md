# Thmanyah Font License Reference

- Official online license: <https://font.thmanyah.com/licenses>
- Page reviewed: 2026-12-25.
- The official page is the license reference; this record does not require a separate license attachment.
- The page displays copyright © 2016 without an explicit version number; the repository's English and Arabic license PDFs display copyright © 2026. The applicable version has not been established, and the Arabic version prevails if translations conflict.
- The published terms permit embedding only as part of a compiled, packaged, or obfuscated product, while also prohibiting redistribution and any access that allows independent font extraction, download, or reuse. Internal review does not waive these terms.
- Current source font copies (OTF and WOFF2), Compose OTF resources, and the historical resources from commit `4937ce9` were inspected locally; these font paths have no changes relative to that commit. Review with repository administrators has not occurred and remains outstanding.
- `shared/build.gradle.kts` sets `publicResClass = true`, and `AppTheme.kt` loads the font resources through `Res.font`. The inspected 1.0.0 MSI and DEB each contain all 10 OTF files directly in the `shared-jvm` JAR under `composeResources/.../font/`; independent access and extraction are possible, so the package requirement is not met.
- Both packages include the application `LICENSE` in the app JAR; the DEB also includes the MIT copyright notice. The MSI launcher contains a 32×32 icon, and the DEB contains the generated 256×256 PNG.
- Email ticket `539417` permits app use subject to the published terms. **Internal compliance status: NOT SIGNED OFF; do not distribute until the applicable version and administrator review are resolved and the packages no longer expose the font files.**