import websockets
import json
from player import Player
from castle import Castle
from dbhandler import UserHandler

class User:
    NUMBER_OF_CASTLESKINS = 5
    NUMBER_OF_UNITSKINS = 5
    def __init__(self, socket):
        self.socket = socket
        self.logged_in = False
        self.in_game = False
        self.game_id = None
        self.name = ""
        self.dbhandler = UserHandler()
        self.player = None
        self.castle_skins = [0]
        self.unit_skins = [0]

    async def send_message(self,message):
        await self.socket.send(json.dumps(message))

    async def disconect(self, reason):
        await self.socket.close(code=1000, reason=reason)

    def init_skins(self):
        self.castle_skins = self.dbhandler.load_skins(self.name)["data"]["castleSkins"]
        self.unit_skins = self.dbhandler.load_skins(self.name)["data"]["unitSkins"]

    def update_skins(self, type, skin):
        self.dbhandler.add_skin(self.name, type, skin)
        self.castle_skins.append(skin)

    def update_statistics(self, won_game, units, gold):
        self.dbhandler.update_statistics_game(self.name, won_game, units, gold)

    def init_game_settings(self, castle_skin, unit_skin):
        if(castle_skin not in self.castle_skins):
            castle_skin = self.castle_skins[0]
        if(unit_skin not in self.unit_skins):
            unit_skin = self.unit_skins[0]
        self.player = Player(castle_skin, unit_skin)

    def get_game_id(self):
        return self.player.game_id
    
    def get_player_id(self):
        return self.player.player_id
    
    def start_game(self, player_id, game_id,castle_pos_x, castle_pos_y):
        self.player.player_id = player_id
        self.game_id = game_id
        self.in_game = True
        self.player.castle = Castle(castle_pos_x,castle_pos_y,player_id)
    
    def get_castle_skin(self):
        return self.player.castle_skin
    
    def get_unit_skin(self):
        return self.player.unit_skin
    
    def get_units(self):
        return self.player.units
    
    def add_units(self,units):
        self.player.units.extend(units)

    
    



