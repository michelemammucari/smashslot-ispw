package it.uniroma2.smashslot.model;

import java.util.ArrayList;
import java.util.List;

public class ProdottoConAggiunta extends DecoratoreProdotto {
    private final Aggiunta aggiunta;

    public ProdottoConAggiunta(Prodotto prodotto, Aggiunta aggiunta) {
        super(prodotto);
        if (aggiunta == null) {
            throw new IllegalArgumentException("Aggiunta mancante");
        }
        this.aggiunta = aggiunta;
    }

    @Override
    public String getNome() {
        String nome = super.getNome();
        String aggiuntaNome = this.aggiunta.getNome();

        return nome + " + " + aggiuntaNome;
    }

    @Override
    public int getPrezzo() {
        int prezzo = super.getPrezzo();
        int aggiuntaPrezzo = this.aggiunta.getPrezzo();

        return prezzo + aggiuntaPrezzo;
    }

    @Override
    public int getTempoPreparazione() {
        int tempoPreparazione = super.getTempoPreparazione();
        int aggiuntaTempo = this.aggiunta.getTempoPreparazione();

        return tempoPreparazione + aggiuntaTempo;
    }

    // Tutte le aggiunte selezionate, esempio: Smash Crispy con doppio Bacon
    // [Bacon,Bacon] dopo la chiamata del metodo
    @Override
    public List<String> getNomiAggiunte() {
        List<String> nomiPrecedenti = super.getNomiAggiunte();
        String aggiuntaNome = this.aggiunta.getNome();

        List<String> nomi = new ArrayList<>(nomiPrecedenti);
        nomi.add(aggiuntaNome);
        return nomi;
    }
}
