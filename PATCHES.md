# Patches

> Generated from `patches-list.json` — **v0.2.0-alpha.1** (`main`) · **10 patches** across **2 apps** · back to [README](README.md)

---

## Plex (com.plexapp.android)

**Supported versions:** `experimental 2026.23.1` `experimental 2026.24.1`

| Patch | Versions | Details |
|---|---|---|
| **Plex modern - buffering time thresholds** | `experimental 2026.23.1`, `experimental 2026.24.1` | Separately controls reviewed startup and rebuffer time thresholds in both player load controls. No RAM target, demux-cache, transfer-buffer, back-buffer or native-library changes. Shorter thresholds may increase stalls, especially over Wi-Fi; not a proven speed gain. Experimental and off by default.<br><sub>Options: Startup buffer time (milliseconds), Rebuffer recovery time (milliseconds)</sub> |
| **Plex modern - client ad-request suppression** | `experimental 2026.23.1`, `experimental 2026.24.1` | Suppresses reviewed client ad-request and pause-ad functions. Does not remove server-inserted live ads; live startup/free-service behavior needs acceptance. Off by default. |
| **Plex modern - decoder operating-rate hint** | `experimental 2026.23.1`, `experimental 2026.24.1` | Optional codec hint affecting whole playback, not only seeking. Raises only positive known rates below the selected hint; preserves unknown and already-higher rates. No frame skipping or bitstream rewriting. May increase power/heat and may not improve seeking. Experimental and off by default.<br><sub>Options: Codec operating-rate hint (fps)</sub> |
| **Plex modern - narrow network privacy** | `experimental 2026.23.1`, `experimental 2026.24.1` | Filters reviewed Plex analytics/measurement and Kochava hosts only on React Native and Nitro request routes. Does not disable SDK initialization or cover every native SDK route. Preserves feature flags, push, authentication and playback endpoints. Failed requests may still trigger app retries; not a proven CPU fix. Off by default. |
| **Plex modern - prefer new player on Automatic** | `experimental 2026.23.1`, `experimental 2026.24.1` | Changes reviewed Automatic-player fallback sites. Explicit Off/prior kill decisions remain; remote feature configuration is not blocked. Codec/HDR/audio/live acceptance required. Off by default. |
| **Plex modern - promoted-card cleanup** | `experimental 2026.23.1`, `experimental 2026.24.1` | Hides two reviewed promoted availability-card components without changing ordinary watch availability. Component-only cleanup; does not rewrite network response bodies. Off by default. |

---

## Plex (Android TV) (com.plexapp.android)

**Supported versions:** `experimental 10.30.8.4222` `experimental 2026.23.1`

| Patch | Versions | Details |
|---|---|---|
| **Plex TV - animation target correctness** | `experimental 10.30.8.4222` | Avoids restarting an animation already headed to its target; handles first-frame reversal and disabled-animation cancellation without removing normal animation. |
| **Plex TV - optional tracker startup reduction** | `experimental 10.30.8.4222` | Suppresses two reviewed legacy Kochava startup/lazy-ID entry paths. Preserves Context validation, initializer completion and the existing metrics result. Not complete tracker removal or a measured CPU fix; modern phone Plex is unsupported. |
| **Plex TV - recycled-card fallback cleanup** | `experimental 10.30.8.4222` | Cancels the card's own delayed title fallback before early-return rebinding and on item clearing. Preserves unrelated callbacks and image loading. |
| **Plex TV - single-snapshot remote listener** | `experimental 10.30.8.4222` | Fixes a double weak-listener lookup race during remote input dispatch. Keeps existing key behavior; legacy TV only. |
| **Plex modern - buffering time thresholds** | `experimental 2026.23.1` | Separately controls reviewed startup and rebuffer time thresholds in both player load controls. No RAM target, demux-cache, transfer-buffer, back-buffer or native-library changes. Shorter thresholds may increase stalls, especially over Wi-Fi; not a proven speed gain. Experimental and off by default.<br><sub>Options: Startup buffer time (milliseconds), Rebuffer recovery time (milliseconds)</sub> |
| **Plex modern - client ad-request suppression** | `experimental 2026.23.1` | Suppresses reviewed client ad-request and pause-ad functions. Does not remove server-inserted live ads; live startup/free-service behavior needs acceptance. Off by default. |
| **Plex modern - decoder operating-rate hint** | `experimental 2026.23.1` | Optional codec hint affecting whole playback, not only seeking. Raises only positive known rates below the selected hint; preserves unknown and already-higher rates. No frame skipping or bitstream rewriting. May increase power/heat and may not improve seeking. Experimental and off by default.<br><sub>Options: Codec operating-rate hint (fps)</sub> |
| **Plex modern - narrow network privacy** | `experimental 2026.23.1` | Filters reviewed Plex analytics/measurement and Kochava hosts only on React Native and Nitro request routes. Does not disable SDK initialization or cover every native SDK route. Preserves feature flags, push, authentication and playback endpoints. Failed requests may still trigger app retries; not a proven CPU fix. Off by default. |
| **Plex modern - prefer new player on Automatic** | `experimental 2026.23.1` | Changes reviewed Automatic-player fallback sites. Explicit Off/prior kill decisions remain; remote feature configuration is not blocked. Codec/HDR/audio/live acceptance required. Off by default. |
| **Plex modern - promoted-card cleanup** | `experimental 2026.23.1` | Hides two reviewed promoted availability-card components without changing ordinary watch availability. Component-only cleanup; does not rewrite network response bodies. Off by default. |

---
