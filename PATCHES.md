# Local patch catalog

**Unpublished experimental candidate.** Generated values below come from the actual SDK-loaded bundle.

## Plex TV - animation target correctness

Avoids restarting an animation already headed to its target;handles first-frame reversal and disabled-animation cancellation without removing normal animation.

- Default: off.
- Original input: `com.plexapp.android` / `10.30.8.4222` / `971048929` / ARM64.
- Form factor: TV.

## Plex TV - recycled-card fallback cleanup

Cancels the card's own delayed title fallback before early-return rebinding and on item clearing. Preserves unrelated callbacks and image loading.

- Default: off.
- Original input: `com.plexapp.android` / `10.30.8.4222` / `971048929` / ARM64.
- Form factor: TV.

## Plex TV - single-snapshot remote listener

Fixes a double weak-listener lookup race during remote input dispatch. Keeps existing key behavior;legacy TV only.

- Default: off.
- Original input: `com.plexapp.android` / `10.30.8.4222` / `971048929` / ARM64.
- Form factor: TV.

## Plex legacy - optional tracker startup reduction

Suppresses two reviewed Kochava startup/lazy-ID entry paths. Preserves Context validation,initializer completion and the already built metrics result. Not complete tracker removal;modern Plex Android unsupported.

- Default: off.
- Original input: `com.plexapp.android` / `10.30.8.4222` / `971048929` / ARM64.
- Form factor: same reviewed legacy input across form factors; phone use untested.
