package it.uniroma2.smashslot.model;

public class Voucher {
    private final String codice;
    private final int scontoCentesimi;
    private boolean usato;

    public Voucher(String codice, int scontoCentesimi, boolean usato) {
        if (codice == null || codice.isBlank()) {
            throw new IllegalArgumentException("Codice non valido");
        }
        if (scontoCentesimi <= 0) {
            throw new IllegalArgumentException("Sconto non valido: " + scontoCentesimi);
        }
        this.codice = codice;
        this.scontoCentesimi = scontoCentesimi;
        this.usato = usato;
    }

    public String getCodice() {
        return codice;
    }

    public int getScontoCentesimi() {
        return scontoCentesimi;
    }

    public boolean isUsato() {
        return usato;
    }

    public boolean isUtilizzabile() {
        return !usato;
    }

    public void segnaUsato() {
        if (usato) {
            throw new IllegalStateException("Voucher già utilizzato: " + codice);
        }
        usato = true;
    }
}
