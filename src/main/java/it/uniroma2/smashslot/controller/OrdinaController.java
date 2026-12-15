package it.uniroma2.smashslot.controller;

import it.uniroma2.smashslot.bean.ProdottoBean;
import it.uniroma2.smashslot.bean.SceltaProdottoBean;
import it.uniroma2.smashslot.dao.CatalogoDao;
import it.uniroma2.smashslot.dao.OrdineDao;
import it.uniroma2.smashslot.dao.UtenteDao;
import it.uniroma2.smashslot.dao.VoucherDao;
import it.uniroma2.smashslot.dao.factory.DaoFactory;
import it.uniroma2.smashslot.model.Aggiunta;
import it.uniroma2.smashslot.model.Cucina;
import it.uniroma2.smashslot.model.Ordine;
import it.uniroma2.smashslot.model.Prodotto;
import it.uniroma2.smashslot.model.ProdottoBase;
import it.uniroma2.smashslot.model.ProdottoConAggiunta;
import it.uniroma2.smashslot.model.Utente;
import it.uniroma2.smashslot.pagamento.ServizioPagamento;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

// Un'istanza per ogni ordine: è l'istanza del caso d'uso UC-1 (B14c-D3)
public final class OrdinaController {
    // dipendenze: condivise (Cucina) o sostituibili nei test
    private final Cucina cucina;
    private final ServizioPagamento servizioPagamento;
    private final Clock orologio;
    private final UtenteDao utenteDao;
    private final CatalogoDao catalogoDao;
    private final VoucherDao voucherDao;
    private final OrdineDao ordineDao;

    // stato di questa istanza di UC-1 (solo entity, mai bean)
    private Utente cliente;
    private List<ProdottoBase> prodottiBase;
    private List<Aggiunta> aggiunte;
    private final List<Prodotto> carrello = new ArrayList<>();
    private Ordine ordine;

    public OrdinaController(Cucina cucina, ServizioPagamento servizioPagamento, Clock orologio) {
        this(cucina, servizioPagamento, orologio,
                DaoFactory.getInstance().creaUtenteDao(),
                DaoFactory.getInstance().creaCatalogoDao(),
                DaoFactory.getInstance().creaVoucherDao(),
                DaoFactory.getInstance().creaOrdineDao());
    }

    // package-private: usato dai test per passare DAO "puliti" (B14c-D2)
    OrdinaController(Cucina cucina, ServizioPagamento servizioPagamento,
                     Clock orologio, UtenteDao utenteDao, CatalogoDao catalogoDao,
                     VoucherDao voucherDao, OrdineDao ordineDao) {
        this.cucina = richiesto(cucina, "Cucina mancante");
        this.servizioPagamento = richiesto(servizioPagamento, "Servizio pagamento mancante");
        this.orologio = richiesto(orologio, "Orologio mancante");
        this.utenteDao = richiesto(utenteDao, "UtenteDao mancante");
        this.catalogoDao = richiesto(catalogoDao, "CatalogoDao mancante");
        this.voucherDao = richiesto(voucherDao, "VoucherDao mancante");
        this.ordineDao = richiesto(ordineDao, "OrdineDao mancante");
    }

    // primo passo di UC-1: carica in memoria tutte le entity che serviranno
    public void avviaOrdine(String emailCliente) {
        if (cliente != null) {
            throw new IllegalStateException("Ordine già avviato");
        }
        if (emailCliente == null || emailCliente.isBlank()) {
            throw new IllegalArgumentException("Email cliente mancante");
        }
        Utente trovato = utenteDao.trovaPerEmail(emailCliente)
                .orElseThrow(() -> new IllegalArgumentException("Cliente non registrato"));
        prodottiBase = List.copyOf(catalogoDao.trovaProdottiBase());
        aggiunte = List.copyOf(catalogoDao.trovaAggiunte());
        cliente = trovato; // per ultimo: se il caricamento fallisce, l'ordine resta "non avviato"
    }

    public List<ProdottoBean> getProdottiBase() {
        verificaAvviato();
        return prodottiBase.stream()
                .map(this::aBean)
                .toList();
    }

    public List<ProdottoBean> getAggiunte() {
        verificaAvviato();
        // Aggiunta non è un Prodotto (non si ordina da sola): niente this::aBean
        return aggiunte.stream()
                .map(a -> new ProdottoBean(a.getNome(), a.getPrezzo(), a.getTempoPreparazione()))
                .toList();
    }

    public ProdottoBean componiProdotto(SceltaProdottoBean scelta) {
        verificaAvviato();
        if (ordine != null) {
            throw new IllegalStateException("Riepilogo già preparato");
        }
        if (scelta == null) {
            throw new IllegalArgumentException("Scelta mancante");
        }
        Prodotto prodotto = creaProdotto(scelta.getNomeProdottoBase(), scelta.getNomiAggiunte());
        carrello.add(prodotto);
        return aBean(prodotto);
    }

    public List<ProdottoBean> getCarrello() {
        verificaAvviato();
        return carrello.stream()
                .map(this::aBean)
                .toList();
    }

    private void verificaAvviato() {
        if (cliente == null) {
            throw new IllegalStateException("Ordine non avviato");
        }
    }

    // Decorator a runtime: ogni aggiunta avvolge il prodotto costruito finora
    private Prodotto creaProdotto(String nomeBase, List<String> nomiAggiunte) {
        Prodotto prodotto = trovaProdottoBase(nomeBase);
        for (String nome : nomiAggiunte) {
            prodotto = new ProdottoConAggiunta(prodotto, trovaAggiunta(nome));
        }
        return prodotto;
    }

    private ProdottoBase trovaProdottoBase(String nome) {
        return prodottiBase.stream()
                .filter(p -> p.getNome().equals(nome))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Prodotto non in catalogo: " + nome));
    }

    private Aggiunta trovaAggiunta(String nome) {
        return aggiunte.stream()
                .filter(a -> a.getNome().equals(nome))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Aggiunta non in catalogo: " + nome));
    }

    private ProdottoBean aBean(Prodotto prodotto) {
        return new ProdottoBean(prodotto.getNome(), prodotto.getPrezzo(), prodotto.getTempoPreparazione());
    }

    private static <T> T richiesto(T valore, String messaggio) {
        if (valore == null) {
            throw new IllegalArgumentException(messaggio);
        }
        return valore;
    }
}
