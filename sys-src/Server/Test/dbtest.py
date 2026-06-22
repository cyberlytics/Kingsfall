import unittest
import sys
from pathlib import Path

sys.path.append(str(Path(__file__).resolve().parent.parent))

from dbhandler import UserHandler

class TestDB(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.db_handler = UserHandler()
        cls.test_data = {
            "username": "testuser",
            "password": "test1234"
        }

    # Basics
    def test_a_db_connection(self):
        status = self.db_handler.client.admin.command('ping')
        self.assertEqual(status["ok"], 1.0)

    # Registration
    def test_b_db_insert(self):
        status, _ = self.db_handler.register(self.test_data)
        self.assertTrue(status)

    def test_c_db_query(self):
        status = self.db_handler.query(self.test_data["username"])
        self.assertTrue(status)

    def test_d_find_used_user(self):
        status, _ = self.db_handler.register(self.test_data)
        self.assertFalse(status)

    def test_e_missing_fields(self):
        incomplete_data = {
            "username": "incompleteuser",
            "email": "",
            "password": ""
        }
        status, _ = self.db_handler.register(incomplete_data)
        self.assertFalse(status)

    def test_f_invalid_username(self):
        invalid_username_data = {
            "username": "a",
            "email": "valid@domain.com",
            "password": "validpassword"
        }
        status, _ = self.db_handler.register(invalid_username_data)
        self.assertFalse(status)

    # Login
    def test_g_db_login_success(self):
        status, _ = self.db_handler.login(self.test_data["username"], 
                                          self.test_data["password"])
        self.assertTrue(status)

    def test_h_db_login_failure(self):
        status, _ = self.db_handler.login(self.test_data["username"], "wrongpassword")
        self.assertFalse(status)
    
    def test_i_change_pw(self):
        new_pw = "newpassword"
        status, _ = self.db_handler.change_password(self.test_data["username"], 
                                                     self.test_data["password"], new_pw)
        self.assertTrue(status)

    def test_j_change_username(self):
        new_username = "newtestuser"
        status, _ = self.db_handler.change_username(self.test_data["username"], new_username)
        self.assertTrue(status)
    
    # Skins
    def test_k_default_skins(self):
        bit_mask = self.db_handler.encode_skins([0])
        self.assertEqual(bit_mask, 1)

    def test_l_random_skins(self):
        bit_mask = self.db_handler.encode_skins([0, 2, 4])
        self.assertEqual(bit_mask, 21)

    def test_m_load_skins(self):
        msg = self.db_handler.load_skins("newtestuser")
        castle_skin = msg["data"]["castleSkins"]
        unit_skin = msg["data"]["unitSkins"]
        self.assertEqual(castle_skin, 1)
        self.assertEqual(unit_skin, 1)

    def test_n_add_skin(self):
        skins = self.db_handler.get_skins("newtestuser")["castle"]
        self.assertEqual(len(skins), 1)
        self.db_handler.add_skin("newtestuser", "castle", 2)
        skins = self.db_handler.get_skins("newtestuser")["castle"]
        self.assertEqual(len(skins), 2)
        

    # Stats
    def test_o_default_stats(self):
        stats = self.db_handler.get_statistics("newtestuser")
        expected_stats = {
            "gamesPlayed": 0,
            "gamesWon": 0,
            "unitsDeveloped": 0,
            "goldSpent": 0,
            "collectedSkins": 0,
            "lootboxesOpened": 0
        }
        self.assertEqual(stats, expected_stats)

    def test_p_update_stats_game(self):
        # game won
        self.db_handler.update_statistics_game("newtestuser", True, 5, 10)
        stats = self.db_handler.get_statistics("newtestuser")
        expected_stats = {
            "gamesPlayed": 1,
            "gamesWon": 1,
            "unitsDeveloped": 5,
            "goldSpent": 10,
            "collectedSkins": 0,
            "lootboxesOpened": 0
        }
        self.assertEqual(stats, expected_stats)

        # game lost
        self.db_handler.update_statistics_game("newtestuser", False, 3, 5)
        stats = self.db_handler.get_statistics("newtestuser")
        expected_stats = {
            "gamesPlayed": 2,
            "gamesWon": 1,
            "unitsDeveloped": 8,
            "goldSpent": 15,
            "collectedSkins": 0,
            "lootboxesOpened": 0
        }
        self.assertEqual(stats, expected_stats)

    # Deletion
    def test_q_delete_user(self):
        self.db_handler.collection.delete_many({"username": "newtestuser"})
        status = self.db_handler.query("newtestuser")
        self.assertFalse(status)

if __name__ == '__main__':
    unittest.main()