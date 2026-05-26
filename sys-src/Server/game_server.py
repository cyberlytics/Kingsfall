import asyncio  
import json  
import websockets
from user import User
from game import Game
from login import Login
from register import Register
from shop import Shop

class Game_Server:

    def __init__(self):
        self.user_set = set()  
        self.users_in_lobby = set()  
        self.games = {}  

    async def handler(self, websocket):
        user = User(websocket)
        self.user_set.add(user)  

        try:
            async for message in user.socket:
                try:
                    payload = json.loads(message)
                    action = payload.get("action")
                    data = payload.get("data", {})
                    
                    if user.in_game == False:
                        await self.process_action(user, action, data)
                    else:
                        self.games[user.game_id].add_message(user, action, data)
                        
                except json.JSONDecodeError:
                    print("False JSON format send")

        except websockets.exceptions.ConnectionClosed:
            print("Connection lost")
        finally:
            self.handle_disconnect(user)

    async def process_action(self, user, action, data):
        if action == "login":
            login_handler = Login()
            logged_in, message = login_handler.execute(data)
            user.logged_in = logged_in
            await user.send_message(message)

        elif action == "register":
            register_handler = Register()
            registered, message = register_handler.execute(data)
            user.logged_in = registered
            await user.send_message(message)

        elif action == "start_game" and user.logged_in:
            self.users_in_lobby.add(user)

            if len(self.users_in_lobby) >= 5:
                match_players = list(self.users_in_lobby)[:5]
                game_id = f"game_{len(self.games)}"
                
                for player in match_players:
                    self.users_in_lobby.remove(player)
                    player.in_game = True  
                    player.game_id = game_id
                    
                game = Game(match_players) 
                
                self.games[game_id] = game
                asyncio.create_task(game.game_loop())

        elif action == "shop" and user.logged_in:
            shop_handler = Shop()
            message = shop_handler.execute(data)
            await user.send_message(message)

        else:
            await user.send_message({"error": "unknown action"})

    def handle_disconnect(self, user):
        self.user_set.discard(user)
        self.users_in_lobby.discard(user)