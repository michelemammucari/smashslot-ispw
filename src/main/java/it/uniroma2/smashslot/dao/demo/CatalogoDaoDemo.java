package it.uniroma2.smashslot.dao.demo;

import it.uniroma2.smashslot.dao.CatalogoDao;
import it.uniroma2.smashslot.model.Aggiunta;
import it.uniroma2.smashslot.model.ProdottoBase;

import java.util.List;

public class CatalogoDaoDemo implements CatalogoDao {
    private final List<ProdottoBase> prodottiBase;
    private final List<Aggiunta> aggiunte;

    public CatalogoDaoDemo() {
        this.prodottiBase = List.of(
                new ProdottoBase("Smash Classic", 500, 10),
                new ProdottoBase("Smash Crispy", 1000, 10),
                new ProdottoBase("Smash Chicken", 700, 10)
        );
        this.aggiunte = List.of(
                new Aggiunta("Bacon", 100, 3),
                new Aggiunta("Cheddar", 100, 3),
                new Aggiunta("Cipolla", 200, 3),
                new Aggiunta("Jalapeño", 150, 1)
        );
    }

    @Override
    public List<ProdottoBase> trovaProdottiBase() {
        return prodottiBase;
    }

    @Override
    public List<Aggiunta> trovaAggiunte() {
        return aggiunte;
    }
}
