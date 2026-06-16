import asyncio  
import json  
import websockets
from user import User
from game import Game
from dbhandler import UserHandler
from shop import Shop

class Game_Server:
    NUMBER_OF_PLAYERS = 2
    def __init__(self):
        self.user_set = set()  
        self.users_in_lobby = set()  
        self.games = {}
        self.user_handler = UserHandler()  

    async def handler(self, websocket):
        user = User(websocket)
        self.user_set.add(user)  

        try:
            async for message in user.socket:
                try:
                    payload = json.loads(message)
                    action = payload.get("action")
                    data = payload.get("data", {})
                    print(message)
                    
                    if user.in_game == False:
                        await self.process_action(user, action, data)
                    else:
                        await self.games[user.game_id].add_message(user, action, data)
                        
                except json.JSONDecodeError:
                    print("False JSON format send")

        except websockets.exceptions.ConnectionClosed:
            print("Connection lost")
        finally:
            self.handle_disconnect(user)

    def process_login(self, user, data):
        logged_in, message = self.user_handler.login(data.get("username"), data.get("password"))
        if logged_in:
            user.name = data.get("username")
        user.logged_in = logged_in
        return message
    
    def process_register(self, user, data):
        registered, message = self.user_handler.register(data)
        logged_in = registered
        user.logged_in = logged_in
        return message
    
    def process_start_game(self, user, data):
        self.users_in_lobby.add(user)
        castle_skin = data.get("castleSkin")
        unit_skin = data.get("unitSkin")
        user.init_game_settings(castle_skin,unit_skin)
        if len(self.users_in_lobby) >= Game_Server.NUMBER_OF_PLAYERS:
            match_players = list(self.users_in_lobby)[:]
            game_id = f"{len(self.games)}"
            counter = 0
            for player in match_players:
                self.users_in_lobby.remove(player)
                player.start_game(counter,game_id)
                counter+=1
                
            game = Game(match_players) 
            
            self.games[game_id] = game
            asyncio.create_task(game.game_loop())

    def process_skin(self, user):
        message = self.user_handler.load_skins(user.name)
        user.set_skins(self.user_handler.get_skins(user.name)["castle"], 
                        self.user_handler.get_skins(user.name)["unit"])
        return message
    
    def process_lootbox(self, user, data):
        shop = Shop()
        message = shop.handle(data.get("type"),user)
        return message


    async def process_action(self, user, action, data: dict):
        logged_in = user.logged_in
        message = None

        if action == "login":
            message = self.process_login(user, data)
            await user.send_message(message)
        
        elif action == "register":
            message = self.process_register(user, data)
            await user.send_message(message)
        
        elif action == "start_game" and user.logged_in:
            self.process_start_game(user, data)

        elif action == "skin" and user.logged_in:
            message = self.process_skin(user, data)
            await user.send_message(message)

        elif action == "lootbox" and user.logged_in:
            message = self.process_lootbox(user, data)
            await user.send_message(message)

        else:
            message = {"error": "unknown action or not logged in"}
            await user.send_message(message)


    def handle_disconnect(self, user):
        self.user_set.discard(user)
        self.users_in_lobby.discard(user)