/*
 * Zusatzaufgabe 5 – SQL-Datenbank
 * Vorläufig deaktiviert.
 * Wird zu einem späteren Zeitpunkt weiterentwickelt.
package de.hsrm.nachrichten.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class KontoDAO {
     // Prüft die Kartennummer und den PIN-Block
    public int authentifizieren(String kartennummer,
                                String pinBlock) throws SQLException {

        String sql = """
                SELECT konto_id
                FROM karte
                WHERE kartennummer = ?
                AND pin_block = ?
                """;

        try (Connection connection = Database.connect();
            PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            // Platzhalter mit den Eingaben ersetzen
            statement.setString(1, kartennummer);
            statement.setString(2, pinBlock);

            // SQL-Abfrage ausführen
            try (ResultSet result = statement.executeQuery()) {

                // Prüfen, ob eine passende Karte gefunden wurde
                if (result.next()) {
                    return result.getInt("konto_id");
                }
            }
        }

        // Anmeldung fehlgeschlagen
        return -1;
    }

    // Prüft, ob eine Kartennummer existiert
    public boolean karteExistiert(String kartennummer)
            throws SQLException {

        String sql = """
                SELECT kartennummer
                FROM karte
                WHERE kartennummer = ?
                """;

        try (Connection connection = Database.connect();
            PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setString(1, kartennummer);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    // Liest den aktuellen Kontostand aus
    public int getKontostand(int kontoId) throws SQLException {

        String sql = """
                SELECT kontostand_cent
                FROM konto
                WHERE konto_id = ?
                """;

        try (Connection connection = Database.connect();
            PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setInt(1, kontoId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("kontostand_cent");
                }
            }
        }

        // Konto wurde nicht gefunden
        throw new SQLException("Konto nicht gefunden.");
    }

    // Berechnet das verfügbare Guthaben
    // Offene Transaktionen werden berücksichtigt
    public int getVerfuegbaresGuthaben(int kontoId)
            throws SQLException {

        String sql = """
                SELECT kontostand_cent -
                    COALESCE((
                        SELECT SUM(betrag_cent)
                        FROM transaktion
                        WHERE konto_id = konto.konto_id
                        AND status = 'APPROVED'
                    ), 0) AS verfuegbar
                FROM konto
                WHERE konto_id = ?
                """;

        try (Connection connection = Database.connect();
            PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setInt(1, kontoId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("verfuegbar");
                }
            }
        }

        throw new SQLException("Konto nicht gefunden.");
    }

    // Testet den Datenbankzugriff
    public static void main(String[] args) {

        try {

            Database.initialize();

            KontoDAO kontoDAO = new KontoDAO();

            int kontoId =
                    kontoDAO.authentifizieren("123456", "1234");

            System.out.println("Konto-ID: " + kontoId);

            if (kontoId != -1) {

                System.out.println("Anmeldung erfolgreich.");

                System.out.println("Kontostand: "
                        + kontoDAO.getKontostand(kontoId)
                        / 100.0 + " Euro");

                System.out.println("Verfügbares Guthaben: "
                        + kontoDAO.getVerfuegbaresGuthaben(kontoId)
                        / 100.0 + " Euro");

            } else {

                System.out.println("Anmeldung fehlgeschlagen.");
            }

        } catch (SQLException e) {

            System.out.println("Datenbankfehler: "
                    + e.getMessage());
        }
    }
}
*/