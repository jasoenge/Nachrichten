package de.hsrm.nachrichten.server;

public class Konto {

    private final int kontoId;
    private int kontostandCent;

    public Konto(int kontoId, int kontostandCent) {
        this.kontoId = kontoId;
        this.kontostandCent = kontostandCent;
    }

    public int getKontoId() {
        return kontoId;
    }

    public int getKontostandCent() {
        return kontostandCent;
    }

    public void abbuchen(int betragCent) {
        kontostandCent -= betragCent;
    }
}
