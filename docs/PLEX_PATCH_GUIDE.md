> **Scope:** This guide describes the four legacy-TV interventions. For the separately gated modern0.2 options and exact inputs, see [Modern implementation](MODERN_IMPLEMENTATION.md).

# Plex patch guide and first-public-release change list

Release: **0.1.0-alpha.1**, an experimental legacy-TV source. Full GitHub Actions compilation, Android API checks and11 regressions passed. The released bundle is signed locally and SDK-loaded; modern phone support and physical device acceptance are not claimed.

## Supported input

- App: original Plex, package `com.plexapp.android`.
- Platform: **Android TV**, ARM64, exact version `10.30.8.4222`, version code `971048929`.
- Target status: experimental; patches are **off by default**.
- The original certificate and exact method contracts are pinned. Unknown/repacked/already-patched inputs
  are refused. Do not turn off compatibility checks, change a version string or supply an existing TEST APK.
- The modern phone build `2026.24.1` is unsupported. A phone running Morphe can be the tool used to patch
  a matching TV APK from storage; that does not make the output a phone-optimized Plex build.

## Individual patches

### Plex TV - single-snapshot remote listener

**Purpose:** Prevent a race during remote key dispatch when a weak listener is looked up twice and disappears
between those lookups. Keep one listener snapshot for the current event.

**Preserved:** Existing key handling and dispatch behavior. This is not a remote-button remapper.

### Plex TV - animation target correctness

**Purpose:** Avoid restarting an animation that is already moving toward the requested target. Correctly handle
a reversal on the first animation frame and cancel obsolete animation when animation is disabled.

**Preserved:** Normal animation duration/interpolation and the familiar interface. This does not globally
remove animations or promise higher FPS.

### Plex TV - recycled-card fallback cleanup

**Purpose:** Cancel the card's own delayed title fallback before early-return rebinding and when clearing its
item, so stale fallback work is not left attached to a recycled card.

**Preserved:** Unrelated callbacks and normal image loading. This is not an image-quality reduction.

### Plex TV - optional tracker startup reduction

**Purpose:** Skip two reviewed legacy Kochava initialization/lazy-ID entry paths while retaining Context
validation, initializer completion and the already-created metrics result.

**Limits:** Not complete tracker removal, general ad blocking, an entitlement unlock or a demonstrated CPU fix.
This is optional and specific to the reviewed legacy TV input. Promise/deep-link behavior in modern phone Plex
differs and has not been ported.

## First public release: change list

- Package the three independently selectable legacy TV navigation/reliability fixes above.
- Include the separate optional legacy TV tracker-startup change, also off by default.
- Group all four under **Plex (Android TV)**. Do not expose the optional patch as an untested mobile Plex card.
- Pin package, original signer, exact version/code/ABI and exact method contracts. Refuse unexpected methods
  before mutation; preserve the original input and reject repeated application.
- Generate the patch index, per-patch reference and Manager metadata from the compiled definitions.
- Publish a signed experimental release through the maintained template, with honest generated release notes,
  a real downloadable `.mpp`, public publisher key and verified feed/asset URLs.
- Gate publication on tests and Android API/build validation. First pushes verify only; release is explicit opt-in.

## Verification ladder

The prior local candidate passed11 synthetic regressions and6 private transformed-method parity checks.
The grouping/description correction was rebuilt; the actual signed bundle exposes all four patches as TV-only. Seven source/publication checks also passed.
Neither result establishes real device navigation, playback, account behavior, CPU, memory or frame-time gains.
A real full Gradle/CI build passed. No modern phone patch or physical Manager-import/UI/playback acceptance is implied by this guide.

## Testing after a real source link is provided

1. In Morphe, use Sources → + → Remote and add the **actual released** repository URL supplied after verification.
2. Enable that source's pre-release patches and experimental app versions when required by its release channel.
3. Use Expert mode and a clean, legitimate exact matching original TV APK from storage.
4. Select patches deliberately. Read their descriptions; none is enabled by default.
5. Review/export the result before installing. Do not uninstall production Plex, clear data, bypass licensing or
   weaken signing/source trust. Preserve the existing private TEST package/signing rollout process on Shields.
6. Report the selected patches, original version and exact failing step if patching fails. Do not force a mismatch.

The actual release-generated PATCHES.md and bundle metadata take precedence over this unreleased guide.
