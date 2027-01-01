import subprocess
import unittest
from unittest.mock import patch

from agent import agent5g as agent


@patch.dict(agent.CFG, docker_bin='docker')
@patch.object(agent, 'run')
class TestVoip(unittest.TestCase):
    def test_timeout(self, run):
        run.side_effect = subprocess.TimeoutExpired('docker', 15)
        self.assertEqual(agent._voip_motiu('scscf'), (None, None))

    def test_docker_error(self, run):
        run.return_value = (1, 'Error response from daemon')
        self.assertEqual(agent._voip_motiu('scscf'), (None, None))

    def test_version(self, run):
        for current, expected in [('3', '10'), ('10', '3')]:
            line = f'invalid version {current} for table location found, expected {expected}'
            run.return_value = (0, line + '\nERROR init failed')
            self.assertEqual(agent._voip_motiu('scscf'), (line, {
                'taula': 'location', 'te': current, 'espera': expected}))

    def test_lowercase(self, run):
        run.return_value = (0, 'ERROR old\nfatal: missing file\nexit')
        self.assertEqual(agent._voip_motiu('scscf'), ('fatal: missing file', None))

    def test_retry_after_timeout(self, run):
        run.side_effect = [(0, 'running'), subprocess.TimeoutExpired('docker', 15)]
        retries = {'scscf': {'n': 2, 'proper': 0}}
        with patch.dict(agent.VOIP_VIGILA, reintents=retries), \
                patch.object(agent, 'voip_cfg', return_value={'permes': True, 'serveis': ['scscf']}), \
                patch.object(agent, 'voip_pref', return_value={'activa': True, 'aturats': []}), \
                patch.object(agent, '_voip_estats', return_value={'scscf': 'exited'}), \
                patch.object(agent, '_voip_arrenca', return_value=(0, '')) as start:
            agent.voip_amb_el_core()
            start.assert_called_once()
            self.assertEqual(start.call_args.args[0], ['scscf'])
            self.assertEqual(retries['scscf']['n'], 3)
