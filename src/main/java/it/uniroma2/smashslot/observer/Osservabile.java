package it.uniroma2.smashslot.observer;

import java.util.ArrayList;
import java.util.List;

public class Osservabile {
    private final List<Osservatore> osservatori = new ArrayList<>();

    protected Osservabile() {
    }

    protected void notificaOsservatori() {
        for (Osservatore osservatore : List.copyOf(osservatori)) {
            osservatore.aggiorna();
        }
    }

    public void aggiungiOsservatore(Osservatore o) {
        if (o == null){
            throw new IllegalArgumentException("Osservatore mancante");
        }
        osservatori.add(o);
    }

    public void rimuoviOsservatore(Osservatore osservatore) {
        this.osservatori.remove(osservatore);
    }
}
