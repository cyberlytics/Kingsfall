import websockets
import json
from player import Player

class User:
    NUMBER_OF_CASTLESKINS = 5
    NUMBER_OF_UNITSKINS = 5
    def __init__(self, socket):
        self.socket = socket
        self.logged_in = False
        self.in_game = False
        self.game_id = 0
        self.name = ""
        self.player = None
        self.castle_skins = []
        self.unit_skins = []
        self.gold_amount = 0
        self.gold_mines = 0

    async def send_message(self,message):
        await self.socket.send(json.dumps(message))

    async def disconect(self, reason):
        await self.socket.close(code=1000, reason=reason)

    def set_skins(self, castle_skins, unit_skins):
        self.castle_skins = castle_skins
        self.unit_skins = unit_skins

    def init_game_settings(self, castle_skin, unit_skin):
        if(castle_skin not in self.castle_skins):
            castle_skin = self.castle_skins[0]
        if(unit_skin not in self.unit_skins):
            unit_skin = self.unit_skins[0]
        self.player = Player(castle_skin, unit_skin)
        self.in_game = True

    def get_game_id(self):
        return self.player.game_id
    
    def get_player_id(self):
        return self.player.player_id
    
    def start_game(self, player_id, game_id):
        self.player.player_id = player_id
        self.player.game_id = game_id
    
    def get_castle_skin(self):
        return self.player.castle_skin
    
    def get_unit_skin(self):
        return self.player.unit_skin

    
    



