import asyncio
import time
from combat import Combat
from unit import Unit


class Game:
    def __init__(self, players):
        self.players = players 
        self.is_running = True
        self.players_messages = asyncio.Queue()
        self.number_of_players = len(players)
        self.combat = Combat()
        self.last_unit_id = 0

    async def add_message(self, user, action, data):  
        await self.players_messages.put({
            "user": user,
            "action": action,
            "data": data
        })

    async def game_loop(self):
        for player in self.players:
            await player.send_message({"action": "start" , "data":{"startTime" : time.time_ns() // 1000000,  "players" : self.number_of_players, "id" : player.get_player_id(), "unitSkins": ",".join(str(player.get_unit_skin()) for player in self.players) , "castleSkins": ",".join(str(player.get_castle_skin()) for player in self.players)}})
        tick_rate =0.5
        while self.is_running:
            start_time =time.perf_counter()
            for player in self.players:
                player.player.gold_amount+=1
            while not self.players_messages.empty():
                message = self.players_messages.get_nowait()
                user = message["user"]
                if message["action"] == "buy_unit" and user.player.gold_amount >= Unit.UNIT_PRICE:
                    user.player.gold_amount-=Unit.UNIT_PRICE
                    pos_x = user.player.castle.pos_x
                    pos_y = user.player.castle.pos_y
                    user.player.units.append(Unit(self.last_unit_id,pos_x,pos_y,pos_x,pos_y,user.player.player_id))
                    self.last_unit_id+=1
                elif message["action"] == "move":
                    units = message["data"]["unitIds"]
                    target_x = message["data"]["targetX"]
                    target_y = message["data"]["targetY"]
                    for unit in user.get_units():
                        if unit.id in units:
                            unit.set_target(target_x,target_y)
                self.players_messages.task_done()

            all_units=[]
            all_castles=[]
            for user in self.players:
                user.player.update_gold_mines()
                all_castles.append(user.player.castle)
                all_units+=user.player.units
            killed_units, destroyed_castles = self.combat.update(all_units,all_castles,tick_rate)
            snapshot = self.build_snapshot_json(all_castles,all_units)
            print(snapshot)
            await self.broadcast(snapshot)
            if killed_units:
                for player in self.players:
                    player.player.units=[i for i in player.player.units if i not in killed_units]
            if destroyed_castles:
                for player in self.players:
                    if player.player.castle in destroyed_castles:
                        await self.broadcast({"action": "game_over","data": {"player": player.player.player_id}})
                        player.update_statistics(False, 
                                                 len(player.player.units), 
                                                 player.player.gold_amount)
                        player.player = None
                        player.game_id = None
                        player.in_game = False
                        self.players.remove(player)
            if len(self.players)==1:
                self.players[0].update_statistics(True, 
                                                  len(self.players[0].player.units), 
                                                  self.players[0].player.gold_amount)
                await self.players[0].send_message({"action": "win"})
                    

            elapsed = time.perf_counter() -start_time
            sleep_time =tick_rate -elapsed
            if sleep_time > 0:
                await asyncio.sleep(sleep_time)
            else:
                print("Tick zu langsam!")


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
                "gold": self.players[castle.team].player.gold_amount,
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
        for player in self.players:
            await player.send_message(message)

    async def multicast(self, exeption_player,message):
        for player in self.players:
            if player != exeption_player:
                await player.send_message(message)