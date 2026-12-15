package it.uniroma2.smashslot.bean;

import java.util.List;

public final class RigaOrdineBean {
    private final String nomeProdottoBase;
    private final List<String> nomiAggiunte;
    private final int prezzoCentesimi;
    private final int tempoMinuti;

    public RigaOrdineBean(String nomeProdotto, List<String> nomiAggiunte, int prezzoCentesimi, int tempoMinuti) {
        this.nomeProdottoBase = nomeProdotto;
        this.nomiAggiunte = List.copyOf(nomiAggiunte);
        this.prezzoCentesimi = prezzoCentesimi;
        this.tempoMinuti = tempoMinuti;
    }

    public String getNomeProdottoBase() {
        return nomeProdottoBase;
    }

    public List<String> getNomiAggiunte() {
        return nomiAggiunte;
    }

    public int getPrezzoCentesimi() {
        return prezzoCentesimi;
    }

    public int getTempoMinuti() {
        return tempoMinuti;
    }
}
