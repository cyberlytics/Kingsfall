from unittest.mock import MagicMock, patch
import sys
import random
from pathlib import Path

sys.path.append(str(Path(__file__).resolve().parent.parent))

from combat import Combat
from unit import Unit
from castle import Castle
import unittest

class CombatTest(unittest.TestCase):

    @patch('random.shuffle',lambda x:None)
    @patch('random.uniform',return_value=0)
    def test_update(self, mock_uniform):
        
        combat=Combat()
        unit_1 =Unit(id=1,pos_x=0, pos_y=0, target_x=0,target_y=0, team=1)
        unit_2 =Unit(id=2,pos_x=0, pos_y=1, target_x=0,target_y=1, team=1)
        unit_3 =Unit(id=3,pos_x=0, pos_y=5, target_x=0,target_y=5,team=2)
        unit_4 =Unit(id=2,pos_x=0, pos_y=2, target_x=0,target_y=2, team=1)
        castle = Castle(pos_x=0, pos_y=-10, team=2)
        units= [unit_1,unit_2,unit_3,unit_4]
        castles = [castle]
        killed_units= set()
        destroyed_castles =set()
        for i in range(10):
            killed_units,destroyed_castles =combat.update(units,castles,0.5)
            if unit_3 in killed_units and castle in destroyed_castles:
                break
        
        assert unit_3 in killed_units
        assert castle in destroyed_castles

if __name__ == '__main__':
    unittest.main()