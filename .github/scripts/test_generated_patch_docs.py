"""Documentation-only regression: shared definitions are not distinct patches per form factor."""
import json,os,subprocess,sys,tempfile,unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
class GeneratedPatchDocsTest(unittest.TestCase):
 def test_shared_patch_count_and_target_union_are_truthful(self):
  def compat(form,version):return {'packageName':'com.example.app','name':'Example','formFactor':form,'targets':[{'version':version,'isExperimental':True}]}
  payload={'version':'0.2.0-alpha.1','patches':[
   {'name':'Legacy option','description':'Old target.','default':False,'compatiblePackages':[compat('TV','1.0')]},
   {'name':'Shared modern option','description':'New target.','default':False,'compatiblePackages':[compat('TV','2.0'),compat('MOBILE','2.0')]}]}
  with tempfile.TemporaryDirectory(dir=os.environ.get('TMPDIR')) as tmp:
   d=Path(tmp);(d/'input.json').write_text(json.dumps(payload));(d/'README.md').write_text('<!-- PATCHES_START -->\n<!-- PATCHES_END -->\n')
   r=subprocess.run([sys.executable,str(ROOT/'.github/scripts/generate_patches_readme.py'),'example/project','main',str(d/'input.json'),str(d/'README.md'),str(d/'PATCHES.md')],capture_output=True,text=True,timeout=15)
   self.assertEqual(0,r.returncode,r.stderr)
   readme=(d/'README.md').read_text();details=(d/'PATCHES.md').read_text()
   self.assertIn('**2 patches**',readme)
   tv=next(line for line in readme.splitlines() if 'Example (Android TV)' in line)
   self.assertIn('1.0',tv);self.assertIn('2.0',tv)
   legacy=next(line for line in details.splitlines() if '**Legacy option**' in line)
   self.assertIn('1.0',legacy);self.assertNotIn('2.0',legacy)
if __name__=='__main__':unittest.main()
