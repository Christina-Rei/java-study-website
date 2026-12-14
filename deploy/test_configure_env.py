import os
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch
from configure_env import update


class ConfigurationTest(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.path = Path(folder.name) / 'env'
        env = patch.dict(os.environ, {'DB_PASSWORD': 'space $ % " \\', 'DEEPSEEK_API_KEY': 'sk-'+'a'*32}, clear=True)
        env.start()
        self.addCleanup(env.stop)

    def test_repeat_and_rotate(self):
        update(self.path, 'deploy')
        original = self.path.read_text()
        self.assertIn(r'DB_PASSWORD="space $ % \" \\"', original)
        if os.name != 'nt':
            self.assertEqual(0o600, self.path.stat().st_mode & 0o777)
        os.environ.update(DEEPSEEK_API_KEY='sk-'+'b'*32, DB_PASSWORD='ignore', AI_DAILY_LIMIT='99')
        update(self.path, 'deploy')
        self.assertEqual(original, self.path.read_text())
        update(self.path, '--rotate-key')
        self.assertEqual(original.replace('a'*32, 'b'*32), self.path.read_text())
        update(self.path, '--disable-ai')
        update(self.path, 'deploy')
        self.assertIn('DEEPSEEK_API_KEY=""', self.path.read_text())

    def test_upgrade_and_reject_invalid_key(self):
        old = '# note\nDB_USERNAME=test\nDB_PASSWORD=$example\nJWT_SECRET=old\nAI_MONTHLY_BUDGET=8\n'
        self.path.write_text(old)
        update(self.path, 'deploy')
        before = self.path.read_text()
        self.assertTrue(before.startswith(old))
        self.assertEqual(1, before.count('AI_MONTHLY_BUDGET='))
        os.environ['DEEPSEEK_API_KEY'] = ''
        with self.assertRaises(SystemExit):
            update(self.path, '--rotate-key')
        self.assertEqual(before, self.path.read_text())


if __name__ == '__main__':
    unittest.main()
