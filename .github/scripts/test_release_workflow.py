"""Small stdlib regressions for publication gates; no APKs or credentials."""
from pathlib import Path
import re
import unittest

ROOT = Path(__file__).resolve().parents[2]
WORKFLOW = ROOT / '.github/workflows/release.yml'

def job(text, name):
    match = re.search(r'^  ' + re.escape(name) + r':\n(.*?)(?=^  [A-Za-z_-]+:|\Z)', text, re.M | re.S)
    return match.group(1) if match else ''

class ReleaseWorkflowTest(unittest.TestCase):
    def test_release_requires_successful_test_and_android_validation(self):
        text = WORKFLOW.read_text(encoding='utf-8')
        self.assertIn('needs: verify', job(text, 'release'))
        validation = job(text, 'verify')
        self.assertIn(':patches:test :patches:buildAndroid :patches:generatePatchesList', validation)
        self.assertIn('contents: read', validation)
        self.assertNotIn('secrets.', validation)

    def test_publication_is_explicit_opt_in_and_pull_requests_only_verify(self):
        text = WORKFLOW.read_text(encoding='utf-8')
        self.assertIn('  pull_request:', text)
        release = job(text, 'release')
        self.assertIn("github.event_name != 'pull_request'", release)
        self.assertIn("vars.PUBLISH_RELEASES == 'true'", release)

    def test_backmerge_cannot_write_after_failed_or_skipped_release(self):
        text = WORKFLOW.read_text(encoding='utf-8')
        backmerge = job(text, 'backmerge')
        self.assertIn("needs.release.result == 'success'", backmerge)
        self.assertIn("vars.PUBLISH_RELEASES == 'true'", backmerge)

    def test_reviewed_legacy_patches_do_not_advertise_untested_mobile_targets(self):
        source = (ROOT / 'patches/src/main/kotlin/community/plexreliability/PlexPatches.kt').read_text(encoding='utf-8')
        targets = re.findall(r'compatibleWith\(compatibility\((true|false)\)\)', source)
        self.assertEqual(4, len(targets))
        self.assertEqual({'true'}, set(targets))

    def test_patch_names_and_descriptions_are_complete_and_readable(self):
        source = (ROOT / 'patches/src/main/kotlin/community/plexreliability/PlexPatches.kt').read_text(encoding='utf-8')
        patches = re.findall(r'patch\(name="([^"]+)",description="([^"]+)",default=(false|true)', source)
        self.assertEqual(4, len(patches))
        self.assertEqual(4, len({name for name, _, _ in patches}))
        for name, description, default in patches:
            self.assertTrue(name.startswith('Plex TV - '))
            self.assertTrue(description.endswith('.'))
            self.assertNotRegex(description, r';\S')
            self.assertEqual('false', default)

    def test_verified_build_artifacts_are_retained_without_private_inputs(self):
        validation = job(WORKFLOW.read_text(encoding='utf-8'), 'verify')
        self.assertIn('actions/upload-artifact@v7.0.2', validation)
        self.assertIn('patches/build/libs/*.mpp', validation)
        self.assertIn('patches/build/test-results/test/*.xml', validation)
        self.assertNotIn('private-inputs', validation)

    def test_release_requires_private_signing_configuration_and_public_key(self):
        release = job(WORKFLOW.read_text(encoding='utf-8'), 'release')
        self.assertIn('test -n "$MORPHE_SIGNING_KEY"', release)
        self.assertIn('test -s morphe-signing.pub', release)
        self.assertLess(release.index('test -s morphe-signing.pub'), release.index('uses: cycjimmy/semantic-release-action'))

if __name__ == '__main__':
    unittest.main()
