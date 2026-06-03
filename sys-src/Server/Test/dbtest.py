import unittest
import sys
from pathlib import Path

sys.path.append(str(Path(__file__).resolve().parent.parent))

from dbhandler import DBHandler

class TestDB(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.db_handler = DBHandler()
        cls.test_data = {
            "username": "testuser",
            "email": "example@domain.com",
            "password": "test1234"
        }
        cls.db_handler.users_collection.delete_many({"username": cls.test_data["username"]})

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

    def test_invalid_email(self):
        invalid_email_data = {
            "username": "invalidemailuser",
            "email": "invalidemail",
            "password": "validpassword"
        }
        status, _ = self.db_handler.register(invalid_email_data)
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
        
if __name__ == '__main__':
    unittest.main()