package it.uniroma2.smashslot.bean;

import java.time.LocalTime;

public final class RicevutaBean {
    private final int numero;
    private final LocalTime orarioRitiro;
    private final int totaleCentesimi;
    private final String stato;

    public RicevutaBean(int numero, LocalTime orarioRitiro, int totaleCentesimi, String stato) {
        this.numero = numero;
        this.orarioRitiro = orarioRitiro;
        this.totaleCentesimi = totaleCentesimi;
        this.stato = stato;
    }

    public int getNumero() {
        return numero;
    }

    public LocalTime getOrarioRitiro() {
        return orarioRitiro;
    }

    public int getTotaleCentesimi() {
        return totaleCentesimi;
    }

    public String getStato() {
        return stato;
    }
}
