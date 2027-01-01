import unittest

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
