# Plex one-stop source: integration review

Review date: 2026-12-29. Status: **source audit / proposed integration, not newly shipped patches**.

The published alpha still contains only its four original, opt-in legacy TV reliability patches.
No upstream patch code, new supported version, APK, trust bypass or replacement release is added by this review.
Our aim is one trusted source with distinct, tested choices—not one giant patch with everything enabled.

## Coverage and accounting

The current community catalog contains **19 exact Plex-app rows across six external sources**. Universal
all-app entries were excluded before counting. Two rows advertise entitlement unlocking and are excluded.
The remaining **17 candidate rows across four sources** include **14 Plex-focused rows with eight literal
names and seven functional families**, plus **three app-scoped shared rating-control rows** forming an eighth,
optional UI family. Shared implementation does not make a Plex-scoped entry universal; rating control is
retained for a one-stop source, without calling it a distinct Plex performance optimization. Privacy variants
overlap and several providers carry the same underlying Plex changes. Counts are a dated catalog
snapshot, not a guarantee that no private, unlisted or future repository exists.[1]

The sources are:
- **Semicoloncolonel Mobile**, stable `v1.4.4`: three Plex feature families plus the shared rating wrapper.[2]
- **Semicoloncolonel TV**, stable `v1.3.2`: the corresponding modern-TV variants.[3]
- **Gittermaster / Hulu fork**, `v1.2.0-hulu-v6`: older, overlapping Plex work; it is not four additional features.[4]
- **Hartmanfrost / Plex Seek**, `v1.0.0`: five player/seek/privacy entries, with MOBILE compatibility metadata.[5]
- **FISHYau** and **UnkyBadTouch**: cataloged Plex entries advertise entitlement unlocking; recorded as excluded,
  without acquiring or reviewing those implementations.[1]

The upstream ajstrick81 TV project was also checked: its `v1.73.2` release index has no exact Plex-app entry.
Shared ancestry in helper code does not make it another independent Plex feature source.[6]

### Why source-card counts can look larger

The observed source picker shows Mobile Enhancement **8**, TV Stream **5**, and our source **4**.
The retrieved stable indexes reconcile those first two counts exactly as **4 Plex-app entries +4 universal**
and **4 Plex-app entries +1 universal**, respectively. A source can contribute both kinds; a card saying
“patches” is not evidence that every entry is exclusive to Plex. The installed source versions were not
visible, so this is a metadata reconciliation, not a readback of that phone's installed bundle.[2][3][13]

The shared rating wrapper is app-scoped in metadata but reuses generic Google Play review suppression across
many apps. It remains an optional UI candidate, separate from the seven Plex-focused families and from the
genuinely universal entries the owner excluded.[3]

## Integration decisions

All new candidates start **off**, with explicit version/form-factor gates. The following are proposed names
and priorities, not supported patches in the current release.

### 1. Keep playback state when confirming a seek — high-value candidate

Review/adapt Hartmanfrost's seek-confirm correction for a separately verified modern target. Preserve deliberate
pause, key-up/down semantics, long-press and repeated DPAD use; never turn every confirm into an unconditional
play command. Upstream rewrites select/play-pause emission beyond seek confirmation, including physical key-up timing; a narrow state-machine port needs long-press, accessibility and delayed-callback tests. Requires original-input patch checks and real remote acceptance before promotion.[5][17]

### 2. Exact-seek latency tuning — experimental candidate

Investigate the upstream exact-seek controls as independent options. Validate long-GOP content, keyframes,
subtitles, audio/video sync, repeated seeks and resume before claiming an improvement. Upstream raises decoder operating-rate targets outside the seek interval and classifies disposable frames without an explicit MIME argument in its helper; codec guards and heat/power tests are required.[19]

A shorter delay or
changed seek tolerance is a behavior trade-off, not proof of lower frame times on every device.[5]

### 3. Seek-buffering profiles — experimental, never a blanket speed default

Treat buffering thresholds and any native cache edits as separate, version/ABI-pinned choices. Compare wired
and Wi-Fi, local direct play, remote/transcoded media, high-bitrate/HDR content, stalls and peak memory.
Do not transplant phone memory/cache settings into TV clients or assume less buffering is always faster.[5]

Upstream memory budgeting is process-global and heuristic; larger back/native buffers can increase RAM. Its native-table patch permits missing native libraries as a warning, leaving a partial change. An owned port should require the complete expected split/ABI set, exact native preimages/layout checks and per-player budget/release accounting, not merely a matching byte table.[18][21]

### 4. Player preference — optional behavior control, not a speed claim

The upstream offers a newer-player default. Retain the owner's ability to select the original player and
limit the change to builds exposing that actual preference. Pairing it with upstream default telemetry options can prevent fresh remote feature configuration, so retaining an earlier kill-check branch alone is not proof that remote safety decisions still update.[5][20][22]

Separate codecs, passthrough, HDR/Dolby Vision,
subtitle formats, transcoding and live playback acceptance from a successful patch/build.[5]

### 5. Broader Plex privacy — candidate, default off

The modern Semicoloncolonel code routes Nitro/React Native and eligible native requests through a shared
filter and applies manifest switches. This is **not the same intervention** as our legacy initializer/lazy-ID
reduction. Network suppression does not establish that SDK threads, queues and retries stop.[2][3][11]

A port should use a small reviewed Plex-specific policy and preserve callback completion, sign-in, personal
server access, Continue Watching and Statsig feature flags. Do not copy the entire multi-app filter or stack
two competing network/initializer patches blindly. The shared helper contains Sentry-ingest rules even though
the Plex entry's comments describe Sentry preservation: this boundary needs explicit resolution and tests,
not a promise that every crash-report path is preserved.[3][11]

The Seek source privacy variant is broader still: its eleven default-on options include remote feature configuration, push/Firebase and ad delivery. Do not import that default profile as “telemetry only.” Preserve those functional services unless an independently selected, clearly described option and tests justify changing them.[20][22]

### 6. Sponsored Home/Discover cleanup — useful, but optimize the filter first

Upstream combines Nitro response filtering with promoted-card rendering changes.[12]

Its response helper is
byte-identical in the three reviewed release sources; the shared code is not three independent features.[2][3][4]

For a performance-first source, the initial helper should not be copied unchanged. Its byte path copies and
UTF-8-decodes the entire body before testing ad markers, even when the response is ultimately returned as-is.
Recursive processing and repeated component serialization also need bounded work, depth and allocation
checks. Test root arrays, nested/empty rows, binary/non-JSON/large bodies, ordinary personal-library entries,
watch availability and response identity on the unchanged path.[12]

Prefer narrow applicable responses, bounded parsing and no per-response logging. Removing a sponsored tile
is a UI/privacy feature; no CPU/RAM/FPS benefit has been measured in this project.

### 7. Client-side on-demand/pause-ad suppression — separately gated candidate

The reviewed code modifies Hermes-bytecode ad-request/pause-ad paths, including repeated module copies in
newer builds. It does not remove ads already inserted into live streams. Test live startup and channel changes
rather than claiming live behavior is untouched, along with VOD startup, resume, duration and subtitles.[2][3]

This stays separate from subscription/entitlement state. No paid-feature unlock, licensing/integrity workaround,
Plex APK redistribution or signature substitution is part of the one-stop goal.

### 8. Optional rating-prompt suppression — low-priority UI candidate

Keep a Plex-only version-gated wrapper around the reviewed Play review-sheet behavior, rather than importing
an all-app patch. A future implementation must preserve completed-task callbacks, handle absent/renamed review
APIs honestly, and avoid advertising a no-op as a successful UI fix. No CPU, RAM or frame-time benefit is claimed.[3]

## What can be imported—and what cannot simply be dropped in

**Candidates, with conditions:** the relevant repositories declare GPLv3. The Semicoloncolonel projects add
section7 attribution/NOTICE, changed-origin and name conditions. A future derived port must retain applicable
notices and source/header credits, mark our changes, preserve required about metadata, publish corresponding
patch source and avoid suggesting upstream endorsement. Hartmanfrost also carries GPLv3 and upstream Morphe NOTICE/branding conditions.[15][16]

Reading public code is not a completed license or
dependency port; check the exact imported files and their original notices before merging.[7][9]
The full upstream credit/NOTICE files are part of that review, not just a short acknowledgment in our README.[8][10]

**Not interchangeable:** our current target is original native-TV `10.30.8.4222`, ARM64/code `971048929`.
The public modern patches target a rewritten client. Matching only the package name is not compatibility.
The TV source's `2026.24.0` declaration requires API32; do not lower that requirement to force support on an
older Android host. Its stable index also lists `2026.22.0` and `2026.23.1`. The mobile stable index lists
through `2026.24.0`; a development-only `2026.24.1` constant is not stable release acceptance.[2][3]

Hartmanfrost's description mentions Android/TV, but its retrieved catalog marks the target MOBILE and includes
an experimental unspecified-version entry. Do not inherit that wildcard or claim TV support from the README.
Each original version/code/ABI, relevant method/native layout and device class needs independent validation.[1][5]

**Exclude:** universal app tools under this review's scope; entitlement unlocking; any license/cryptographic/trust
bypass; unrelated app patches; duplicate
fork implementations; and untested version-list expansion. Excluded implementation was not imported.
The shared rating wrapper is included only as optional Plex-scoped UI value, not another unique performance fix.

## Ideal maintained source

1. **Legacy TV reliability:** retain the four current separately selectable patches and existing regression guards.
2. **Modern TV / modern phone:** separate explicit compatibility and fixtures, sharing reviewed helpers only where
   the code contracts really match. One repository/source can cover both without pretending one APK fits both.
3. **Clear choices:** Reliability, Player/Seek, Interface, Privacy; experimental tuning is visibly separate and off.
4. **Performance admission:** bounded extension size and per-response work, no always-on diagnostic logging,
   frame-time/seek-tail/stall/memory comparisons on matched originals—not labels such as “fast” as proof.
5. **Composition checks:** individual and combined patch application, negative/ambiguous/already-modified inputs,
   normal output structure and callbacks, and no duplicate injected helper namespaces or conflicting replacements.
6. **Release gates:** clean original input, source/notice review, fixtures, full Android/API build, normal signing,
   public bundle/metadata verification, then physical startup/account/playback/remote tests before broad support.
7. **Rollout:** preserve the current signed alpha for testing; stage new modern features in a separate development
   line and only publish supported targets after those gates. No production app replacement from a review.

## Verification boundaries

This pass reads catalog and pinned released source, compares relevant release/HEAD files, hashes shared helpers,
and records inclusion/exclusion decisions. The full released Seek tree has no checked-in automated test suite; source/build descriptions and small author-reported samples are not independent device acceptance.[5]

It does not execute upstream binaries, upload private original APKs,
change devices, grant permissions, weaken compatibility, or measure real playback performance.

Repository artwork is original project artwork, not a Plex/Morphe logo or an endorsement. The custom source icon
is the PNG next to the metadata JSON, as the maintained Manager's avatar resolver specifies; the organization
avatar does not need to change.[14]

## Sources

[1] https://morphe-patches.software/data/catalog.json — Current Morphe community catalog
[2] https://github.com/semicoloncolonel/mobile-enhancement-patches/tree/v1.4.4/patches/src/main/kotlin/semicoloncolonel/mobilestream/patches/plex
[3] https://github.com/semicoloncolonel/tv-stream-patches/tree/v1.3.2/patches/src/main/kotlin/semicoloncolonel/mobilestream/patches/plex
[4] https://github.com/gittermaster/hulu-tv-adblock-patch/tree/v1.2.0-hulu-v6/patches/src/main/kotlin/semicoloncolonel/mobilestream/patches/plex
[5] https://github.com/hartmanfrost/plex-seek-patches/tree/v1.0.0
[6] https://github.com/ajstrick81/morphe-androidtv-patches/blob/v1.73.2/patches-list.json
[7] https://raw.githubusercontent.com/semicoloncolonel/mobile-enhancement-patches/v1.4.4/LICENSE
[8] https://raw.githubusercontent.com/semicoloncolonel/mobile-enhancement-patches/v1.4.4/NOTICE
[9] https://raw.githubusercontent.com/semicoloncolonel/tv-stream-patches/v1.3.2/LICENSE
[10] https://raw.githubusercontent.com/semicoloncolonel/tv-stream-patches/v1.3.2/NOTICE
[11] https://raw.githubusercontent.com/semicoloncolonel/tv-stream-patches/v1.3.2/extensions/extension/src/main/java/semicoloncolonel/mobilestream/extension/shared/privacy/TrackerBlocker.java
[12] https://raw.githubusercontent.com/semicoloncolonel/tv-stream-patches/v1.3.2/extensions/extension/src/main/java/semicoloncolonel/mobilestream/extension/plex/PlexSponsoredFilter.java
[13] https://raw.githubusercontent.com/MorpheApp/morphe-manager/main/app/src/main/java/app/morphe/manager/ui/model/AppPatchSource.kt
[14] https://raw.githubusercontent.com/MorpheApp/morphe-manager/main/app/src/main/java/app/morphe/manager/domain/bundles/PatchBundleSource.kt
[15] https://raw.githubusercontent.com/hartmanfrost/plex-seek-patches/64a6e7ec0aff1012b3e023a358d4bbbe0092c371/LICENSE
[16] https://raw.githubusercontent.com/hartmanfrost/plex-seek-patches/64a6e7ec0aff1012b3e023a358d4bbbe0092c371/NOTICE
[17] https://raw.githubusercontent.com/hartmanfrost/plex-seek-patches/64a6e7ec0aff1012b3e023a358d4bbbe0092c371/extension/src/app/plexseek/extension/KeyFix.java
[18] https://raw.githubusercontent.com/hartmanfrost/plex-seek-patches/64a6e7ec0aff1012b3e023a358d4bbbe0092c371/extension/src/app/plexseek/extension/PlexBuffers.java
[19] https://raw.githubusercontent.com/hartmanfrost/plex-seek-patches/64a6e7ec0aff1012b3e023a358d4bbbe0092c371/extension/src/app/plexseek/extension/SeekTuning.java
[20] https://raw.githubusercontent.com/hartmanfrost/plex-seek-patches/64a6e7ec0aff1012b3e023a358d4bbbe0092c371/extension/src/app/plexseek/extension/TelemetryBlocker.java
[21] https://raw.githubusercontent.com/hartmanfrost/plex-seek-patches/64a6e7ec0aff1012b3e023a358d4bbbe0092c371/patches/src/main/kotlin/app/plexseek/patches/plex/buffering/NativeDemuxCache.kt
[22] https://raw.githubusercontent.com/hartmanfrost/plex-seek-patches/64a6e7ec0aff1012b3e023a358d4bbbe0092c371/patches/src/main/kotlin/app/plexseek/patches/plex/telemetry/DisableTelemetryPatch.kt
