# BCN-2026SS-TeamRot-Kingsfall


## Kurze Beschreibung
Kingsfall ist ein rundenbasiertes Multiplayer Spiel, bei dem die Spieler sich auf einer 2D Karte duellieren. Ziel ist es, gegnerische Burgen durch Einheiten einzunehmen.
Der Client ist in Java geschrieben und wurde für Windows und MacOS getestet.
Das Backend besteht aus den folgenden drei Docker Containern:
- nginx: Netzwerk-Schnittstelle: Nimmt Anfragen an und leitet sie weiter.
- kingsfall: Spiel Logik: Login/Registrierung, Goldmanagement, Truppen, Skins, etc.
- shop: Lootbox Käufe: Verwaltet Bestellungen und übernimmt Geldtransaktion mithilfe der PayPal API

Genaueres finden Sie im technischen Report, der im Ordner sys-doc/TechRep liegt


## Ausführen
Der Client wird durch den Befehl
```bash
./gradlew run
```
im Ordner sys-src/Client gestartet.

Der Server läuft bereits und muss daher nicht ausgeführt werden.
Für Erstellen eines neuen Servers wird folgender Befehl im Ordner sys-src/Server ausgeführt:
```bash
docker compose up
```