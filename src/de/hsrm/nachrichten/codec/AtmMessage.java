package de.hsrm.nachrichten.codec;

public interface AtmMessage {

    record Auth(String karte, String pinBlock) implements AtmMessage {
    }

    record Balance() implements AtmMessage {
    }

    record Withdraw(int betragCent, String txId) implements AtmMessage {
    }

    record DispenseOk(String txId) implements AtmMessage {
    }

    record DispenseFailed(String txId) implements AtmMessage {
    }

    record Quit() implements AtmMessage {
    }

    record Ok() implements AtmMessage {
    }

    record OkBalance(int kontostandCent) implements AtmMessage {
    }

    record OkApproved() implements AtmMessage {
    }

    record OkCommitted() implements AtmMessage {
    }

    record OkCancelled() implements AtmMessage {
    }

    record Error(String grund) implements AtmMessage {
    }
}