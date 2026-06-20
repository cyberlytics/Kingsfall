import asyncio
import json
import websockets

async def simuliere_spieler(spieler_id):
    uri = "wss://game.kingsfall.site"
    name = f"Hans-Otto_{spieler_id}"

    try:
        async with websockets.connect(uri) as websocket:
            print(f"[{name}] Verbunden!")

            # 1. Login-Prozess
            login_packet = {
                "action": "register",
                "data": {"username": name, "password": "geheimes_passwort"},
            }
            await websocket.send(json.dumps(login_packet))
            
            # Initialer Setup
            await websocket.send(json.dumps({"action": "lootbox", "data": {"type": "amount"}}))
            await websocket.send(json.dumps({"action": "lootbox", "data": {"type": "open"}}))
            await websocket.send(json.dumps({"action": "skin"}))

            # 2. Spiel beitreten
            print(f"[{name}] Trete Spiel bei...")
            lobby_packet = {"action": "start_game", "data": {"castleSkin": 0, "unitSkin": 0}}
            await websocket.send(json.dumps(lobby_packet))

            # 3. Schleife für In-Game Interaktionen
            counter = 0
            async for message in websocket:
                daten = json.loads(message)
                
                # Schöne Log-Ausgabe für alle eingehenden Server-Nachrichten
                aktion = daten.get('action') 
                data = daten.get('data')
                print(f"[{name}] Erhalten: {aktion}, Daten: {data}")
                
                counter += 1

                # Wenn das Spiel startet
                if daten.get("action") == "start":
                    print(f"[{name}] Spiel hat gestartet. Kaufe Einheit...")
                    
                    # --- NEU: Einheit kaufen ---
                    buy_unit_packet = {
                        "action": "buy_unit",
                        "data": {}
                    }
                    await websocket.send(json.dumps(buy_unit_packet))
                    
                    # Kurze Pause, damit der Server den Kauf verarbeiten kann
                    await asyncio.sleep(0.5)

                    print(f"[{name}] Sende Gold-Befehl (Einheit spawnen)...")
                    gold_packet = {
                        "action": "gold",
                        "data": {"posX": 100, "posY": 200}
                    }
                    await websocket.send(json.dumps(gold_packet))
                    
                    await asyncio.sleep(2)
                    
                    print(f"[{name}] Sende Bewegungsbefehl...")
                    move_packet = {
                        "action": "move",
                        "data": {
                            "unitIds": [0],
                            "targetX": 500,
                            "targetY": 500
                        }
                    }
                    await websocket.send(json.dumps(move_packet))

                if daten.get("action") == "game_over":
                    print(f"[{name}] Spiel vorbei.")
                    break

    except Exception as e:
        print(f"[{name}] Fehler: {e}")

async def main():
    spieler_tasks = [simuliere_spieler(i) for i in range(2)]
    await asyncio.gather(*spieler_tasks)

if __name__ == "__main__":
    asyncio.run(main())