package it.uniroma2.smashslot.dao.demo;

import it.uniroma2.smashslot.dao.OrdineDao;
import it.uniroma2.smashslot.model.Ordine;
import it.uniroma2.smashslot.model.StatoOrdine;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class OrdineDaoDemo implements OrdineDao {
    private final Map<Integer, Ordine> ordiniPerNumero = new LinkedHashMap<>();

    @Override
    public int prossimoNumero() {
        int massimo = 0;
        for (int numero : ordiniPerNumero.keySet()) {
            if (numero > massimo) {
                massimo = numero;
            }
        }
        return massimo + 1;
    }

    @Override
    public void salva(Ordine ordine) {
        if (ordine == null) {
            throw new IllegalArgumentException("Ordine mancante");
        }
        if (ordine.getNumero() == 0) {
            throw new IllegalStateException("Ordine non confermato: numero 0");
        }
        if (ordiniPerNumero.containsKey(ordine.getNumero())) {
            throw new IllegalStateException("Ordine già presente: " + ordine.getNumero());
        }
        ordiniPerNumero.put(ordine.getNumero(), ordine);
    }

    @Override
    public void aggiorna(Ordine ordine) {
        if (ordine == null) {
            throw new IllegalArgumentException("Ordine mancante");
        }
        if (!ordiniPerNumero.containsKey(ordine.getNumero())) {
            throw new IllegalStateException("Ordine inesistente: " + ordine.getNumero());
        }
        ordiniPerNumero.put(ordine.getNumero(), ordine);
    }

    @Override
    public List<Ordine> trovaNonPronti() {
        List<Ordine> nonPronti = new ArrayList<>();
        for (Ordine ordine : ordiniPerNumero.values()) {
            if (ordine.getStato() != StatoOrdine.PRONTO) {
                nonPronti.add(ordine);
            }
        }
        return List.copyOf(nonPronti);
    }

    @Override
    public Optional<Ordine> trovaPerNumero(int numero) {
        return Optional.ofNullable(ordiniPerNumero.get(numero));
    }
}
