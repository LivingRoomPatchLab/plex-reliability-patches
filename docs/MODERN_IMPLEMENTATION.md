# Modern implementation — unreleased candidate

The published source feed and signed `0.1.0-alpha.1` remain the legacy four-patch release. The feature branch is not a new signed release.

## Implemented and exercised

The unsigned `0.2.0-alpha.1` development candidate contains four retained legacy TV definitions and four separately selectable, default-off modern definitions:

- Client ad-request/pause-ad function suppression. Does not remove server-inserted live ads or change subscription checks.
- Promoted availability-card component cleanup. Component-only; not a general response-body filter.
- Narrow network privacy on three reviewed React Native/Nitro request routes. Preserves feature configuration, push registration, authentication and playback endpoints. Does not disable Kochava initialization or cover every native SDK. Request retries remain a runtime risk; this is not a proven CPU fix.
- Prefer the new player for the reviewed Automatic fallback. Prior explicit Off/kill decisions remain intact.

Exact modern originals:
- `2026.23.1`, code `971050610`, ARM64, minimum API 24: mobile and TV metadata. Android-version eligibility includes API-30 devices; not a claim of physical Shield acceptance.
- `2026.24.1`, code `971050679`, ARM64, minimum API 32: mobile metadata only. Not an API-30 Shield input.

Original package/build, signing metadata, original DEX/assets and relevant native-method contracts are pinned. Supply complete original bundles for real exports. No proprietary APKs, private app data or signing keys are distributed.

## Verification reached

- Complete Gradle suite: 25 tests discovered, 24 passed, one optional private-input test skipped in the ordinary environment.
- Android API validation and actual Android bundle packaging pass.
- Actual SDK application of all four modern features to each reviewed original passes.
- SDK assembly of private unsigned base-APK outputs passes; original APKs remain unchanged.
- Independent bytecode inspection finds exactly three privacy-helper calls in each assembled output.
- Actual SDK-loaded candidate metadata contains eight default-off named definitions.

These checks are not Android ART verification, signed complete-split export, installation, TV navigation, codec/HDR/audio/live playback, thermal or measured-performance acceptance. No devices were modified. Independent human/reviewer acceptance is not asserted.

## Still open

- Seek-confirm: four pure state-machine tests pass, but native/JS input-order integration is not ready. The original controller emits the key event before deciding consumption; blindly dropping a release can leave JS state inconsistent. No broad key-action rewrite is shipped.
- Exact-seek/decoder tuning and conservative buffering adaptation: original target methods identified; implementation and acceptance pending. No upstream aggressive decoder, frame-discard or RAM defaults imported.
- Optional rating control: generic native review API absent in both reviewed originals. JS prompt discovery does not yet establish a safe suppression contract.
- General bounded sponsored-response filtering: not included in the component-only cleanup.

Upstream lineage and unchanged license/NOTICE copies are retained under `licenses/`. These are modified independent implementations, not unmodified upstream releases.
