/*
 * Zusatzaufgabe 5 – SQL-Datenbank
 * Vorläufig deaktiviert.
 * Wird zu einem späteren Zeitpunkt weiterentwickelt.
package de.hsrm.nachrichten.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
public class Database {
    
    // Pfad zur SQLite-Datenbank
    private static final String URL = "jdbc:sqlite:bank.db";

    // Verbindung zur Datenbank herstellen
    public static Connection connect() throws SQLException {

        Connection connection = DriverManager.getConnection(URL);

        // Fremdschlüssel in SQLite aktivieren
        try (Statement statement = connection.createStatement()) {

            statement.execute("PRAGMA foreign_keys = ON");

        } catch (SQLException e) {

            connection.close();
            throw e;
        }

        return connection;
    }

    // Datenbank und Tabellen erstellen
    public static void initialize() throws SQLException {

        // Tabelle für Bankkonten
        String kontoTabelle = """
                CREATE TABLE IF NOT EXISTS konto (
                    konto_id INTEGER PRIMARY KEY,
                    kontostand_cent INTEGER NOT NULL
                        CHECK (kontostand_cent >= 0)
                );
                """;

        // Tabelle für Bankkarten
        String karteTabelle = """
                CREATE TABLE IF NOT EXISTS karte (
                    kartennummer TEXT PRIMARY KEY,
                    pin_block TEXT NOT NULL,
                    konto_id INTEGER NOT NULL,
                    FOREIGN KEY (konto_id)
                        REFERENCES konto(konto_id)
                );
                """;

        // Tabelle für Transaktionen
        String transaktionTabelle = """
                CREATE TABLE IF NOT EXISTS transaktion (
                    tx_id TEXT PRIMARY KEY,
                    konto_id INTEGER NOT NULL,
                    betrag_cent INTEGER NOT NULL
                        CHECK (betrag_cent > 0),
                    status TEXT NOT NULL
                        CHECK (status IN (
                            'APPROVED',
                            'COMMITTED',
                            'CANCELLED'
                        )),
                    zeitpunkt TEXT NOT NULL
                        DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (konto_id)
                        REFERENCES konto(konto_id)
                );
                """;

        // Verbindung zur Datenbank aufbauen
        try (Connection connection = connect();
            Statement statement = connection.createStatement()) {

            // Tabellen erstellen
            statement.execute(kontoTabelle);
            statement.execute(karteTabelle);
            statement.execute(transaktionTabelle);

            // Testkonto mit 500 Euro erstellen
            statement.executeUpdate("""
                    INSERT OR IGNORE INTO konto
                    (konto_id, kontostand_cent)
                    VALUES (1, 50000);
                    """);

            // Testkarte für das Konto erstellen
            statement.executeUpdate("""
                    INSERT OR IGNORE INTO karte
                    (kartennummer, pin_block, konto_id)
                    VALUES ('123456', '1234', 1);
                    """);

            System.out.println("Datenbank erfolgreich initialisiert.");
        }
    }

    // Datenbank unabhängig vom Server testen
    public static void main(String[] args) {

        try {

            initialize();

        } catch (SQLException e) {

            System.out.println("Datenbankfehler: " + e.getMessage());
        }
    }
}
*/