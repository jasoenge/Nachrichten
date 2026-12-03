package de.hsrm.nachrichten.server;

public class Transaktion {

    public enum Status {
        APPROVED,
        COMMITTED,
        CANCELLED
    }

    private final String txId;
    private final int betragCent;
    private Status status;

    public Transaktion(String txId, int betragCent) {
        this.txId = txId;
        this.betragCent = betragCent;
        this.status = Status.APPROVED;
    }

    public String getTxId() {
        return txId;
    }

    public int getBetragCent() {
        return betragCent;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
