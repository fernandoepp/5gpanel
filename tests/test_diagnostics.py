import unittest
from unittest.mock import patch

from agent import agent5g
from panel.app.devices import registration_events


class Diagnostics(unittest.TestCase):
    def test_interleaved(self):
        events = registration_events("""2027-01-01T10:00:00Z 01/01 10:00:00.001: [amf] WARNING: [imsi-001010000001234] Registration reject [11]
[imsi-001010000005678] Authentication failure [MAC failure]
[imsi-001010000001234] Registration complete
Registration reject [111]""")
        self.assertEqual([(e['cause'], e['resolved']) for e in events],
                         [(111, False), (20, False), (11, True)])
        self.assertNotIn('0010100000', str(events))
        self.assertEqual(events[-1]['ts'], '2027-01-01T10:00:00Z')

    def test_window(self):
        self.assertEqual(len(registration_events('Authentication failure [21]\n' * 8)), 5)
        self.assertFalse(registration_events('Service reject [11]'))

    @patch.dict(agent5g.CFG, docker_bin='docker')
    @patch.object(agent5g, 'run')
    def test_interfaces(self, run):
        run.return_value = (0, 'Number of gNBs is now 1\nNumber of gNBs is now 2')
        self.assertEqual(agent5g.interface_event('amf')['value'], '2')
        run.return_value = (0, 'SEPP established\nSEPP terminated')
        self.assertEqual(agent5g.interface_event('sepp')['value'], 'SEPP terminated')
        run.return_value = (1, 'No such container')
        self.assertIsNone(agent5g.interface_event('sepp'))

    @patch.dict(agent5g.CFG, docker_bin='docker')
    @patch.object(agent5g, 'run')
    def test_pfcp_per_peer(self, run):
        run.return_value = (0, """10:00 PFCP associated [192.0.2.1]:8805 (smf.c:1)
10:01 PFCP associated [192.0.2.2]:8805 (smf.c:1)
10:02 PFCP de-associated [192.0.2.1]:8805 (smf.c:1)""")
        peers = agent5g.pfcp_log('smf', per_ip=True)
        self.assertTrue(peers['192.0.2.2']['associat'])
        self.assertFalse(peers['192.0.2.1']['associat'])
        self.assertEqual(agent5g.pfcp_log('smf'), peers['192.0.2.1'])
