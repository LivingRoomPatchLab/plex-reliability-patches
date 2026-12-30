> **Scope:** This guide describes the four legacy-TV interventions. For the separately gated modern0.2 options and exact inputs, see [Modern implementation](MODERN_IMPLEMENTATION.md).

# Compatibility and acceptance limits

## Reviewed legacy input

- Original package `com.plexapp.android`; version `10.30.8.4222`; code `971048929`; ARM64.
- Input certificate SHA256: `822cd1246884be960e0f2667eb8afc5f7df08920363c2f16742933bfeb5717c6` (public verification data, not a private key).
- Each target method is checked by an exact opcode/register/reference/literal/branch digest before modification.
- Three TV navigation patches, one optional legacy tracker-startup patch; all default false, experimental targets.
- Already patched private TEST builds have a different package/version and are not accepted as original inputs.

## Modern Android phone assessment

The inspected `2026.24.1` input does not contain the legacy key-handler, collapsible TV view, card class,
startup initializer or lazy metrics consumer targeted here. A native Kochava SDK and a React Native bridge
exist, but startup/ID/attribution methods interact with Promise and deep-link callbacks. Those contracts
are not interchangeable with legacy initializer completion. No modern phone patch is declared in this release.
No blanket return from every tracker method, guessed SDK removal or claim of complete privacy is supplied.

## Preservation boundaries

No authentication, entitlement, licensing, transport or cryptographic trust bypass. No playback changes,
private account import, whole-SDK class deletion, host policy, GMS or Shield package policy changes.
Uninstall/data clearing/downgrade are not safe generic rollback procedures. Keep production Plex and data intact.
The patch pack does not clone an app or grant it the original app's platform trust.

## Evidence ladder

Passing synthetic fixtures, matching accepted transformed method bodies, loading a compiled .mpp,
installing an APK, and actual Android UI/playback/performance acceptance are separate gates.
Only the first three are intended build/release engineering gates here. No measured FPS/CPU/battery claim.
