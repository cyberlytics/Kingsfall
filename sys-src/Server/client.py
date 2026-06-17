import asyncio
import json
import websockets


async def simuliere_spieler(spieler_id):
    # Deine Live-Server-URL mit SSL (wss://)
    uri = "wss://game.kingsfall.site"
    name = f"Spieler_{spieler_id}"

    try:
        async with websockets.connect(uri) as websocket:
            print(f"[{name}] Erfolgreich verbunden!")

            # 1. Login-Anfrage senden (JSON statt reinem Text)
            login_packet = {
                "action": "login",
                "data": {"username": name, "password": "geheimes_passwort"},
            }
            await websocket.send(json.dumps(login_packet))

            await websocket.send(json.dumps({"action": "lootbox", "data": {"type": "amount"}}))
            await websocket.send(json.dumps({"action": "lootbox", "data": {"type": "open"}}))

            skin_packet = {
                "action": "skin"
            }
            await websocket.send(json.dumps(skin_packet))



            # Auf Antwort vom Server warten
            antwort = json.loads(await websocket.recv())
            print(f"[{name}] Server-Antwort auf Login: {antwort}")
    
            await asyncio.sleep(1)

            # 2. Spiel starten (In die Lobby einreihen)
            print(f"[{name}] Reiht sich in die Warteschlange ein...")
            lobby_packet = {"action": "start_game", "data": {"castleSkin":3,"unitSkin": 3}}
            await websocket.send(json.dumps(lobby_packet))

            # 3. Dauerhaft auf Nachrichten vom Server hören
            async for message in websocket:
                daten = json.loads(message)
                print(f"[{name}] Erhalten vom Server: {daten}")

                # Wenn das Dummy-Spiel meldet, dass es gestartet ist:
                if daten.get("action") == "game_started":
                    await asyncio.sleep(2)  # Kurz warten
                    
                    # Schicke eine In-Game Testnachricht an das Spiel!
                    ingame_packet = {
                        "action": "gold",
                        "data": {"amount": "100"},
                    }
                    print(f"[{name}] Sende In-Game Bewegung...")
                    await websocket.send(json.dumps(ingame_packet))

                # Wenn das Spiel vorbei ist, Schleife brechen und Verbindung trennen
                if daten.get("action") == "game_over":
                    print(f"[{name}] Match beendet. Trenne Verbindung.")
                    break

    except Exception as e:
        print(f"[{name}] Fehler: {e}")


async def main():
    # Wir erstellen 5 Spieler-Tasks parallel, um die Lobby vollzumachen
    spieler_tasks = [simuliere_spieler(i) for i in range(5)]
    # Startet alle 5 gleichzeitig
    await asyncio.gather(*spieler_tasks)


if __name__ == "__main__":
    print("Starte Live-Test auf game.kingsfall.site mit 5 Spielern...")
    asyncio.run(main())