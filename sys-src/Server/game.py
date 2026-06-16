import asyncio
import time

#importation for game_world_simulation
from game_state import Game_State
from move_update import Move_Update
from combat_rts import CombatRTS
from snapshot import Snapshot

class Game:
    def __init__(self, players):
        self.players = players 
        self.is_running = True
        self.players_messages = asyncio.Queue()
        self.number_of_players = len(players)
        #add class for the game_world_simulation
        self.state = Game_State()
        self.move_system = Move_Update()
        self.combat_system = CombatRTS()
        self.snapshot_system = Snapshot()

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
            await asyncio.sleep(0.05) #NOT MORE 1S, but 0.05 for 20 ticks
            await self.broadcast({"action": "gold", "data": {"type": "all", "changes": ",".join(["1"] * self.number_of_players)}})            
            while not self.players_messages.empty():
                message = self.players_messages.get_nowait()
                #goldsystem
                if message["action"] == "gold":
                    await self.multicast(message["user"],{"action": "gold", "data": {"type": "one", "player": message["user"].name, "amount": message["data"]["amount"]}})
                #inputsystem
                elif message["action"] == "game":
                    self.handle_game_action(message["user"], message["data"])
                self.players_messages.task_done()
            
            #simulate world
            self.move_system.update(self.state)
            self.combat_system.update(self.state)
            #check game end
            #....
            #snashot
            snapshot = self.snapshot_system.build(self.state)
            await self.broadcast(snapshot)
            
            

    async def broadcast(self, message):
        for player in self.players:
            await player.send_message(message)

    async def multicast(self, exeption_player,message):
        for player in self.players:
            if player != exeption_player:
                await player.send_message(message)


    def handle_game_action(self, user, data):

        action_type = data.get("type")
        
        #move unit
        if action_type == "MOVE_UNIT":

            unit_ids = data.get("unitIds", [])

            for unit_id in unit_ids:
                unit = self.find_unit(unit_id)

                if unit:
                    unit.targetX = data.get("targetX")
                    unit.targetY = data.get("targetY")
        #buy unit
        elif action_type == "BUY_UNIT":
            self.buy_unit(user, data)

    def find_unit(self, unit_id):

        for unit in self.state.units:
            if unit.id == unit_id:
                return unit

        return None
    
    def get_castle(self, team):
        for c in self.state.castles:
            if c["team"] == team:
                return c
        return None
    
    def spawn_unit(self, team, x, y):
        unit = {
            "id": self.next_unit_id,
            "team": team,
            "x": x,
            "y": y,
            "targetX": x,
            "targetY": y,
            "hp": 100,
            "state": "IDLE"
        }

        self.next_unit_id += 1
        self.units.append(unit)
        return unit
    
    def buy_unit(self, user, data):

        team = user.team  # ou player_id

        castle = self.get_castle(team)
        cost = 100

        if castle["gold"] < cost:
            return

        castle["gold"] -= cost

        self.state.spawn_unit(
            team,
            castle["x"],
            castle["y"]
        )