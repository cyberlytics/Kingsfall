from unittest.mock import MagicMock, patch
import sys
from pathlib import Path

sys.path.append(str(Path(__file__).resolve().parent.parent))

from combat import Combat
from unit import Unit
from castle import Castle
import unittest

class CombatTest(unittest.TestCase):

    def test_update(self):
        
        combat=Combat()
        unit_1 =Unit(id=1,pos_x=0,pos_y=0,target_x=0, target_y=100,team=1)
        unit_2 =Unit(id=2,pos_x=50, pos_y=50, target_x=50,target_y=100, team=1)
        unit_3=Unit(id=3,pos_x=0, pos_y=2, target_x=0,target_y=0,team=2)
        castle = Castle(pos_x=51, pos_y=51, team=2)

        killed_units, destroyed_castles = combat.update([unit_1,unit_2,unit_3],[castle])

        assert unit_3 in killed_units
        assert castle in destroyed_castles

if __name__ == '__main__':
    unittest.main()


        

if __name__ == '__main__':
    unittest.main()

