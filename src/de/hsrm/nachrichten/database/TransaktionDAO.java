/*
 * Zusatzaufgabe 5 – SQL-Datenbank
 * Vorläufig deaktiviert.
 * Wird zu einem späteren Zeitpunkt weiterentwickelt.
package de.hsrm.nachrichten.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TransaktionDAO {
    // 1. Existenz einer Transaktion überprüfen

    // Überprüft anhand der Transaktions-ID, ob eine
    // Transaktion bereits in der Datenbank vorhanden ist.
    //
    // Rückgabewert:
    // true  = Transaktion existiert
    // false = Transaktion existiert nicht
    public boolean existiert(String txId) throws SQLException {

        // SQL-Abfrage zum Suchen einer Transaktion.
        // Das Fragezeichen ist ein Platzhalter für die txId.
        String sql = """
                SELECT tx_id
                FROM transaktion
                WHERE tx_id = ?
                """;

        // Verbindung zur Datenbank herstellen.
        // Das PreparedStatement bereitet den SQL-Befehl vor.
        //
        // Durch try-with-resources werden die Verbindung
        // und das Statement automatisch geschlossen.
        try (Connection connection = Database.connect();
            PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            // Ersetzt den ersten Platzhalter durch die txId.
            // Die Nummerierung der Platzhalter beginnt bei 1.
            statement.setString(1, txId);

            // Führt die SELECT-Abfrage aus.
            // Das Ergebnis wird im ResultSet gespeichert.
            try (ResultSet result = statement.executeQuery()) {

                // next() bewegt den Zeiger zur ersten Ergebniszeile.
                //
                // Gibt es eine Ergebniszeile, existiert die
                // gesuchte Transaktion und true wird zurückgegeben.
                return result.next();
            }
        }
    }

    // 2. Neue Transaktion erstellen

    // Erstellt eine neue Transaktion in der Datenbank.
    //
    // Parameter:
    // txId       = eindeutige Transaktions-ID
    // kontoId    = ID des zugehörigen Bankkontos
    // betragCent = gewünschter Abhebungsbetrag in Cent
    //
    // Der Betrag wird zunächst nur reserviert.
    // Es findet noch keine tatsächliche Abbuchung statt.
    //
    // Rückgabewert:
    // true  = Transaktion wurde erfolgreich erstellt
    // false = Transaktion konnte nicht erstellt werden
    public boolean erstellen(String txId, int kontoId,
                            int betragCent) throws SQLException {

        // Eingaben überprüfen:
        // Der Betrag muss größer als 0 sein.
        // Die Transaktions-ID darf weder null noch leer sein.
        if (betragCent <= 0 || txId == null || txId.isBlank()) {
            return false;
        }

        
        // Die Transaktion wird nur erstellt, wenn:
        // - das Konto existiert,
        // - genügend verfügbares Guthaben vorhanden ist,
        // - die Transaktions-ID noch nicht existiert.

        String sql = """
                INSERT INTO transaktion
                    (tx_id, konto_id, betrag_cent, status)
                SELECT ?, konto_id, ?, 'APPROVED'
                FROM konto
                WHERE konto_id = ?
                AND kontostand_cent - COALESCE((
                    SELECT SUM(betrag_cent)
                    FROM transaktion
                    WHERE konto_id = konto.konto_id
                    AND status = 'APPROVED'
                ), 0) >= ?
                AND NOT EXISTS (
                    SELECT 1
                    FROM transaktion
                    WHERE tx_id = ?
                )
                """;

        // Datenbankverbindung herstellen und
        // SQL-Befehl vorbereiten.
        try (Connection connection = Database.connect();
            PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            // Erster Platzhalter: Transaktions-ID
            statement.setString(1, txId);

            // Zweiter Platzhalter: Abhebungsbetrag in Cent
            statement.setInt(2, betragCent);

            // Dritter Platzhalter: ID des Bankkontos
            statement.setInt(3, kontoId);

            // Vierter Platzhalter: benötigtes Guthaben
            statement.setInt(4, betragCent);

            // Fünfter Platzhalter: Transaktions-ID,
            // um doppelte Transaktionen zu verhindern
            statement.setString(5, txId);

            // executeUpdate() führt den INSERT-Befehl aus
            // und gibt die Anzahl der veränderten Zeilen zurück.
            //
            // 1 = Eine Transaktion wurde eingefügt.
            // 0 = Keine Transaktion wurde eingefügt.
            return statement.executeUpdate() == 1;
        }
    }


    // 3. Status einer Transaktion abfragen

    // Gibt den aktuellen Status einer Transaktion zurück.
    //
    // Mögliche Rückgabewerte:
    // APPROVED  = Abhebung genehmigt
    // COMMITTED = Abhebung erfolgreich abgeschlossen
    // CANCELLED = Abhebung abgebrochen
    // null      = Transaktion nicht gefunden
    public String getStatus(String txId, int kontoId)
            throws SQLException {

        // Eine neue Verbindung zur Datenbank herstellen.
        try (Connection connection = Database.connect()) {

            // Ruft die interne getStatus-Methode auf
            // und übergibt die bestehende Verbindung.
            return getStatus(connection, txId, kontoId);
        }
    }

    // 4. Interne Statusabfrage

    // Diese Methode ist private, da sie nur innerhalb
    // dieser Klasse verwendet werden soll.
    //
    // Im Gegensatz zur öffentlichen getStatus-Methode
    // verwendet sie eine bereits bestehende Verbindung.
    //
    // Das ist besonders wichtig, wenn mehrere SQL-Befehle
    // innerhalb derselben Datenbanktransaktion laufen.
    private String getStatus(Connection connection,
                            String txId, int kontoId)
            throws SQLException {

        // Status der gesuchten Transaktion abfragen.
        //
        // Zusätzlich wird die Konto-ID überprüft,
        // damit ein angemeldetes Konto nicht auf
        // Transaktionen anderer Konten zugreifen kann.
        String sql = """
                SELECT status
                FROM transaktion
                WHERE tx_id = ?
                AND konto_id = ?
                """;

        // SQL-Befehl mit der vorhandenen Verbindung vorbereiten.
        try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            // Platzhalter mit den entsprechenden Werten füllen.
            statement.setString(1, txId);
            statement.setInt(2, kontoId);

            // SELECT-Abfrage ausführen.
            try (ResultSet result = statement.executeQuery()) {

                // Prüfen, ob eine passende Transaktion existiert.
                if (result.next()) {

                    // Wert aus der Spalte "status" zurückgeben.
                    return result.getString("status");
                }
            }
        }

        // Keine passende Transaktion gefunden.
        return null;
    }


    // 5. Erfolgreiche Geldabhebung abschließen

    // Diese Methode wird aufgerufen, wenn der Bankautomat
    // das Geld erfolgreich ausgegeben hat.
    //
    // Der Bankautomat sendet dafür:
    // DISPENSE <txId> OK
    //
    // Es müssen zwei Änderungen durchgeführt werden:
    //
    // 1. Transaktionsstatus auf COMMITTED setzen.
    // 2. Abhebungsbetrag vom Kontostand abziehen.
    //
    // Beide Änderungen müssen gemeinsam gespeichert werden.
    // Falls eine Änderung fehlschlägt, müssen beide
    // rückgängig gemacht werden.
    public boolean abschliessen(String txId, int kontoId)
            throws SQLException {

        // Erster SQL-Befehl:
        // Ändert den Status von APPROVED zu COMMITTED.
        //
        // Nur genehmigte Transaktionen dürfen
        // abgeschlossen werden.
        //
        // Bereits abgeschlossene oder abgebrochene
        // Transaktionen werden dadurch nicht verändert.
        String statusSQL = """
                UPDATE transaktion
                SET status = 'COMMITTED'
                WHERE tx_id = ?
                AND konto_id = ?
                AND status = 'APPROVED'
                """;


        // Zweiter SQL-Befehl:
        // Zieht den Abhebungsbetrag vom Kontostand ab.
        //
        // Der Betrag wird direkt aus der Transaktionstabelle
        // gelesen und nicht erneut vom Client übernommen.
        //
        // Dadurch kann der ursprünglich genehmigte Betrag
        // beim Abschließen nicht verändert werden.
        //
        // Zusätzlich wird überprüft, ob der Kontostand
        // für die Abbuchung ausreicht.
        String abbuchungSQL = """
                UPDATE konto
                SET kontostand_cent = kontostand_cent - (
                    SELECT betrag_cent
                    FROM transaktion
                    WHERE tx_id = ?
                    AND konto_id = ?
                )
                WHERE konto_id = ?
                AND kontostand_cent >= (
                    SELECT betrag_cent
                    FROM transaktion
                    WHERE tx_id = ?
                    AND konto_id = ?
                )
                """;


        // Verbindung zur Datenbank herstellen.
        try (Connection connection = Database.connect()) {

            // Standardmäßig speichert JDBC jeden erfolgreichen
            // SQL-Befehl automatisch (AutoCommit).
            //
            // Das automatische Speichern wird deaktiviert,
            // damit beide UPDATE-Befehle gemeinsam innerhalb
            // einer Datenbanktransaktion ausgeführt werden.
            connection.setAutoCommit(false);

            try {

                // Schritt 1: Transaktionsstatus ändern

                try (PreparedStatement statement =
                            connection.prepareStatement(statusSQL)) {

                    // Transaktions-ID einsetzen.
                    statement.setString(1, txId);

                    // Konto-ID einsetzen.
                    statement.setInt(2, kontoId);

                    // SQL-Befehl ausführen und prüfen,
                    // ob genau eine Zeile geändert wurde.
                    if (statement.executeUpdate() != 1) {

                        // Falls keine Zeile geändert wurde,
                        // überprüfen wir den aktuellen Status.
                        String status =
                                getStatus(connection, txId, kontoId);

                        // Noch nicht gespeicherte Änderungen
                        // rückgängig machen.
                        connection.rollback();

                        // Falls die Transaktion bereits COMMITTED
                        // ist, wurde sie zuvor abgeschlossen.
                        //
                        // In diesem Fall geben wir true zurück,
                        // ohne erneut Geld abzubuchen.
                        //
                        // Das verhindert doppelte Abbuchungen,
                        // wenn der Client dieselbe Nachricht
                        // mehrfach an den Server sendet.
                        return "COMMITTED".equals(status);
                    }
                }

                // Schritt 2: Geld vom Konto abbuchen

                try (PreparedStatement statement =
                            connection.prepareStatement(abbuchungSQL)) {

                    // Erster Platzhalter:
                    // Transaktions-ID zur Ermittlung des Betrags.
                    statement.setString(1, txId);

                    // Zweiter Platzhalter:
                    // Konto-ID der Transaktion.
                    statement.setInt(2, kontoId);

                    // Dritter Platzhalter:
                    // Konto-ID des zu belastenden Kontos.
                    statement.setInt(3, kontoId);

                    // Vierter Platzhalter:
                    // Transaktions-ID für die Guthabenprüfung.
                    statement.setString(4, txId);

                    // Fünfter Platzhalter:
                    // Konto-ID für die Guthabenprüfung.
                    statement.setInt(5, kontoId);

                    // Abbuchung ausführen.
                    // Es muss genau ein Konto geändert werden.
                    if (statement.executeUpdate() != 1) {

                        // Abbuchung fehlgeschlagen.
                        //
                        // Auch die vorherige Änderung des
                        // Transaktionsstatus wird rückgängig gemacht.
                        connection.rollback();

                        return false;
                    }
                }


                // Schritt 3: Änderungen dauerhaft speichern

                // Beide SQL-Befehle waren erfolgreich.
                //
                // commit() speichert sowohl den neuen Kontostand
                // als auch den neuen Transaktionsstatus dauerhaft.
                connection.commit();

                // Geldabhebung erfolgreich abgeschlossen.
                return true;

            } catch (SQLException e) {

                // Falls während der Datenbanktransaktion
                // ein SQL-Fehler auftritt, werden alle noch
                // nicht gespeicherten Änderungen rückgängig gemacht.
                connection.rollback();

                // Fehler an die aufrufende Methode weitergeben,
                // damit der BankServer darauf reagieren kann.
                throw e;
            }
        }
    }


    // 6. Geldabhebung abbrechen

    // Diese Methode wird aufgerufen, wenn der Bankautomat
    // das Geld nicht erfolgreich ausgeben konnte.
    // Der Bankautomat sendet dafür:
    // DISPENSE <txId> FAILED
    //
    // Der Status wird von APPROVED zu CANCELLED geändert.
    //
    // Da das Geld bisher nur reserviert wurde,
    // muss kein Geld zurück auf das Konto gebucht werden.
    public boolean abbrechen(String txId, int kontoId)
            throws SQLException {

        // SQL-Befehl zum Ändern des Transaktionsstatus.
        //
        // Nur offene Transaktionen mit dem Status APPROVED
        // dürfen abgebrochen werden.
        String sql = """
                UPDATE transaktion
                SET status = 'CANCELLED'
                WHERE tx_id = ?
                AND konto_id = ?
                AND status = 'APPROVED'
                """;

        // Verbindung zur Datenbank herstellen
        // und SQL-Befehl vorbereiten.
        try (Connection connection = Database.connect();
            PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            // Transaktions-ID einsetzen.
            statement.setString(1, txId);

            // Konto-ID einsetzen.
            statement.setInt(2, kontoId);

            // SQL-Befehl ausführen.
            //
            // Wenn genau eine Zeile geändert wurde,
            // wurde die Transaktion erfolgreich abgebrochen.
            if (statement.executeUpdate() == 1) {
                return true;
            }

            // Falls keine Zeile geändert wurde, überprüfen
            // wir, ob die Transaktion bereits abgebrochen wurde.
            //
            // Wiederholte Abbruchnachrichten werden akzeptiert,
            // ohne die Datenbank erneut verändern zu müssen.
            //
            // Bei einer abgeschlossenen oder nicht vorhandenen
            // Transaktion wird false zurückgegeben.
            return "CANCELLED".equals(
                    getStatus(connection, txId, kontoId));
        }
    }
}
*/