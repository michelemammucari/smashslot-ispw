package it.uniroma2.smashslot.model;

import java.util.List;

public interface Prodotto {
    String getNomeBase();
    List<String> getNomiAggiunte();

    String getNome();
    int getPrezzo();
    int getTempoPreparazione();
}
