import websockets
import json

class User:
    def __init__(self, socket):
        self.socket = socket
        self.logged_in = False
        self.in_game = False
        self.game_id = 0
        self.name = ""

    async def send_message(self,message):
        await self.socket.send(json.dumps(message))

    async def disconect(self, reason):
        await self.socket.close(code=1000, reason=reason)


