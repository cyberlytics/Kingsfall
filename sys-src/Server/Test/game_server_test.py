from unittest.mock import MagicMock, patch
import json
import sys
from pathlib import Path

sys.path.append(str(Path(__file__).resolve().parent.parent))

from game_server import Game_Server

import unittest

class Game_ServerTest(unittest.TestCase):

    def setUp(self):
        self.user1 = MagicMock()
        self.db_handler = MagicMock()
        with patch('game_server.UserHandler'):
            self.server = Game_Server()
        self.server.user_handler = self.db_handler

    def test_process_login(self):
        message = {"action":"login", "data" : {"username": "paul", "password": "hsdhsfdgeegew"}}
        self.db_handler.login.return_value = (True,{"action": "login", "data": {"successful": True}})
        return_message = self.server.process_login(self.user1,message)
        self.assertEqual(return_message,{"action": "login", "data": {"successful": True}})

    def test_process_register(self):
        message = {"action":"register", "data" : {"username": "paul", "password": "hsdhsfdgeegew"}}
        self.db_handler.register.return_value = (True,{"status": "success", "message": "Registration successful."})
        return_message = self.server.process_register(self.user1,message)
        self.assertEqual(return_message,{"status": "success", "message": "Registration successful."})

    def test_process_skin(self):
        message = {'action': 'skin'}
        self.user1.castle_skins = [0,4]
        self.user1.unit_skins = [0,3]
        self.db_handler.load_skins.return_value = {"action": "skin", "data": {"castleSkins": 17, "unitSkins": 9}}
        return_message = self.server.process_skin(self.user1)
        self.assertEqual(return_message,{"action" : "skin", "data" : {"castleSkins": 17, "unitSkins" : 9}})

if __name__ == '__main__':
    unittest.main()

