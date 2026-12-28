package it.uniroma2.smashslot.dao.memoria;

import it.uniroma2.smashslot.dao.CatalogoDao;
import it.uniroma2.smashslot.model.Aggiunta;
import it.uniroma2.smashslot.model.ProdottoBase;

import java.util.List;

public abstract class CatalogoDaoMemoria implements CatalogoDao {
    private List<ProdottoBase> prodottiBase;   // null = non ancora letti
    private List<Aggiunta> aggiunte;           // null = non ancora lette

    @Override
    public List<ProdottoBase> trovaProdottiBase() {
        if (prodottiBase == null) {
            prodottiBase = List.copyOf(caricaProdottiBase());
        }
        return prodottiBase;
    }

    @Override
    public List<Aggiunta> trovaAggiunte() {
        if (aggiunte == null) {
            aggiunte = List.copyOf(caricaAggiunte());
        }
        return aggiunte;
    }

    // Li riempie ogni tipo di persistenza
    protected abstract List<ProdottoBase> caricaProdottiBase();

    protected abstract List<Aggiunta> caricaAggiunte();
}
