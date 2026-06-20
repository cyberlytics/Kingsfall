from unittest.mock import MagicMock, patch
import sys
import random
from pathlib import Path

sys.path.append(str(Path(__file__).resolve().parent.parent))

from unit import Unit
import unittest

class Game_ServerTest(unittest.TestCase):

    @patch('random.uniform', return_value=0)
    def test_move(self, mock_uniform):
        unit =Unit(1,0,0,0,15,1)
        unit.move(tick_duration=2)
        self.assertEqual(unit.pos_x,0)
        self.assertEqual(unit.pos_y,15)
        self.assertEqual(unit.state,"MOVING")

if __name__ == '__main__':
    unittest.main()

