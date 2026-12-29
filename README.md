![LivingRoom Patch Lab — independent Plex reliability patches](assets/repository-preview.png)

# Plex Reliability - Community

Independent, version-gated Plex reliability patches compatible with Morphe.
Not affiliated with Plex or the Morphe project. No Plex APK or decompiled Plex code is distributed.

## Status

**Experimental. All four patches are off by default.**
The published alpha targets only original legacy Plex **10.30.8.4222 /971048929 ARM64**.
A named patch checks the original app package/version/code, input certificate and exact method contracts;
unreviewed or already-modified methods fail closed. Do not override a failed compatibility check.

## Patch scope

- **Plex TV - single-snapshot remote listener:** retains one listener snapshot per input event, avoiding a disappearing weak-listener second lookup. Normal key dispatch is preserved.
- **Plex TV - animation target correctness:** coalesces a repeated in-flight target, handles first-frame reversal, and cancels obsolete animations when animation is disabled. Does not globally remove animation or change normal duration/interpolation.
- **Plex TV - recycled-card fallback cleanup:** cancels the card's own delayed title fallback before early-return rebinds and when clearing an item. Unrelated callbacks and normal image loading are preserved.
- **Plex TV - optional tracker startup reduction:** suppresses two reviewed Kochava initializer/lazy-ID paths while preserving Context validation, initializer completion and the existing metrics result. This is not complete tracking removal, ad blocking or a demonstrated CPU fix.

All four patches are TV-only. The optional tracker patch is no longer advertised as
an untested mobile Plex entry. **Modern Plex Android 2026.24.1 is NOT supported.** Its React Native tracker
bridge, Promise callbacks and deep-link contracts differ. Do not advertise a phone port by changing the
version string. See [compatibility and limits](docs/COMPATIBILITY.md) and the
[patch guide/change list](docs/PLEX_PATCH_GUIDE.md).

**First experimental release:** the corrected TV grouping and descriptions were compiled and tested in GitHub Actions.
The bundle is locally signed; private publisher keys remain off GitHub. Device UI/playback/performance acceptance is still pending.

## Add this source to Morphe Manager

Source: https://github.com/LivingRoomPatchLab/plex-reliability-patches

[Add this source to Morphe](https://morphe.software/add-source?github=LivingRoomPatchLab/plex-reliability-patches&app=com.plexapp.android)

To add this experimental release:

1. Copy **this repository's GitHub URL** into Morphe Manager's add-source flow.
2. Check that the source loads these four named patches and the supported version above.
3. For a dev release, enable the source's pre-release channel. A Git repository with no released bundle is not an importable patch source.
4. Obtain your own legitimate, original matching Plex input. No APK downloads are supplied here.
5. Select only wanted patches. Do not uninstall production Plex, clear app data or weaken platform/source trust to force an install.

The public repository, generated metadata, downloadable bundle and SDK signature/loading are verified separately.
Source visibility in Morphe is owner-confirmed. Patch application and playback/performance acceptance remain owner tests.

## One-stop source review

The [December 29 ecosystem/integration review](docs/INTEGRATION_REVIEW_2026-12-29.md) accounts for the
other Plex-specific sources, duplicate features, shared/universal exclusions, licenses and import risks.
It identifies seven Plex-focused candidate families plus optional app-scoped rating control—not newly shipped patches.
See the [machine-readable source inventory](docs/UPSTREAM_AUDIT_2026-12-29.json).
The signed alpha, its compatibility and its four default-off patches are unchanged.

The original [LivingRoom Patch Lab artwork](ARTWORK.md) includes a custom Morphe source icon and editable vector master.

<!-- PATCHES_START -->
> **[v0.1.0-alpha.1](https://github.com/LivingRoomPatchLab/plex-reliability-patches/releases/tag/v0.1.0-alpha.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Plex (Android TV)**](PATCHES.md#plex-android-tv-complexappandroid) | 4 | `experimental 10.30.8.4222` | [`com.plexapp.android`](https://play.google.com/store/apps/details?id=com.plexapp.android) |
<!-- PATCHES_END -->

## Build and test

Java21 and a normal Android SDK are supported. Dependencies use the Gradle Plugin Portal, Maven Central
and the pinned public smali artifact; personal GitHub package credentials are not required.

```sh
./gradlew :patches:test :patches:buildAndroid :patches:generatePatchesList --no-daemon --max-workers=1
```

Output: `patches/build/libs/patches-<version>.mpp`. The generated bundle includes JVM classes and Android DEX.
`patches-list.json` is generated from actual compiled patch objects, not handwritten compatibility claims.
The original input certificate is pinned for verification; no original-signature preservation/bypass API is used.

## What is verified / not verified

- Synthetic bytecode regressions exercise the published transformations and guard behavior.
- Private original-input comparisons check all six changed methods against the accepted earlier canary,
  normalizing NOP layout only; original methods remain unchanged and reapplication is refused.
- Private APKs, reference implementations, device identities and local evidence are deliberately excluded.
- These are transformation/fixture checks, **not Android UI, account, playback, frame-time, memory or CPU acceptance**.
- No promise of faster Plex, elimination of all trackers, premium entitlement, ad skipping or modern phone support.

## Release maintenance

The release workflow and semantic-release configuration derive from the official patches template.
Use `feat:`/`fix:` commits on `dev`; validate before merging to `main`. Generated release metadata and
patch indexes are maintained by that workflow. It needs the ordinary repository-scoped Actions token,
not a personal token committed to source. No AI issue triage or public-data upload service is activated.
A local release candidate is not a published GitHub release. See [maintainer guide](docs/MAINTAINING.md)
and [publication identity / first-push gates](docs/PUBLICATION_IDENTITY.md). First pushes run validation only;
publication requires explicit repository opt-in and configured publisher signing. An organization gives separate
public branding, not guaranteed anonymity for the personal account administering it.

## License and provenance

GPL-3.0, with the upstream NOTICE retained. The public patch code expresses our modifications and
compatibility facts, not proprietary Plex method bodies. See [provenance](docs/PROVENANCE.md).
