package it.uniroma2.smashslot.dao.memoria;

import it.uniroma2.smashslot.dao.OrdineDao;
import it.uniroma2.smashslot.model.Ordine;
import it.uniroma2.smashslot.model.StatoOrdine;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

// Parte comune a tutti i DAO degli ordini: i controlli e gli ordini già letti
public abstract class OrdineDaoMemoria implements OrdineDao {
    // TreeMap: li tiene in ordine di numero, cioè di arrivo
    private final Map<Integer, Ordine> ordini = new TreeMap<>();

    @Override
    public int prossimoNumero() {
        int massimo = ultimoNumeroSalvato();
        for (int numero : ordini.keySet()) {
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
        int numero = ordine.getNumero();
        if (numero == 0) {
            throw new IllegalStateException("Ordine non confermato: numero 0");
        }
        Optional<Ordine> esistente = trovaPerNumero(numero);
        if (esistente.isPresent()) {
            throw new IllegalStateException("Ordine già presente: " + numero);
        }
        // Se fallisce la persistenza, la memoria resta com'era
        inserisci(ordine);
        ordini.put(numero, ordine);
    }

    @Override
    public void aggiorna(Ordine ordine) {
        if (ordine == null) {
            throw new IllegalArgumentException("Ordine mancante");
        }
        int numero = ordine.getNumero();
        Optional<Ordine> esistente = trovaPerNumero(numero);
        if (esistente.isEmpty()) {
            throw new IllegalStateException("Ordine inesistente: " + numero);
        }
        modifica(ordine);
        ordini.put(numero, ordine);
    }

    @Override
    public List<Ordine> trovaNonPronti() {
        // Porto in memoria quelli che mancano
        for (int numero : caricaNumeriNonPronti()) {
            trovaPerNumero(numero);
        }
        // Scelgo guardando lo stato in memoria, che è il più aggiornato
        List<Ordine> nonPronti = new ArrayList<>();
        for (Ordine ordine : ordini.values()) {
            if (ordine.getStato() != StatoOrdine.PRONTO) {
                nonPronti.add(ordine);
            }
        }
        return List.copyOf(nonPronti);
    }

    @Override
    public Optional<Ordine> trovaPerNumero(int numero) {
        // già letto: restituisco lo stesso oggetto, non una copia
        Ordine giaLetto = ordini.get(numero);
        if (giaLetto != null) {
            return Optional.of(giaLetto);
        }
        Optional<Ordine> caricato = carica(numero);
        if (caricato.isPresent()) {
            ordini.put(numero, caricato.get());
        }
        return caricato;
    }

    // Li riempie ogni tipo di persistenza
    protected abstract int ultimoNumeroSalvato();   // 0 se non c'è nessun ordine

    protected abstract Optional<Ordine> carica(int numero);

    protected abstract List<Integer> caricaNumeriNonPronti();

    protected abstract void inserisci(Ordine ordine);

    protected abstract void modifica(Ordine ordine);
}
