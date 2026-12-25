# Thmanyah Font License Reference

- Official online license: <https://font.thmanyah.com/licenses>
- Page reviewed: 2026-12-25.
- The official page is the license reference; this record does not require a separate license attachment.
- The page displays copyright © 2016 without an explicit version number; the repository's English and Arabic license PDFs display copyright © 2026. The applicable version has not been established, and the Arabic version prevails if translations conflict.
- The published terms permit embedding only as part of a compiled, packaged, or obfuscated product, while also prohibiting redistribution and any access that allows independent font extraction, download, or reuse. Internal review does not waive these terms.
- Current source font copies (OTF and WOFF2), Compose OTF resources, and the historical resources from commit `4937ce9` were inspected locally; these font paths have no changes relative to that commit. Review with repository administrators has not occurred and remains outstanding.
- The UI no longer loads Thmanyah resources; it uses platform sans-serif and serif families. Font source files remain in the repository. `shared/build.gradle.kts` excludes font paths and common font-file extensions from JARs, and `verifyNoBundledFontFiles` fails if font resources are found.
- The fresh Linux x64 validation DEB (`appVersion=1.0.5`, not the release artifact) passed the JAR font check and its package listing showed no font payload. The Windows 1.0.0 MSI was rebuilt and package inspection found no OTF, TTF, TTC, OTC, WOFF, WOFF2, or EOT payload. The 1.0.0 DEB remains unbuilt. The applicable license version and administrator review remain outstanding.
- The application `LICENSE` and generated DEB copyright notice were observed in the validation package. The MSI launcher icon and DEB icon were inspected in the earlier package review.
- Email ticket `539417` permits app use subject to the published terms. **Internal compliance status: NOT SIGNED OFF; do not distribute until the applicable version and administrator review are resolved and the packages no longer expose the font files.**