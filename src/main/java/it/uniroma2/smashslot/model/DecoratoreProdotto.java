package it.uniroma2.smashslot.model;

import java.util.List;

public abstract class DecoratoreProdotto implements Prodotto {
    private final Prodotto prodotto;

    protected DecoratoreProdotto(Prodotto prodotto) {
        if (prodotto == null) {
            throw new IllegalArgumentException("Prodotto da decorare mancante");
        }
        this.prodotto = prodotto;
    }

    @Override
    public String getNomeBase() {
        return this.prodotto.getNomeBase();
    }

    @Override
    public List<String> getNomiAggiunte() {
        return this.prodotto.getNomiAggiunte();
    }

    @Override
    public String getNome() {
        return this.prodotto.getNome();
    }

    @Override
    public int getPrezzo() {
        return this.prodotto.getPrezzo();
    }

    @Override
    public int getTempoPreparazione() {
        return this.prodotto.getTempoPreparazione();
    }
}
