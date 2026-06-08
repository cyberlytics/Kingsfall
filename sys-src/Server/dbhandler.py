from flask import Flask, render_template, request, jsonify
from pymongo import MongoClient
import bcrypt
from datetime import datetime

'''
collection structure:

{
    username: "",
    email: "",
    password: "",
    init_login: datetime,
    last_login: datetime
}
'''

class DBHandler:

    def __init__(self):
        self.app = Flask(__name__)
        self.client = MongoClient("mongodb+srv://admin:pal3yCN0sxsUufiW@kingsfall-db.0oezuqu.mongodb.net/")
        self.db = self.client["kingsfall-db"]
        self.users_collection = self.db["users"]

    def login(self, username, password):
        if not username or not password:
            return False, {"action": "login", "data": {"successful": False, "error": "Username and password are required."}}

        user = self.users_collection.find_one({"username": username})

        if user and bcrypt.checkpw(password.encode('utf-8'), user["password"]):
            self.users_collection.update_one({"username": username}, {"$set": {"last_login": datetime.now()}})
            return True, {"action": "login", "data": {"successful": True}}
        else:
            return False, {"action": "login", "data": {"successful": False, "error": "Invalid username or password."}}

    def register(self, data):
        username = data["username"]
        email = data["email"]
        password = data["password"]

        print(f"Attempting to register user: {username}, {email}")

        if not username or not email or not password:
            return False, {"status": "error", "message": "All fields are required."}
        elif len(password) < 8:
            return False, {"status": "error", "message": "Password must be at least 8 characters long."}
        elif "@" not in email or "." not in email:
            return False, {"status": "error", "message": "Invalid email format."}
        elif len(username) < 3 or len(username) > 25:
            return False, {"status": "error", "message": "Username must be between 3 and 25 characters long."}

        if self.users_collection.find_one({
            "$or": [
                {"username": username},
                {"email": email}
            ]
        }):
            return False, {"status": "error", "message": "User already exists."}

        hashed_password = bcrypt.hashpw(password.encode('utf-8'), bcrypt.gensalt())
        self.users_collection.insert_one({
            "username": username,
            "email": email,
            "password": hashed_password,
            "init_login": datetime.now()
        })

        return True, {"status": "success", "message": "Registration successful."}
    
    # Used for testing purposes only, not used in actual server code
    def query(self, data):
        result = self.users_collection.find_one({"username": data["username"]})
        print(f"Query result: {result}\nUsername: {data['username']}")
        if result is not None:
            return True
        return False

