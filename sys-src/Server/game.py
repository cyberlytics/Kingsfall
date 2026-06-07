# game.py
import asyncio

class Game:
    def __init__(self, players):
        self.players = players 
        self.is_running = True
        self.players_messages = asyncio.Queue()
        print(f"[DUMMY GAME] Neues Spiel instanziiert mit {len(players)} Spielern!")

    async def add_message(self, user, action, data):  
        await self.players_messages.put({
            "user": user,
            "action": action,
            "data": data
        })

    async def game_loop(self):
        await self.broadcast({"action": "game_started", "type" : "all"})

        while self.is_running:
            await asyncio.sleep(1)
            await self.broadcast({"action": "gold", "data": {"type": "all", "changes": ",".join(["1"] * len(self.players))}})            
            while not self.players_messages.empty():
                message = self.players_messages.get_nowait()
                if message["action"] == "gold":
                    await self.multicast(message["user"],{"action": "gold", "data": {"type": "one", "player": message["user"].name, "amount": message["data"]["amount"]}})
                self.players_messages.task_done()
            
            

    async def broadcast(self, message):
        for player in self.players:
            await player.send_message(message)

    async def multicast(self, exeption_player,message):
        for player in self.players:
            if player != exeption_player:
                await player.send_message(message)