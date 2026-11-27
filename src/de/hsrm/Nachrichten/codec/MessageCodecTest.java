package codec;

public class MessageCodecTest {

    public static void main(String[] args) {

        testRoundTrip(new AtmMessage.Auth("Karte123", "PIN_BLOCK_ABC"), "AUTH Karte123 PIN_BLOCK_ABC");
        testRoundTrip(new AtmMessage.Balance(), "BALANCE");
        testRoundTrip(new AtmMessage.Withdraw(5000, "T17"), "WITHDRAW 5000 T17");
        testRoundTrip(new AtmMessage.DispenseOk("T17"), "DISPENSE T17 OK");
        testRoundTrip(new AtmMessage.DispenseFailed("T17"), "DISPENSE T17 FAILED");
        testRoundTrip(new AtmMessage.Quit(), "QUIT");

        testRoundTrip(new AtmMessage.Ok(), "OK");
        testRoundTrip(new AtmMessage.OkBalance(25000), "OK 25000");
        testRoundTrip(new AtmMessage.OkApproved(), "OK APPROVED");
        testRoundTrip(new AtmMessage.OkCommitted(), "OK COMMITTED");
        testRoundTrip(new AtmMessage.OkCancelled(), "OK CANCELLED");
        testRoundTrip(new AtmMessage.Error("BAD_PIN"), "ERROR BAD_PIN");

        testInvalid("UNBEKANNT");
        testInvalid("AUTH Karte123");
        testInvalid("WITHDRAW -500 T17");
        testInvalid("WITHDRAW abc T17");
        testInvalid("DISPENSE T17 MAYBE");
        testInvalid("OK -100");

        System.out.println("ERFOLG: Alle Codec-Tests wurden ohne Fehler bestanden!");
    }

    private static void testRoundTrip(AtmMessage original, String erwarteterText) {
        String encoded = MessageCodec.encode(original);
        if (!encoded.equals(erwarteterText)) {
            throw new AssertionError("Encode-Fehler! Erwartet: '" + erwarteterText + "', aber war: '" + encoded + "'");
        }

        AtmMessage decoded = MessageCodec.decode(encoded);
        if (!decoded.equals(original)) {
            throw new AssertionError("Decode-Fehler! Erwartet: " + original + ", aber war: " + decoded);
        }
    }

    private static void testInvalid(String kaputteNachricht) {
        try {
            MessageCodec.decode(kaputteNachricht);
            throw new AssertionError("Fehler erwartet, aber keine Exception bei: '" + kaputteNachricht + "'");
        } catch (IllegalArgumentException erwartet) {

        }
    }
}