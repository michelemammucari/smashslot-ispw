package it.uniroma2.smashslot.model;

import java.time.LocalTime;
import java.util.List;

public class Ordine {
    private int numero;
    private LocalTime orarioRitiro;
    private StatoOrdine stato;
    private final List<Prodotto> prodotti;
    private Voucher voucher;
    private final Utente cliente;

    public Ordine(int numero, LocalTime orarioRitiro, StatoOrdine stato, List<Prodotto> prodotti, Voucher voucher, Utente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente mancante");
        }
        if (prodotti == null || prodotti.isEmpty()) {
            throw new IllegalArgumentException("Prodotti mancanti");
        }
        if (stato == null) {
            throw new IllegalArgumentException("Stato mancante");
        }
        if (numero < 0) {
            throw new IllegalArgumentException("Numero non valido: " + numero);
        }
        this.numero = numero;
        this.orarioRitiro = orarioRitiro;
        this.stato = stato;
        this.prodotti = List.copyOf(prodotti);
        this.voucher = voucher;
        this.cliente = cliente;
    }

    public Ordine(Utente cliente, List<Prodotto> prodotti) {
        this(0, null, StatoOrdine.DA_CONFERMARE, prodotti, null, cliente);
    }

    public int getNumero() {
        return numero;
    }

    public LocalTime getOrarioRitiro() {
        return orarioRitiro;
    }

    public StatoOrdine getStato() {
        return stato;
    }

    public List<Prodotto> getProdotti() {
        return prodotti;
    }

    public Voucher getVoucher() {
        return voucher;
    }

    public Utente getCliente() {
        return cliente;
    }

    public int getTotale() {
        int totale = 0;
        for (Prodotto prodotto : prodotti) {
            totale += prodotto.getPrezzo();
        }
        if (voucher != null) {
            totale -= voucher.getScontoCentesimi();
        }
        return Math.max(0, totale);
    }

    public void applicaVoucher(Voucher voucher) {
        if (voucher == null) {
            throw new IllegalArgumentException("Voucher mancante");
        }
        if (!voucher.isUtilizzabile()) {
            throw new IllegalArgumentException("Voucher non utilizzabile: " + voucher.getCodice());
        }
        if (stato != StatoOrdine.DA_CONFERMARE) {
            throw new IllegalStateException("Voucher non applicabile nello stato: " + stato);
        }
        if (this.voucher != null) {
            throw new IllegalStateException("Voucher già applicato: " + voucher.getCodice());
        }
        this.voucher = voucher;
    }

    // Transizioni del cuoco: IN_CODA → IN_PREPARAZIONE → PRONTO.
    // Da DA_CONFERMARE si esce solo con conferma(); PRONTO è finale.
    public void avanza() {
        switch (stato) {
            case IN_CODA -> stato = StatoOrdine.IN_PREPARAZIONE;
            case IN_PREPARAZIONE -> stato = StatoOrdine.PRONTO;
            default -> throw new IllegalStateException("Ordine non avanzabile: " + stato);
        }
    }

    public void conferma(int numero, LocalTime orarioRitiro) {
        if (numero <= 0) {
            throw new IllegalArgumentException("Numero non valido: " + numero);
        }
        if (orarioRitiro == null) {
            throw new IllegalArgumentException("Orario di ritiro mancante");
        }
        if (stato != StatoOrdine.DA_CONFERMARE) {
            throw new IllegalStateException("Ordine non confermabile: " + stato);
        }
        this.numero = numero;
        this.orarioRitiro = orarioRitiro;
        this.stato = StatoOrdine.IN_CODA;
    }

    public int getTempoPreparazione() {
        int tempoPreparazione = 0;
        for (Prodotto prodotto : prodotti) {
            tempoPreparazione += prodotto.getTempoPreparazione();
        }
        return tempoPreparazione;
    }
}
