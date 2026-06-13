from flask import Flask, render_template, request, jsonify
from pymongo import MongoClient
import bcrypt
from datetime import datetime
from abc import ABC

'''
user-collection structure:

{
    username: "",
    email: "",
    password: "",
    init_login: datetime,
    last_login: datetime,
    skins: {
        castle: [0,1,2],
        unit: [0,1,2]
        }
}
'''

class DBHandler(ABC):

    def __init__(self, collection):
        self.app = Flask(__name__)
        self.client = MongoClient("mongodb+srv://admin:pal3yCN0sxsUufiW@kingsfall-db.0oezuqu.mongodb.net/")
        self.db = self.client["kingsfall-db"]
        self.collection = self.db[collection]

    
class UserHandler(DBHandler):
    def __init__(self):
        super().__init__("users")

    def login(self, username, password):
        if not username or not password:
            return False, {"action": "login", "data": {"successful": False, "error": "Username and password are required."}}

        user = self.collection.find_one({"username": username})

        if user and bcrypt.checkpw(password.encode('utf-8'), user["password"]):
            self.collection.update_one({"username": username}, {"$set": {"last_login": datetime.now()}})
            return True, {"action": "login", "data": {"successful": True}}
        else:
            return False, {"action": "login", "data": {"successful": False, "error": "Invalid username or password."}}

    def register(self, data):
        username = data["username"]
        email = data["email"]
        password = data["password"]

        print(f"Attempting to register user: {username}, {email}")

        if not username or not email or not password:
            return False, {"action": "register", "data": {"successful": False, "error": "All fields are required."}}
        elif len(password) < 8:
            return False, {"action": "register", "data": {"successful": False, "error": "Password must be at least 8 characters long."}}
        elif "@" not in email or "." not in email:
            return False, {"action": "register", "data": {"successful": False, "error": "Invalid email format."}}
        elif len(username) < 3 or len(username) > 25:
            return False, {"action": "register", "data": {"successful": False, "error": "Username must be between 3 and 25 characters long."}}

        if self.collection.find_one({
            "$or": [
                {"username": username},
                {"email": email}
            ]
        }):
            return False, {"action": "register", "data": {"successful": False, "error": "User already exists."}}

        hashed_password = bcrypt.hashpw(password.encode('utf-8'), bcrypt.gensalt())
        self.collection.insert_one({
            "username": username,
            "email": email,
            "password": hashed_password,
            "init_login": datetime.now()
        })

        return True, {"action": "register", "data": {"successful": True}}
    
    def change_password(self, username, old_pw, new_pw):
        user = self.collection.find_one({"username": username})
        print(user, username)
        if not user or not bcrypt.checkpw(old_pw.encode('utf-8'), user["password"]):
            return False, {"action": "change_password", "data": {"successful": False, "error": "User invalid or wrong password."}}
        hashed_password = bcrypt.hashpw(new_pw.encode('utf-8'), bcrypt.gensalt())
        self.collection.update_one({"username": username}, {"$set": {"password": hashed_password}})

        return True, {"action": "change_password", "data": {"successful": True}}
        
    
    # Used for testing purposes only, not used in actual server code
    def query(self, data):
        result = self.collection.find_one({"username": data["username"]})
        print(f"Query result: {result}\nUsername: {data['username']}")
        if result is not None:
            return True
        return False

