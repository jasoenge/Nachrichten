# Nachrichten – Geldautomat und Bank-Server

Praktikum Rechnernetze, Aufgabenblatt „Anwendungsschicht“.
Ein Geldautomat (TCP-Client) kommuniziert über ein einfaches Textprotokoll mit dem Bank-Server (TCP-Server).

Die ausführliche Protokollbeschreibung steht in `RNS Abgabe 3.pdf`, der Wireshark-Mitschnitt in `capture_wireshark.pcapng`.

## Projektstruktur

```
src/de/hsrm/nachrichten/
├── codec/     AtmMessage (Nachrichten als Records), MessageCodec (encode/decode), MessageCodecTest (JUnit)
├── client/    TCPClient, Bankautomat (Konsolen-Menü), BankautomatStub (automatischer Test)
├── server/    TCPServer, ServerMain, BankServer (Protokolllogik), Konto, Transaktion
└── database/  SQLite-Anbindung (Zusatzaufgabe 5, noch deaktiviert)
lib/           JUnit 5, SQLite-JDBC
```

## Protokoll (Kurzfassung)

Jede Nachricht ist eine Textzeile (UTF-8), die mit CRLF endet. Das erste Wort ist der Befehl, danach kommen die Parameter, getrennt durch Leerzeichen. Beträge werden in Cent angegeben.

| Anfrage GA → ZR        | Antwort ZR → GA                    |
|------------------------|------------------------------------|
| `AUTH karte pinblock`  | `OK` / `ERROR BAD_PIN`             |
| `BALANCE`              | `OK 25000`                         |
| `WITHDRAW 5000 T17`    | `OK APPROVED` / `ERROR NO_FUNDS`   |
| `DISPENSE T17 OK`      | `OK COMMITTED`                     |
| `DISPENSE T17 FAILED`  | `OK CANCELLED`                     |
| `QUIT`                 | `OK`                               |

Weitere Fehlerantworten: `ERROR NOT_AUTHENTICATED` (Befehl vor AUTH), `ERROR INVALID_TRANSACTION` (unbekannte oder schon abgeschlossene Transaktionsnummer), `ERROR INVALID_MESSAGE`.

Regeln:
- BALANCE, WITHDRAW und DISPENSE sind erst nach erfolgreichem AUTH erlaubt.
- Höchstens 3 PIN-Versuche, danach beendet der Server die Sitzung.
- Bei `OK APPROVED` wird der Betrag nur reserviert, abgebucht wird erst bei `DISPENSE … OK`.
- Eine Transaktionsnummer kann nur einmal abgebucht werden.

Hinweis: In diesem Lehrbeispiel wird die PIN direkt als PIN-Block gesendet. In einem echten System wäre der PIN-Block verschlüsselt.

## Starten

Testdaten: Karte `123456`, PIN `1234`, Startguthaben 500 Euro.

In VS Code (Extension Pack for Java):
1. `server/ServerMain.java` starten
2. `client/Bankautomat.java` (interaktiv) oder `client/BankautomatStub.java` (automatischer Ablauf) starten
3. Tests: `codec/MessageCodecTest.java` über den Test-Explorer ausführen

Über die Konsole:
```
javac -encoding UTF-8 -cp "lib/*" -d bin $(find src -name "*.java")
java -cp bin de.hsrm.nachrichten.server.ServerMain
java -cp bin de.hsrm.nachrichten.client.Bankautomat
```
