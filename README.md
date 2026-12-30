![LivingRoom Patch Lab — independent Plex reliability patches](assets/repository-preview.png)

# Plex Reliability - Community

Independent, version-gated Plex reliability patches compatible with Morphe.
Not affiliated with Plex or the Morphe project. No Plex APK or decompiled Plex code is distributed.

## Status

**0.2.0-alpha.1 is experimental: ten unique patch definitions, all off by default.**
Four retained legacy TV reliability fixes are joined by six separately gated modern options.
See the [modern implementation, exact compatibility and open gates](docs/MODERN_IMPLEMENTATION.md).

## Exact original inputs

- Legacy TV **10.30.8.4222 /971048929 ARM64**: four legacy reliability fixes only.
- Modern **2026.23.1 /971050610 ARM64**, minimum API24: six modern options, mobile and TV metadata.
- Modern **2026.24.1 /971050679 ARM64**, minimum API32: six modern options, mobile metadata only; not an API30 Shield input.

Use complete legitimate original bundles for actual exports. Package/build, certificate metadata,
original code and reviewed intervention contracts are gated. Do not override failed checks.
OS eligibility is not device/playback acceptance. The legacy fixes are not advertised as modern ports.

## Included scope

Legacy TV: single-snapshot remote dispatch; animation-target correctness; recycled-card fallback cleanup;
and optional reviewed tracker startup reduction. Their exact target and logic remain unchanged.

Modern, separately selectable:
- Client ad-request/pause-ad function suppression, not server-inserted live-ad removal or entitlement changes.
- Two promoted availability-card components, not general network-response rewriting.
- Narrow React Native/Nitro privacy routes; preserves feature configuration, push, authentication and playback endpoints.
- New-player Automatic fallback preference; prior explicit Off/kill decisions remain.
- Startup/rebuffer time controls only; no RAM, cache, JNI or native-library expansion. Lower times can increase stalls.
- Decoder operating-rate hint, default60fps, bounded0–120; zero retains original. Affects whole playback and can increase heat/power. No frame skipping.

Seek-confirm and optional rating suppression are **not shipped**: safe input/prompt contracts remain open.
No measured performance gain, complete tracking removal or physical playback acceptance is claimed.
The source bundle uses the established publisher signature; private keys remain off GitHub.

## Add this source to Morphe Manager

Source: https://github.com/LivingRoomPatchLab/plex-reliability-patches

[Add this source to Morphe](https://morphe.software/add-source?github=LivingRoomPatchLab/plex-reliability-patches&app=com.plexapp.android)

To add this experimental release:

1. Copy **this repository's GitHub URL** into Morphe Manager's add-source flow.
2. Check the ten named definitions and their individual version targets. Shared modern definitions appear in both compatibility groups; they are not sixteen unique patches.
3. For a dev release, enable the source's pre-release channel. A Git repository with no released bundle is not an importable patch source.
4. Obtain your own legitimate, original matching Plex input. No APK downloads are supplied here.
5. Select only wanted patches. Do not uninstall production Plex, clear app data or weaken platform/source trust to force an install.

The public repository, generated metadata, downloadable bundle and SDK signature/loading are verified separately.
Source visibility in Morphe is owner-confirmed. Patch application and playback/performance acceptance remain owner tests.

## One-stop source review

The [December 29 ecosystem/integration review](docs/INTEGRATION_REVIEW_2026-12-29.md) accounts for the
other Plex-specific sources, duplicate features, shared/universal exclusions, licenses and import risks.
The review identified seven candidate families plus optional app-scoped rating control. This release implements the six modern options listed above; seek-confirm, rating and general response filtering remain open.
See the [machine-readable source inventory](docs/UPSTREAM_AUDIT_2026-12-29.json).
The earlier signed0.1.0-alpha.1 release is retained; its four legacy interventions and compatibility remain unchanged.

The original [LivingRoom Patch Lab artwork](ARTWORK.md) includes a custom Morphe source icon and editable vector master.

<!-- PATCHES_START -->
> **[v0.2.0-alpha.1](https://github.com/LivingRoomPatchLab/plex-reliability-patches/releases/tag/v0.2.0-alpha.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**10 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Plex**](PATCHES.md#plex-complexappandroid) | 6 | `experimental 2026.23.1`, `experimental 2026.24.1` | [`com.plexapp.android`](https://play.google.com/store/apps/details?id=com.plexapp.android) |
| 2 | [**Plex (Android TV)**](PATCHES.md#plex-android-tv-complexappandroid) | 10 | `experimental 10.30.8.4222`, `experimental 2026.23.1` | [`com.plexapp.android`](https://play.google.com/store/apps/details?id=com.plexapp.android) |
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
- No promise of faster Plex, elimination of all trackers, premium entitlement, universal ad skipping or compatibility beyond the exact listed modern inputs.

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
