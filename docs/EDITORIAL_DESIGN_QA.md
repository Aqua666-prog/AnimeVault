# AnimeVault Editorial — design candidate

Base: main 954eee266b9434d2d31b2bc0c4bd34f4d44c9c83. Branch design/vault-editorial-v2.
Do not merge until actual screenshots have been reviewed and new baselines are approved.

## Intent
- Default persisted VAULT theme uses a unified warm amber action and navigation accent, graphite surfaces and neutral text. No preference enum key migration.
- Separate type scale and compact 4/6/8/12/16dp Material shapes for Editorial; existing Raiden-specific typography and shapes remain available. Dynamic keeps Android surfaces on supported devices and uses amber actions.
- Flat 48dp toolbar targets, 32dp brand portrait, contextual settings header, compact theme previews, selected navigation icon on a tonal background.
- Compact feature card with artwork/title overlap at normal font size and stacked reading layout at large font scale; primary playback and three secondary actions share a row when space permits.
- Smaller resume cards and title artwork; poster corner shape follows active theme.

## Review gates
- Check the generated screenshot artifact before changing baselines. The branch-only preview workflow has read-only repository access, no production signing, no release and no automatic commits.
- Check 320/360/393/600/840dp, 1x/2x font scaling, long titles, missing artwork, bright images, all themes, keyboard, back navigation, offline, playback and downloads.
- Unit tests include Editorial contrast and default identity. Full Android build and real-device review are required.
- Once approved, record references from the exact candidate commit, preserve unrelated references and remove the temporary preview workflow before merge. Never disable visual regression checks.
