package it.uniroma2.smashslot.controller;

import it.uniroma2.smashslot.bean.OrdineCucinaBean;
import it.uniroma2.smashslot.dao.OrdineDao;
import it.uniroma2.smashslot.dao.factory.DaoFactory;
import it.uniroma2.smashslot.model.Cucina;
import it.uniroma2.smashslot.model.Ordine;
import it.uniroma2.smashslot.model.Prodotto;
import it.uniroma2.smashslot.observer.Osservatore;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Caso d'uso "Evadere ordine": il cuoco vede la coda e fa avanzare gli ordini.
public class EvadiOrdineController {
    private final Cucina cucina;
    private final OrdineDao ordineDao;

    public EvadiOrdineController(Cucina cucina) {
        this(cucina, DaoFactory.getInstance().creaOrdineDao());
    }

    // package-private: usato dai test per passare un DAO "pulito"
    EvadiOrdineController(Cucina cucina, OrdineDao ordineDao) {
        this.cucina = Objects.requireNonNull(cucina, "Cucina mancante");
        this.ordineDao = Objects.requireNonNull(ordineDao, "OrdineDao mancante");
    }

    // Gli ordini pagati e non ancora pronti tornano in coda
    public void ricaricaCoda() {
        List<Ordine> nonPronti = ordineDao.trovaNonPronti();
        cucina.ricarica(nonPronti);
    }

    private List<String> nomiProdotti(Ordine ordine) {
        List<String> nomi = new ArrayList<>();
        for (Prodotto prodotto : ordine.getProdotti()) {
            String nome = prodotto.getNome();
            nomi.add(nome);
        }
        return nomi;
    }

    private OrdineCucinaBean aBean(Ordine ordine) {
        int numero = ordine.getNumero();
        List<String> nomi = nomiProdotti(ordine);
        LocalTime orarioRitiro = ordine.getOrarioRitiro();
        String stato = ordine.getStato().name();
        return new OrdineCucinaBean(numero, nomi, orarioRitiro, stato);
    }

    public List<OrdineCucinaBean> getCoda() {
        List<OrdineCucinaBean> risultato = new ArrayList<>();
        List<Ordine> coda = cucina.getCoda();
        for (Ordine ordine : coda) {
            OrdineCucinaBean bean = aBean(ordine);
            risultato.add(bean);
        }
        return risultato;
    }

    // IN_CODA → IN_PREPARAZIONE → PRONTO
    public void avanza(int numero) {
        Ordine ordine = trovaInCoda(numero);
        cucina.avanza(ordine);
        ordineDao.aggiorna(ordine);
    }

    // cerco nella coda: Cucina riconosce solo i suoi oggetti
    private Ordine trovaInCoda(int numero) {
        List<Ordine> coda = cucina.getCoda();
        for (Ordine ordine : coda) {
            if (ordine.getNumero() == numero) {
                return ordine;
            }
        }
        throw new IllegalArgumentException("Ordine non in coda: " + numero);
    }

    public void aggiungiOsservatore(Osservatore osservatore) {
        cucina.aggiungiOsservatore(osservatore);
    }

    public void rimuoviOsservatore(Osservatore osservatore) {
        cucina.rimuoviOsservatore(osservatore);
    }
}
