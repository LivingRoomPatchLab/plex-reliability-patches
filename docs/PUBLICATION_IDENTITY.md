# Publication identity and first push

This project is independent of Plex and Morphe. Its public owner should be the selected neutral
GitHub organization, not a repository beneath the maintainer's personal username.

## Identity boundary

- A personal GitHub account can administer an organization. Organization membership visibility can be
  private. This changes public branding and the membership list; it does **not** promise anonymity.
- GitHub account-linked commits, PRs, issues, release activity and Actions actors may still identify the
  personal account. GitHub's account-provided `noreply` email hides an email address, not the username.
- Inspect every commit reachable from the branches being pushed, not only the latest working tree.
  This repository's local project/operations attribution is distinct from the account used to push it.
- Use repo-local Git identity settings only. Do not change global identity or borrow saved credentials.
  Do not falsely attribute human commits to GitHub's official automation account.
- Keep home paths, device inventories, private APKs/decompiled sources, account data and signing private
  keys out of the tree and history. Original app fingerprints and verification certificates are public facts.

## Staged rollout

1. Select/create the neutral organization and authenticate privately with an authorized account.
   Do not infer an organization name or publish under the account as a fallback.
2. Create the empty organization repository. Confirm owner, visibility and URL by fresh readback.
3. Inspect the source/history, set the real origin and push the reviewed branches. Do not fabricate a feed URL.
4. First push runs read-only verification: unit tests, Android bundle build/API checks and generated patch list.
   `PUBLISH_RELEASES` is unset/false by default. PRs never run the publishing job.
5. Keep publication disabled until remote validation actually passes for the exact commit. Generate the
   dedicated publisher key with the maintained `generateSigningKey` task in a safe private staging workflow;
   back up the private key privately, commit only `morphe-signing.pub`, and provision the private key as the
   repository's `MORPHE_SIGNING_KEY` Actions secret. Never reset an established source key casually.
6. After release authorization and signing setup, set repository variable `PUBLISH_RELEASES=true`.
   Publishing requires the successful verification job, configured private signing secret and public key.
   Retain the maintained semantic-release flow; use `dev` for experimental releases.
7. Read back the actual release, manifest and assets; independently download/hash/load the bundle and
   verify its signature and Manager import before advertising a usable source. A remote push is not acceptance.

## Platform status

The existing experimental bundle targets the exact legacy ARM64 input described in COMPATIBILITY.md.
Modern phone Plex remains unsupported until separately implemented, built and tested. A passing workflow
or adding a phone label does not create a mobile port. Never upload private Plex APKs to a public runner.

## Primary references

- https://docs.github.com/en/account-and-profile/concepts/organization-membership
- https://docs.github.com/en/account-and-profile/how-tos/organization-membership/publicizing-or-hiding-organization-membership
- https://docs.github.com/en/account-and-profile/how-tos/email-preferences/setting-your-commit-email-address
- https://github.com/MorpheApp/morphe-patches-template
