import asyncio
import time
from combat import Combat
from unit import Unit
from gold_mine import Gold_Mine

"""
This class represents one game
"""

class Game:
    UNIT_PRICE = 20
    GOLDMINE_PRICE = 50
    def __init__(self, users):
        self.users = users 
        self.is_running = True
        self.users_messages = asyncio.Queue()
        self.number_of_users = len(users)
        self.combat = Combat()
        self.last_unit_id = 0

    async def add_message(self, user, action, data):  
        await self.users_messages.put({
            "user": user,
            "action": action,
            "data": data
        })

    async def game_loop(self):
        for user in self.users:
            await user.send_message({"action": "start" , "data":{"startTime" : time.time_ns() // 1000000,  "players" : self.number_of_users, "id" : user.player.player_id, "unitSkins": ",".join(str(user.player.unit_skin) for user in self.users) , "castleSkins": ",".join(str(user.player.castle_skin) for user in self.users)}})
        tick_rate =0.5
        while self.is_running:
            start_time =time.perf_counter()
            for user in self.users:
                user.player.gold_amount+=1
            while not self.users_messages.empty():
                message = self.users_messages.get_nowait()
                user = message["user"]
                if message["action"] == "buy_unit" and user.player.gold_amount >= self.UNIT_PRICE:
                    user.player.gold_amount-=self.UNIT_PRICE
                    pos_x = user.player.castle.pos_x
                    pos_y = user.player.castle.pos_y
                    user.player.units.append(Unit(self.last_unit_id,pos_x,pos_y,pos_x,pos_y,user.player.player_id))
                    self.last_unit_id+=1
                elif  message["action"] == "buy_mine" and user.player.gold_amount >= self.GOLDMINE_PRICE:
                    user.player.add_gold_mine()
                    user.player.gold_amount-=self.GOLDMINE_PRICE
                elif message["action"] == "move":
                    units = message["data"]["unitIds"]
                    target_x = message["data"]["targetX"]
                    target_y = message["data"]["targetY"]
                    for unit in user.player.units:
                        if unit.id in units:
                            unit.set_target(target_x,target_y)
                self.users_messages.task_done()

            all_units=[]
            all_castles=[]
            for user in self.users:
                all_castles.append(user.player.castle)
                all_units+=user.player.units
                user.player.update_gold_mines()
            killed_units, destroyed_castles = self.combat.update(all_units,all_castles,tick_rate)
            snapshot = self.build_snapshot_json(all_castles,all_units)
            print(snapshot)
            await self.broadcast(snapshot)
            if killed_units:
                for user in self.users:
                    user.player.units=[i for i in user.player.units if i not in killed_units]
            if destroyed_castles:
                for user in self.users:
                    if user.player.castle in destroyed_castles:
                        await user.send_message({"action": "game_over","data": {"player": user.player.player_id}})
                        user.update_statistics(False, len(user.player.units), user.player.gold_amount)
                        user.player = None
                        user.game_id = None
                        user.in_game = False
                        self.users.remove(user)
            if len(self.users)==1:
                self.users[0].update_statistics(True, len(self.users[0].player.units), self.users[0].player.gold_amount)
                await self.users[0].send_message({"action": "win"})
                self.is_running = False
                break
                

            elapsed = time.perf_counter() -start_time
            sleep_time =tick_rate -elapsed
            if sleep_time > 0:
                await asyncio.sleep(sleep_time)
            else:
                print("Tick to Slow")


    def build_snapshot_json(self, all_castles, all_units):
        units_list=[]
        castles_list =[]
        for unit in all_units:
                units_list.append({
                    "id": unit.id,
                    "x": float(unit.pos_x),
                    "y": float(unit.pos_y),
                    "targetX": float(unit.target_x),
                    "targetY": float(unit.target_y),
                    "hp": unit.health,
                    "team": unit.team, 
                    "state": unit.state
                })
        for castle in all_castles:
            castles_list.append({
                "gold": self.users[castle.team].player.gold_amount,
                "x": float(castle.pos_x),
                "y": float(castle.pos_y),
                "hp": castle.health,
                "team": castle.team
            })
        snapshot_packet = {
            "action": "snapshot",
            "data": {
                "units": units_list,
                "castles": castles_list
            }
        }
        return snapshot_packet






    async def broadcast(self, message):
        for player in self.users:
            await player.send_message(message)