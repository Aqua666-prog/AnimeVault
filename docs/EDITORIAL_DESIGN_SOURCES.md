# Editorial design sources and compatibility

Only Editorial is now rendered. Historical enum keys remain as inert source/storage compatibility identifiers; reading or setting any legacy theme normalizes to VAULT. The theme selector is replaced by an informational design card. The Raiden-specific preview/utility code is not removed physically yet, but cannot select a production palette or startup animation. The active Material color scheme and shapes do not depend on old keys.

## Sources reviewed

- [Now in Android typography](https://github.com/android/nowinandroid/blob/main/core/designsystem/src/main/kotlin/com/google/samples/apps/nowinandroid/core/designsystem/theme/Type.kt), Apache-2.0: centralized semantic type roles.
- [Jetsnack typography](https://github.com/android/compose-samples/blob/main/Jetsnack/app/src/main/java/com/example/jetsnack/ui/theme/Type.kt), Apache-2.0: resource-backed font families with real font weights.
- [Findroid HomeScreen](https://github.com/jarnedemeulemeester/findroid/blob/main/app/phone/src/main/java/dev/jdtech/jellyfin/presentation/film/HomeScreen.kt), GPL-3.0: media shelves, header and state separation as design reference only; no source copied.
- [Manrope](https://github.com/googlefonts/manrope/tree/468c0dbe38efa331b80bfe9448256abe27be44c3), SIL OFL 1.1: original regular, semibold and bold TTFs, total 434,320 bytes, and original license. The temporary branch workflow imports these files from the pinned revision, verifies their Git blob hashes and commits only the font resources/license.
- [Lottie Android](https://github.com/airbnb/lottie-android) and [Haze](https://github.com/chrisbanes/haze), Apache-2.0: not adding new dependencies. Native Compose animations suffice for finite opacity, press feedback and selection transitions; existing Haze integration remains.

## Motion
A finite 360ms optional launch fade replaces the previous 2.1s multi-phase intro. It retains skip/back/lifecycle behavior and respects the existing launch gate. Primary press feedback uses 0.985 scale and existing reduced-motion policy. Navigation color transitions use the existing 150ms token and duration scale. No persistent animation engines or additional dependencies.

## Review
Before merge: inspect the preview workflow artifacts and approve the new references, verify Manrope resource availability and glyph coverage (including Cyrillic), test theme migration, motion OFF and low-power behavior, large fonts, catalog, downloads and player on a device. Remove the temporary font import/preview workflow before merge. Do not disable visual tests or automatically publish a release.

## Screenshot review (28 November 2026)
Revision 7434772 passed all seven Community PR jobs and 14 record/verify visual cases. Downloaded artifact 15271759367 and inspected before/after images. Screenshots use synthetic fixtures and image placeholders, so real poster contrast still needs a device check. Identified duplicate featured/resume content and an underused one-item continuation row. Follow-up: single episode now uses a compact full-width media row; repeated feature is reduced to info/favorite/next actions; online and local episode rows give more room to metadata, preserve existing callbacks and avoid an unmeasured download percentage. Added discovery, large-font resume and single-theme appearance visual fixtures and playback/next callback assertions. Font import is complete, so preview workflow is read-only again. New tests and snapshots must pass before baseline approval.
