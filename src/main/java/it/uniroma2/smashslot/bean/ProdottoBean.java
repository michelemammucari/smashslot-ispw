package it.uniroma2.smashslot.bean;

public final class ProdottoBean {
    private final String nome;
    private final int prezzoCentesimi;
    private final int tempoMinuti;

    public ProdottoBean(String nome, int prezzoCentesimi, int tempoMinuti) {
        this.nome = nome;
        this.prezzoCentesimi = prezzoCentesimi;
        this.tempoMinuti = tempoMinuti;
    }

    public String getNome() {
        return nome;
    }

    public int getPrezzoCentesimi() {
        return prezzoCentesimi;
    }

    public int getTempoMinuti() {
        return tempoMinuti;
    }
}
