# Patches

> Generated from `patches-list.json` — **v0.1.0-alpha.1** (`main`) · **4 patches** across **1 app** · back to [README](README.md)

---

## Plex (Android TV) (com.plexapp.android)

**Supported versions:** `experimental 10.30.8.4222`

| Patch | Details |
|---|---|
| **Plex TV - animation target correctness** | Avoids restarting an animation already headed to its target; handles first-frame reversal and disabled-animation cancellation without removing normal animation. |
| **Plex TV - optional tracker startup reduction** | Suppresses two reviewed legacy Kochava startup/lazy-ID entry paths. Preserves Context validation, initializer completion and the existing metrics result. Not complete tracker removal or a measured CPU fix; modern phone Plex is unsupported. |
| **Plex TV - recycled-card fallback cleanup** | Cancels the card's own delayed title fallback before early-return rebinding and on item clearing. Preserves unrelated callbacks and image loading. |
| **Plex TV - single-snapshot remote listener** | Fixes a double weak-listener lookup race during remote input dispatch. Keeps existing key behavior; legacy TV only. |

---
