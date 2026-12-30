package it.uniroma2.smashslot.model;

import java.util.List;

public class ProdottoBase implements Prodotto {
    private final String nome;
    private final int prezzo;
    private final int tempoPreparazione;

    public ProdottoBase(String nome, int prezzo, int tempoPreparazione) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome mancante");
        }
        if (prezzo < 0) {
            throw new IllegalArgumentException("Prezzo non valido: " + prezzo);
        }
        if (tempoPreparazione < 0) {
            throw new IllegalArgumentException("Tempo di preparazione non valido: " + tempoPreparazione);
        }
        this.nome = nome;
        this.prezzo = prezzo;
        this.tempoPreparazione = tempoPreparazione;
    }

    @Override
    public String getNomeBase() {
        return nome;
    }

    // un panino base non ha aggiunte
    @Override
    public List<String> getNomiAggiunte() {
        return List.of();
    }

    // Il nome completo è quello del panino base
    @Override
    public String getNome() {
        return getNomeBase();
    }

    @Override
    public int getPrezzo() {
        return prezzo;
    }

    @Override
    public int getTempoPreparazione() {
        return tempoPreparazione;
    }
}
