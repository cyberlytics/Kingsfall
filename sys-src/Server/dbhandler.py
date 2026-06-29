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

"""This class is responsible for all db actions"""

class DBHandler:

    def __init__(self,collection):
        self.app = Flask(__name__)
        self.client = MongoClient("mongodb+srv://admin:pal3yCN0sxsUufiW@kingsfall-db.0oezuqu.mongodb.net/")
        self.db = self.client["kingsfall-db"]
        self.collection = self.db[collection]

    
class UserHandler(DBHandler):
    MAX_SKINS = 5
    def __init__(self):
        super().__init__("users")


    # Authentication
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
        password = data["password"]

        print(f"Attempting to register user: {username}")

        if not username or not password:
            return False, {"action": "register", "data": {"successful": False, "error": "All fields are required."}}
        elif len(password) < 8:
            return False, {"action": "register", "data": {"successful": False, "error": "Password must be at least 8 characters long."}}
        elif len(username) < 3 or len(username) > 25:
            return False, {"status": "error", "message": "Username must be between 3 and 25 characters long."}


        if self.collection.find_one({"username": username }):
            return False, {"action": "register", "data": {"successful": False, "error": "User already exists."}}



        hashed_password = bcrypt.hashpw(password.encode('utf-8'), bcrypt.gensalt())
        self.collection.insert_one({
            "username": username,
            "password": hashed_password,
            "init_login": datetime.now(),
            "skins": {
                "castle": [0],
                "unit": [0]
            },
            "lootboxes": 2,
            "stats" : {
                "gamesPlayed": 0,
                "gamesWon": 0,
                "unitsDeveloped": 0,
                "goldSpent": 0,
                "collectedSkins": 0,
                "lootboxesOpened": 0
            }
        })

        return True, {"action": "register", "data": {"successful": True}}
    

    # Account management
    def change_password(self, username, old_pw, new_pw):
        user = self.collection.find_one({"username": username})
        print(user, username)
        if not user or not bcrypt.checkpw(old_pw.encode('utf-8'), user["password"]):
            return False, {"action": "change_password", "data": {"successful": False, "error": "User invalid or wrong password."}}
        hashed_password = bcrypt.hashpw(new_pw.encode('utf-8'), bcrypt.gensalt())
        self.collection.update_one({"username": username}, {"$set": {"password": hashed_password}})

        return True, {"action": "change_password", "data": {"successful": True}}
    
    def change_username(self, old_username, new_username):
        user = self.collection.find_one({"username": old_username})
        print(f"before {user['username']}")
        if not user:
            return False, {"action": "change_username", "data": {"successful": False, "error": "User invalid."}}
        elif self.collection.find_one({"username": new_username}):
            return False, {"action": "change_username", "data": {"successful": False, "error": "username already exists."}}
        self.collection.update_one({"username": old_username}, {"$set": {"username": new_username}})

        updated_user = self.collection.find_one({"username": new_username})
        print(f"after {updated_user['username']}")
        return True, {"action": "change_username", "data": {"successful": True}}
    

    # Statistics
    def get_statistics(self, username):
        user = self.collection.find_one({"username": username})
        if user:
            stats = user["stats"]
            return dict(stats)
        else:
            return None

    def update_statistics_game(self, username, won_game, units, gold):
        user = self.collection.find_one({"username": username})
        if not user:
            return False
        
        stats = user["stats"]
        stats["gamesPlayed"] += 1
        if won_game:
            stats["gamesWon"] += 1
        stats["unitsDeveloped"] += units
        stats["goldSpent"] += gold

        self.collection.update_one({"username": username}, {"$set": {"stats": stats}}) 

    def update_statistics_lootbox(self, username, skin_received):
        user = self.collection.find_one({"username": username})
        if not user:
            return False
        
        stats = user["stats"]
        stats["lootboxesOpened"] += 1
        if skin_received:
            stats["collectedSkins"] += 1

        self.collection.update_one({"username": username}, {"$set": {"stats": stats}}) 


    def open_lootbox(self, username):
        user = self.collection.find_one({"username": username})
        if not user:
            return False
        
        amount = user["lootboxes"]
        amount -= 1

        self.collection.update_one({"username": username}, {"$set": {"lootboxes": amount}})


    def get_lootboxes(self, username):
        user = self.collection.find_one({"username": username})
        if not user:
            return False
        
        amount = user["lootboxes"]

        return amount
        

    # Skins
    def load_skins(self, username):
        user = self.collection.find_one({"username": username})
        print(username, user["username"])
        if "skins" in user:
            return {"action": "skin", "data": {"castleSkins": self.encode_skins(user["skins"]["castle"]), 
                                               "unitSkins": self.encode_skins(user["skins"]["unit"])}}
        else:
            return {"action" : "skin", "data" : {"error": "User not found."}}
        
    def get_skins(self, username):
        user = self.collection.find_one({"username": username})
        if user:
            return user["skins"]
        else:
            return None

    def add_skin(self, username, type, skin_id):
        user = self.collection.find_one({"username": username})
        if not user:
            return False
        
        if type == "castle":
            skin_list = list(user["skins"]["castle"])
            skin_list.append(skin_id)
            self.collection.update_one({"username": username}, {"$set": {"skins.castle": skin_list}})
        elif type == "unit":
            skin_list = list(user["skins"]["unit"])
            skin_list.append(skin_id)
            self.collection.update_one({"username": username}, {"$set": {"skins.unit": skin_list}})

    def encode_skins(self, skin_list):
        binary = ""
        for i in range(self.MAX_SKINS - 1, -1, -1):
            if i in skin_list:
                binary += "1"
            else:
                binary += "0"
        return int(binary, 2)

    # Testing
    def query(self, username):
        result = self.collection.find_one({"username": username})
        print(f"Query result: {result}")
        if result is not None:
            return True
        return False
