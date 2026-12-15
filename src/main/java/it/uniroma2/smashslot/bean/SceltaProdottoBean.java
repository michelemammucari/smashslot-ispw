package it.uniroma2.smashslot.bean;

import java.util.List;

public final class SceltaProdottoBean {
    private final String nomeProdottoBase;
    private final List<String> nomiAggiunte;

    public SceltaProdottoBean(String nomeProdottoBase, List<String> nomiAggiunte) {
        if (nomeProdottoBase == null || nomeProdottoBase.isBlank()) {
            throw new IllegalArgumentException("Prodotto mancante");
        }
        this.nomeProdottoBase = nomeProdottoBase;
        this.nomiAggiunte = List.copyOf(nomiAggiunte); // null → NPE da List.copyO
    }

    public String getNomeProdottoBase() {
        return nomeProdottoBase;
    }

    public List<String> getNomiAggiunte() {
        return nomiAggiunte;
    }
}
