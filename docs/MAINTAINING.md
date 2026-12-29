# Maintainer release guide

1. Establish the owner-authorized public GitHub repository; do not infer the publisher from another tool's saved login.
2. Keep `main` and `dev` and the official semantic-release flow. Validate source/test/license/secret scope before any push.
3. A CI build reads `GITHUB_REPOSITORY` for the correct manifest source; local unpublished builds use an honest URN.
4. Never add Plex APKs, original/decompiled methods, private test inputs, device inventories, signing private keys or auth files.
5. If release signing is configured, retain the same dedicated publisher key privately and provision it only as an Actions secret; never disable verification to work around a key mismatch.
6. Confirm real release assets, generated `patches-list.json` and `patches-bundle.json`, their downloaded hashes and normal SDK bundle loading after publication. Only then hand out the actual repository/add-source link.
7. Dev-channel users must enable pre-release in Manager; do not call absent targets compatible or imply the first experimental version is production-accepted.
8. Changes to modern phone support require independently reviewed fingerprints, callback/initializer/deep-link contracts and explicit support metadata, not a version-only edit.

Repository/release publication and physical-device import acceptance may remain blocked until the owner provides
an account/namespace and private authorization. No live URL or completed CI run should be invented.

## Local candidate verification

The local full Gradle run did not pass under its constrained process/host-memory guards. The
candidate was actually built using Kotlin2.4.21, the released Patcher2.9.0 SDK and D8/R8 9.6.3
with min API26; SDK loading discovers four named opt-in patches. Eleven public regression tests
pass, and six private original-input method comparisons match the previously accepted changes
after NOP normalization. A full Android API-signature gate, remote Actions and physical Android
import/application acceptance have not been established. Independent review is unperformed.
The local bundle is unsigned; do not reset/disable verification to accept it in a source that already
expects a signing key. Preserve normal source and APK trust checks.

The small extra regression cases use Java so they can compile without re-running the full Kotlin
compiler on a low-memory host. They retain the same three test assertions, not omitted coverage.
The pinned public changelog dependency uses HTTPS instead of SSH, preserving its exact commit.

## First hosted experimental release

The initial alpha uses the maintained Gradle build/test/API/metadata generation and official documentation generator, followed by a draft release and local SDK signing. This controlled bootstrap keeps the publisher private key off GitHub. The resulting signed asset and feed must be independently downloaded and verified before announcing the source. Keep automated PUBLISH_RELEASES disabled unless an owner-private signing arrangement or an equally verified local-sign process is selected; never upload a private key as an agent shortcut.

The earlier local-candidate limitations above are historical. GitHub Actions now passed full compilation, Android API checking, all11 regression tests and generated metadata for the corrected TV grouping. Physical Manager import/application and playback/performance acceptance remain owner tests. See CHANGELOG.md and the release assets for the actual version.
