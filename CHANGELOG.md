# Plex Reliability 0.1.0-alpha.1 — first experimental TV release

Four independently selectable patches for **original Plex Android TV 10.30.8.4222**, ARM64, version code **971048929**. Every patch is **off by default**.

## Included changes

- **Plex TV - single-snapshot remote listener:** uses one weak-listener snapshot per input event to prevent a disappearing-listener race while preserving normal key dispatch.
- **Plex TV - animation target correctness:** avoids restarting an animation already moving to the same target; handles first-frame reversal and cancellation when animation is disabled. Normal animation timing/interpolation is preserved.
- **Plex TV - recycled-card fallback cleanup:** cancels the card's own delayed title fallback before rebinding/clearing a recycled card. Unrelated callbacks and image loading are preserved.
- **Plex TV - optional tracker startup reduction:** suppresses two reviewed legacy Kochava startup/lazy-ID paths while preserving validation, initializer completion and the existing metrics result. Not complete tracker removal, ad blocking, an entitlement unlock or a measured CPU fix.

## Compatibility and safety

- All four patches are grouped under **Plex (Android TV)**; no untested mobile entry is advertised.
- Original package, signer, exact version/code/ABI and method contracts are checked. Unknown or already-patched inputs fail closed; do not override the checks.
- **Modern phone Plex 2026.24.1 is NOT supported.** A Fold running Morphe can patch a matching TV APK from storage; that does not make the output a phone build.
- The source does not supply Plex APKs, preserve the original app signature, unlock paid features or replace production Plex automatically.
- Use the source's pre-release/experimental-target controls and Expert mode as needed. Preserve your original app/data and existing separate TEST rollout process.

## Verification

- GitHub Actions performed full compilation, Android bundle generation, Android API checking and generated the patch list.
- **11 compiled regression tests passed, zero failures/errors/skips.** The TV-form-factor metadata assertion is included.
- **7 source/publication-gate checks passed.**
- Release bundle was signed locally and verified with the released Morphe SDK. The private publisher key was not uploaded to GitHub.
- Prior private method-parity evidence covers the unchanged transformation logic. No physical navigation, account, playback, CPU/memory or frame-time improvement is claimed. Owner testing remains necessary.

## Release process

This initial experimental release uses the maintained Gradle validation/metadata generation and template documentation generator, with a controlled local-signing and draft-publication stage to keep the publisher private key on PERFORMANCE. Automated semantic-release publication remains disabled until a similarly protected signing process is selected. The signed public bundle and generated feed are verified after publication.

Independent community project; not affiliated with Plex or Morphe.
