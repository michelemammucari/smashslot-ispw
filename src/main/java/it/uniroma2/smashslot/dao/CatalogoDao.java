package it.uniroma2.smashslot.dao;

import it.uniroma2.smashslot.model.Aggiunta;
import it.uniroma2.smashslot.model.ProdottoBase;

import java.util.List;

public interface CatalogoDao {
    List<ProdottoBase> trovaProdottiBase();

    List<Aggiunta> trovaAggiunte();
}
