import asyncio
import time

class Game:
    def __init__(self, players):
        self.players = players 
        self.is_running = True
        self.players_messages = asyncio.Queue()
        self.number_of_players = len(players)

    async def add_message(self, user, action, data):  
        await self.players_messages.put({
            "user": user,
            "action": action,
            "data": data
        })

    async def game_loop(self):
        for player in self.players:
            await player.send_message({"action": "start" , "data":{"startTime" : time.time_ns() // 1000000,  "playes" : self.number_of_players, "iinit_game_settingsd" : player.get_player_id(), "unitSkins": ", ".join(str(player.get_unit_skin()) for player in self.players) , "castleSkins": ", ".join(str(player.get_castle_skin()) for player in self.players)}})

        while self.is_running:
            await asyncio.sleep(1)
            await self.broadcast({"action": "gold", "data": {"type": "all", "changes": ",".join(["1"] * self.number_of_players)}})            
            while not self.players_messages.empty():
                message = self.players_messages.get_nowait()
                if message["action"] == "gold":
                    if(player.gold_mines > 0):
                        player.gold_amount += 2 * player.gold_mines
                    else:
                        player.gold_amount += 1
                    await self.multicast(message["user"],{"action": "gold", "data": {"type": "one", "player": message["user"].name, "amount": message["data"]["amount"]}})
                self.players_messages.task_done()
            
            

    async def broadcast(self, message):
        for player in self.players:
            await player.send_message(message)

    async def multicast(self, exeption_player,message):
        for player in self.players:
            if player != exeption_player:
                await player.send_message(message)