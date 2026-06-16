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
            "email": "example@domain.com",
            "password": "test1234"
        }
        cls.db_handler.collection.delete_many({"username": "newtestuser"})

    # Basics
    def test_db_connection(self):
        status = self.db_handler.client.admin.command('ping')
        self.assertEqual(status["ok"], 1.0)

    # Registration
    def test_db_insert(self):
        status, _ = self.db_handler.register(self.test_data)
        self.assertTrue(status)

    def test_db_query(self):
        status = self.db_handler.query(self.test_data)
        self.assertTrue(status)

    def test_find_used_user(self):
        status, _ = self.db_handler.register(self.test_data)
        self.assertFalse(status)

    def test_missing_fields(self):
        incomplete_data = {
            "username": "incompleteuser",
            "email": "",
            "password": ""
        }
        status, _ = self.db_handler.register(incomplete_data)
        self.assertFalse(status)

    def test_invalid_username(self):
        invalid_username_data = {
            "username": "a",
            "email": "valid@domain.com",
            "password": "validpassword"
        }
        status, _ = self.db_handler.register(invalid_username_data)
        self.assertFalse(status)

    # Login
    def test_db_login_success(self):
        status, _ = self.db_handler.login(self.test_data["username"], 
                                          self.test_data["password"])
        self.assertTrue(status)

    def test_db_login_failure(self):
        status, _ = self.db_handler.login(self.test_data["username"], "wrongpassword")
        self.assertFalse(status)
    
    def test_change_pw(self):
        new_pw = "newpassword"
        status, m = self.db_handler.change_password(self.test_data["username"], 
                                                     self.test_data["password"], new_pw)
        print(m)
        self.assertTrue(status)

    def test_change_username(self):
        new_username = "newtestuser"
        status, m = self.db_handler.change_username(self.test_data["username"], new_username)
        print(m)
        self.assertTrue(status)
    
    # Skins
    def test_default_skins(self):
        bit_mask = self.db_handler.encode_skins([0])
        self.assertEqual(bit_mask, 1)

    def test_random_skins(self):
        bit_mask = self.db_handler.encode_skins([0, 2, 4])
        self.assertEqual(bit_mask, 21)
        
if __name__ == '__main__':
    unittest.main()