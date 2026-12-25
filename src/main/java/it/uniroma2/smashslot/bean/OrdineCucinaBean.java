package it.uniroma2.smashslot.bean;

import java.time.LocalTime;
import java.util.List;
// Una riga della coda del cuoco: numero, prodotti e orario di ritiro, più lo stato
public class OrdineCucinaBean {
    private final int numero;
    private final List<String> prodotti;
    private final LocalTime orarioRitiro;
    private final String stato;

    public OrdineCucinaBean(int numero, List<String> prodotti, LocalTime orarioRitiro, String stato) {
        this.numero = numero;
        this.prodotti = List.copyOf(prodotti);
        this.orarioRitiro = orarioRitiro;
        this.stato = stato;
    }

    public int getNumero() {
        return numero;
    }

    public List<String> getProdotti() {
        return prodotti;
    }

    public LocalTime getOrarioRitiro() {
        return orarioRitiro;
    }

    public String getStato() {
        return stato;
    }
}
