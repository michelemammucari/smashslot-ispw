package it.uniroma2.smashslot.dao.demo;

import it.uniroma2.smashslot.dao.memoria.CatalogoDaoMemoria;
import it.uniroma2.smashslot.model.Aggiunta;
import it.uniroma2.smashslot.model.ProdottoBase;

import java.util.List;

public final class CatalogoDaoDemo extends CatalogoDaoMemoria {

    @Override
    protected List<ProdottoBase> caricaProdottiBase() {
        return List.of(
                new ProdottoBase("Smash Classic", 500, 10),
                new ProdottoBase("Smash Crispy", 1000, 10),
                new ProdottoBase("Smash Chicken", 700, 10)
        );
    }

    @Override
    protected List<Aggiunta> caricaAggiunte() {
        return List.of(
                new Aggiunta("Bacon", 100, 3),
                new Aggiunta("Cheddar", 100, 3),
                new Aggiunta("Cipolla", 200, 3),
                new Aggiunta("Jalapeño", 150, 1)
        );
    }
}
