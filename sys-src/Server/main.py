import asyncio
import websockets
from game_server import Game_Server


async def main():
    async with websockets.serve(server.handler, "0.0.0.0", 5000):
        await asyncio.Future()


if __name__ == "__main__":
    server = Game_Server()
    asyncio.run(main())

