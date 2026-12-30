package it.uniroma2.smashslot.controller;

import it.uniroma2.smashslot.bean.OrdineBean;
import it.uniroma2.smashslot.bean.ProdottoBean;
import it.uniroma2.smashslot.bean.RicevutaBean;
import it.uniroma2.smashslot.bean.RiepilogoBean;
import it.uniroma2.smashslot.bean.SceltaProdottoBean;
import it.uniroma2.smashslot.dao.CatalogoDao;
import it.uniroma2.smashslot.dao.OrdineDao;
import it.uniroma2.smashslot.dao.UtenteDao;
import it.uniroma2.smashslot.dao.VoucherDao;
import it.uniroma2.smashslot.dao.factory.DaoFactory;
import it.uniroma2.smashslot.exception.OrarioRitiroNonValidoException;
import it.uniroma2.smashslot.exception.PagamentoRifiutatoException;
import it.uniroma2.smashslot.exception.VoucherNonValidoException;
import it.uniroma2.smashslot.model.Aggiunta;
import it.uniroma2.smashslot.model.Cucina;
import it.uniroma2.smashslot.model.Ordine;
import it.uniroma2.smashslot.model.Prodotto;
import it.uniroma2.smashslot.model.ProdottoBase;
import it.uniroma2.smashslot.model.ProdottoConAggiunta;
import it.uniroma2.smashslot.model.Ruolo;
import it.uniroma2.smashslot.model.StatoOrdine;
import it.uniroma2.smashslot.model.Utente;
import it.uniroma2.smashslot.model.Voucher;
import it.uniroma2.smashslot.observer.Osservatore;
import it.uniroma2.smashslot.pagamento.ServizioPagamento;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Un'istanza per ogni ordine: è l'istanza del caso d'uso UC-1
public final class OrdinaController {
    // dipendenze: condivise (Cucina) o sostituibili nei test
    private final Cucina cucina;
    private final ServizioPagamento servizioPagamento;
    private final Clock orologio;
    private final UtenteDao utenteDao;
    private final CatalogoDao catalogoDao;
    private final VoucherDao voucherDao;
    private final OrdineDao ordineDao;

    private Utente cliente;
    private List<ProdottoBase> prodottiBase;
    private List<Aggiunta> aggiunte;
    private final List<Prodotto> carrello = new ArrayList<>();
    private Ordine ordine;
    private Instant istanteRiepilogo;   // quando ho calcolato gli ultimi orari

    // dopo questi minuti gli orari proposti vanno ricalcolati
    private static final int LIMITAZIONE_MINUTI = 5;

    public OrdinaController(Cucina cucina, ServizioPagamento servizioPagamento, Clock orologio) {
        this(cucina, servizioPagamento, orologio,
                DaoFactory.getInstance().creaUtenteDao(),
                DaoFactory.getInstance().creaCatalogoDao(),
                DaoFactory.getInstance().creaVoucherDao(),
                DaoFactory.getInstance().creaOrdineDao());
    }

    // package-private: usato dai test per passare DAO "puliti"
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

    // Carica in memoria tutte le entity che serviranno
    public void avviaOrdine(String emailCliente) {
        if (cliente != null) {
            throw new IllegalStateException("Ordine già avviato");
        }
        if (emailCliente == null || emailCliente.isBlank()) {
            throw new IllegalArgumentException("Email cliente mancante");
        }
        Optional<Utente> risultato = utenteDao.trovaPerEmail(emailCliente);
        if (risultato.isEmpty()) {
            throw new IllegalArgumentException("Cliente non registrato");
        }
        Utente trovato = risultato.get();
        if (trovato.getRuolo() != Ruolo.CLIENTE) {
            throw new IllegalArgumentException("Solo un cliente può ordinare");
        }
        prodottiBase = List.copyOf(catalogoDao.trovaProdottiBase());
        aggiunte = List.copyOf(catalogoDao.trovaAggiunte());
        cliente = trovato; // per ultimo: se il caricamento fallisce, l'ordine resta "non avviato"
    }

    public List<ProdottoBean> getProdottiBase() {
        verificaAvviato();
        List<ProdottoBean> risultato = new ArrayList<>();
        for (ProdottoBase prodotto : prodottiBase) {
            ProdottoBean bean = aBean(prodotto);
            risultato.add(bean);
        }
        return risultato;
    }

    public List<ProdottoBean> getAggiunte() {
        verificaAvviato();
        // Aggiunta non è un Prodotto (non si ordina da sola)
        List<ProdottoBean> risultato = new ArrayList<>();
        for (Aggiunta aggiunta : aggiunte) {
            String nome = aggiunta.getNome();
            int prezzo = aggiunta.getPrezzo();
            int minuti = aggiunta.getTempoPreparazione();
            ProdottoBean bean = new ProdottoBean(nome, prezzo, minuti);
            risultato.add(bean);
        }
        return risultato;
    }

    public ProdottoBean componiProdotto(SceltaProdottoBean scelta) {
        verificaAvviato();
        if (ordine != null) {
            throw new IllegalStateException("Riepilogo già preparato");
        }
        if (scelta == null) {
            throw new IllegalArgumentException("Scelta mancante");
        }
        String nomeBase = scelta.getNomeProdottoBase();
        List<String> nomiAggiunte = scelta.getNomiAggiunte();
        Prodotto prodotto = creaProdotto(nomeBase, nomiAggiunte);
        carrello.add(prodotto);
        return aBean(prodotto);
    }

    public List<ProdottoBean> getCarrello() {
        verificaAvviato();
        List<ProdottoBean> risultato = new ArrayList<>();
        for (Prodotto prodotto : carrello) {
            ProdottoBean bean = aBean(prodotto);
            risultato.add(bean);
        }
        return risultato;
    }

    // si può richiamare per avere orari aggiornati; l'Ordine si crea una volta sola
    public RiepilogoBean preparaRiepilogo() {
        verificaAvviato();
        if (carrello.isEmpty()) {
            throw new IllegalStateException("Carrello vuoto");
        }
        if (ordine == null) {
            ordine = new Ordine(cliente, carrello);
        } else if (ordine.getStato() != StatoOrdine.DA_CONFERMARE) {
            throw new IllegalStateException("Ordine già confermato");
        }
        return creaRiepilogo();
    }

    public RiepilogoBean applicaVoucher(OrdineBean dati) throws VoucherNonValidoException {
        verificaDaConfermare();
        if (dati == null) {
            throw new IllegalArgumentException("Dati dell'ordine mancanti");
        }
        String codice = dati.getCodiceVoucher();
        if (codice == null) {
            throw new VoucherNonValidoException("Inserisci un codice");
        }
        if (ordine.getVoucher() != null) {
            throw new VoucherNonValidoException("Voucher già applicato");
        }
        // il codice lo scrive l'utente
        Optional<Voucher> risultato = voucherDao.trovaPerCodice(codice);
        if (risultato.isEmpty()) {
            throw new VoucherNonValidoException("Voucher inesistente");
        }
        Voucher voucher = risultato.get();
        if (!voucher.isUtilizzabile()) {
            throw new VoucherNonValidoException("Voucher già utilizzato");
        }
        ordine.applicaVoucher(voucher);
        return creaRiepilogo();
    }

    public int getMinutiValiditaRiepilogo() {
        return LIMITAZIONE_MINUTI;
    }

    // vero se sono passati 5 minuti dagli ultimi orari calcolati
    public boolean isRiepilogoScaduto() {
        verificaDaConfermare();
        Instant scadenza = istanteRiepilogo.plus(LIMITAZIONE_MINUTI, ChronoUnit.MINUTES);
        Instant adesso = orologio.instant();
        return !adesso.isBefore(scadenza);
    }

    // verificare -> pagare -> modificare
    public RicevutaBean confermaOrdine(OrdineBean dati)
            throws OrarioRitiroNonValidoException, VoucherNonValidoException, PagamentoRifiutatoException {
        // verifiche: nessuna entity viene modificata
        verificaDaConfermare();
        if (dati == null) {
            throw new IllegalArgumentException("Dati dell'ordine mancanti");
        }
        LocalTime orario = dati.getOrarioScelto();
        if (orario == null) {
            throw new OrarioRitiroNonValidoException("Scegli un orario di ritiro");
        }
        LocalTime adesso = LocalTime.now(orologio);
        boolean orarioValido = cucina.isOrarioValido(orario, ordine, adesso);
        if (!orarioValido) {
            throw new OrarioRitiroNonValidoException("Orario non più disponibile");
        }
        Voucher voucher = ordine.getVoucher();
        if (voucher != null && !voucher.isUtilizzabile()) {
            // la GUI fa ricominciare l'ordine
            throw new VoucherNonValidoException("Voucher non più valido");
        }

        // il numero lo chiedo prima di pagare: se il database non risponde, non ho ancora addebitato niente
        int numero = ordineDao.prossimoNumero();

        // pagamento: solo se c'è qualcosa da addebitare
        int totale = ordine.getTotale();
        if (totale > 0) {
            servizioPagamento.addebita(totale);
        }

        // modifiche: solo dopo il pagamento
        ordine.conferma(numero, orario);
        if (voucher != null) {
            voucher.segnaUsato();
            voucherDao.aggiorna(voucher);
        }
        ordineDao.salva(ordine);
        cucina.accoda(ordine);
        return aRicevuta();
    }

    public RicevutaBean leggiRicevuta() {
        if (ordine == null || ordine.getStato() == StatoOrdine.DA_CONFERMARE) {
            throw new IllegalStateException("Ordine non ancora confermato");
        }
        return aRicevuta();
    }

    private void verificaAvviato() {
        if (cliente == null) {
            throw new IllegalStateException("Ordine non avviato");
        }
    }

    private void verificaDaConfermare() {
        verificaAvviato();
        if (ordine == null) {
            throw new IllegalStateException("Riepilogo non preparato");
        }
        if (ordine.getStato() != StatoOrdine.DA_CONFERMARE) {
            throw new IllegalStateException("Ordine già confermato");
        }
    }

    private Prodotto creaProdotto(String nomeBase, List<String> nomiAggiunte) {
        Prodotto prodotto = trovaProdottoBase(nomeBase);
        for (String nome : nomiAggiunte) {
            Aggiunta aggiunta = trovaAggiunta(nome);
            prodotto = new ProdottoConAggiunta(prodotto, aggiunta); // Decorator: avvolge il panino di prima
        }
        return prodotto;
    }

    private ProdottoBase trovaProdottoBase(String nome) {
        for (ProdottoBase prodotto : prodottiBase) {
            if (prodotto.getNome().equals(nome)) {
                return prodotto;
            }
        }
        throw new IllegalArgumentException("Prodotto non in catalogo: " + nome);
    }

    private Aggiunta trovaAggiunta(String nome) {
        for (Aggiunta aggiunta : aggiunte) {
            if (aggiunta.getNome().equals(nome)) {
                return aggiunta;
            }
        }
        throw new IllegalArgumentException("Aggiunta non in catalogo: " + nome);
    }

    private ProdottoBean aBean(Prodotto prodotto) {
        String nome = prodotto.getNome();
        int prezzo = prodotto.getPrezzo();
        int minuti = prodotto.getTempoPreparazione();
        return new ProdottoBean(nome, prezzo, minuti);
    }

    private RiepilogoBean creaRiepilogo() {
        // Orari
        LocalTime adesso = LocalTime.now(orologio);
        List<LocalTime> orari = cucina.calcolaOrariSelezionabili(ordine, adesso);
        LocalTime orarioProposto = orari.get(0);
        istanteRiepilogo = orologio.instant();

        // Sconto: resta 0 se non c'è un voucher
        int sconto = 0;
        Voucher voucher = ordine.getVoucher();
        if (voucher != null) {
            sconto = voucher.getScontoCentesimi();
        }

        int totale = ordine.getTotale();
        return new RiepilogoBean(totale, sconto, orarioProposto, orari);
    }

    private RicevutaBean aRicevuta() {
        int numero = ordine.getNumero();
        LocalTime orarioRitiro = ordine.getOrarioRitiro();
        int totale = ordine.getTotale();
        String stato = ordine.getStato().name();
        return new RicevutaBean(numero, orarioRitiro, totale, stato);
    }

    private static <T> T richiesto(T valore, String messaggio) {
        if (valore == null) {
            throw new IllegalArgumentException(messaggio);
        }
        return valore;
    }

    // la schermata del cliente osserva la cucina per sapere quando l'ordine è pronto
    public void aggiungiOsservatore(Osservatore osservatore) {
        cucina.aggiungiOsservatore(osservatore);
    }

    public void rimuoviOsservatore(Osservatore osservatore) {
        cucina.rimuoviOsservatore(osservatore);
    }
}
