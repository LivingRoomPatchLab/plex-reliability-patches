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

    def test_release_requires_private_signing_configuration_and_public_key(self):
        release = job(WORKFLOW.read_text(encoding='utf-8'), 'release')
        self.assertIn('test -n "$MORPHE_SIGNING_KEY"', release)
        self.assertIn('test -s morphe-signing.pub', release)
        self.assertLess(release.index('test -s morphe-signing.pub'), release.index('uses: cycjimmy/semantic-release-action'))

if __name__ == '__main__':
    unittest.main()
