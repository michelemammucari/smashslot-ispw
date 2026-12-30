package it.uniroma2.smashslot.dao.demo;

import it.uniroma2.smashslot.dao.memoria.OrdineDaoMemoria;
import it.uniroma2.smashslot.model.Ordine;

import java.util.List;
import java.util.Optional;

public final class OrdineDaoDemo extends OrdineDaoMemoria {
    @Override
    protected int ultimoNumeroSalvato() {
        return 0;
    }

    @Override
    protected Optional<Ordine> carica(int numero) {
        return Optional.empty();
    }

    @Override
    protected List<Integer> caricaNumeriNonPronti() {
        return List.of();
    }

    @Override
    protected void inserisci(Ordine ordine) {
        // memoria
    }

    @Override
    protected void modifica(Ordine ordine) {
        // memoria
    }
}
