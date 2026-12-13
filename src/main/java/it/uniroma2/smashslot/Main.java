package it.uniroma2.smashslot;

import it.uniroma2.smashslot.model.Aggiunta;
import it.uniroma2.smashslot.model.Ordine;
import it.uniroma2.smashslot.model.Prodotto;
import it.uniroma2.smashslot.model.ProdottoBase;
import it.uniroma2.smashslot.model.ProdottoConAggiunta;
import it.uniroma2.smashslot.model.Ruolo;
import it.uniroma2.smashslot.model.StatoOrdine;
import it.uniroma2.smashslot.model.Utente;
import it.uniroma2.smashslot.model.Voucher;
import it.uniroma2.smashslot.model.Cucina;
import it.uniroma2.smashslot.dao.CatalogoDao;
import it.uniroma2.smashslot.dao.OrdineDao;
import it.uniroma2.smashslot.dao.UtenteDao;
import it.uniroma2.smashslot.dao.VoucherDao;
import it.uniroma2.smashslot.dao.factory.DaoFactory;
import it.uniroma2.smashslot.bean.CredenzialiBean;
import it.uniroma2.smashslot.bean.UtenteBean;
import it.uniroma2.smashslot.controller.LoginController;
import it.uniroma2.smashslot.exception.CredenzialiNonValideException;

import java.time.LocalTime;
import java.util.List;

import java.util.logging.Logger;

public final class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    private Main() {
        // classe di avvio: non va istanziata
    }

    public static void main(String[] args) {
        Prodotto smash = new ProdottoBase("Smash Burger classic", 1000, 20);
        Aggiunta bacon = new Aggiunta("Bacon", 500, 5);
        Aggiunta cheddar = new Aggiunta("Cheddar", 200, 3);

        Prodotto conBacon = new ProdottoConAggiunta(smash, bacon);
        Prodotto completo = new ProdottoConAggiunta(conBacon, cheddar);

        Utente utente = new Utente("test@gmail.com", "1234", "Mike", Ruolo.CLIENTE);

        Voucher voucher = new Voucher("57", 500, false);
        LOGGER.info(() -> completo.getNome() + " | " + completo.getPrezzo() + " | " + completo.getTempoPreparazione());
        LOGGER.info(() -> String.valueOf(utente.verificaPassword("456")));
        LOGGER.info(() -> String.valueOf(utente.verificaPassword("1234")));

        LOGGER.info(() -> "nuovo → utilizzabile: " + voucher.isUtilizzabile());
        voucher.segnaUsato();

        // ---- Ordine: parte 1 ----
        List<Prodotto> carrello = List.of(smash, completo);

        Ordine senzaVoucher = new Ordine(utente, carrello);
        LOGGER.info(() -> "nuovo ordine → stato: " + senzaVoucher.getStato() + ", numero: " + senzaVoucher.getNumero());
        LOGGER.info(() -> "senza voucher → totale: " + senzaVoucher.getTotale() + " (atteso 2700)");

        Voucher sconto500 = new Voucher("SCONTO5", 500, true);
        Ordine conVoucher = new Ordine(10, LocalTime.of(18, 0), StatoOrdine.PRONTO, carrello, sconto500, utente);
        LOGGER.info(() -> "con voucher 500 → totale: " + conVoucher.getTotale() + " (atteso 2200)");

        Voucher sconto5000 = new Voucher("MEGA50", 5000, true);
        Ordine scontoEnorme = new Ordine(0, null, StatoOrdine.DA_CONFERMARE, carrello, sconto5000, utente);
        LOGGER.info(() -> "sconto > totale → totale: " + scontoEnorme.getTotale() + " (atteso 0)");

        // ---- Ordine: avanza() ----
        Ordine inCucina = new Ordine(1, LocalTime.of(18, 0), StatoOrdine.IN_CODA, carrello, null, utente);
        LOGGER.info(() -> "prima di avanza → stato: " + inCucina.getStato() + " (atteso IN_CODA)");

        inCucina.avanza();
        LOGGER.info(() -> "dopo 1° avanza → stato: " + inCucina.getStato() + " (atteso IN_PREPARAZIONE)");
        inCucina.avanza();
        LOGGER.info(() -> "dopo 2° avanza → stato: " + inCucina.getStato() + " (atteso PRONTO)");

        // ---- Ordine: parte 2, ciclo di vita completo ----
        Ordine ordine = new Ordine(utente, carrello);
        LOGGER.info(() -> "creato → stato: " + ordine.getStato() + " (atteso DA_CONFERMARE)");

        ordine.applicaVoucher(new Voucher("BENV5", 500, false));
        LOGGER.info(() -> "voucher applicato → totale: " + ordine.getTotale() + " (atteso 2200)");

        ordine.conferma(1, LocalTime.of(18, 30));
        LOGGER.info(() -> "confermato → stato: " + ordine.getStato() + ", numero: " + ordine.getNumero()
                + ", ritiro: " + ordine.getOrarioRitiro() + " (atteso IN_CODA, 1, 18:30)");

        ordine.avanza();
        LOGGER.info(() -> "1° avanza → stato: " + ordine.getStato() + " (atteso IN_PREPARAZIONE)");

        ordine.avanza();
        LOGGER.info(() -> "2° avanza → stato: " + ordine.getStato() + " (atteso PRONTO)");

        // ---- Ordine: casi d'errore (devono TUTTI lanciare un'eccezione) ----
        provaErrore("avanza su PRONTO", ordine::avanza);
        provaErrore("conferma due volte", () -> ordine.conferma(2, LocalTime.of(19, 0)));
        provaErrore("voucher dopo conferma", () -> ordine.applicaVoucher(new Voucher("ALTRO", 100, false)));

        Ordine nuovo = new Ordine(utente, carrello);
        provaErrore("avanza su DA_CONFERMARE", nuovo::avanza);
        provaErrore("conferma con numero 0", () -> nuovo.conferma(0, LocalTime.of(18, 30)));
        provaErrore("conferma senza orario", () -> nuovo.conferma(1, null));
        provaErrore("voucher null", () -> nuovo.applicaVoucher(null));
        provaErrore("voucher già usato", () -> nuovo.applicaVoucher(sconto500));

        nuovo.applicaVoucher(new Voucher("PRIMO", 200, false));
        provaErrore("secondo voucher", () -> nuovo.applicaVoucher(new Voucher("SECONDO", 300, false)));
        provaCucina(utente);
        provaPersistenza();
        provaLogin();
    }

    private static void provaErrore(String descrizione, Runnable azione) {
        try {
            azione.run();
            LOGGER.warning(() -> "NESSUNA eccezione, c'è un bug: " + descrizione);
        } catch (IllegalArgumentException | IllegalStateException e) {
            LOGGER.info(() -> descrizione + " → " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    // ---- Cucina: calcolo orari (FR-2, FR-4), coda FIFO e Observer (FR-3) ----
    private static void provaCucina(Utente cliente) {
        Cucina cucina = new Cucina(60);
        cucina.aggiungiOsservatore(() -> LOGGER.info(() -> "notifica → ordini in coda: " + cucina.getCoda().size()));

        // A = 8 min, B = 8 + 2 = 10 min: confermati e messi in coda
        Ordine ordineA = new Ordine(cliente, List.of(new ProdottoBase("Smash", 900, 8)));
        Ordine ordineB = new Ordine(cliente, List.of(
                new ProdottoConAggiunta(new ProdottoBase("Smash", 900, 8), new Aggiunta("Bacon", 150, 2))));
        ordineA.conferma(1, LocalTime.of(18, 30));
        cucina.accoda(ordineA);
        ordineB.conferma(2, LocalTime.of(18, 40));
        cucina.accoda(ordineB);

        // nuovo ordine = 8 + 2 + 1 = 11 min, non ancora confermato
        Ordine nuovoOrdine = new Ordine(cliente, List.of(new ProdottoConAggiunta(
                new ProdottoConAggiunta(new ProdottoBase("Smash", 900, 8), new Aggiunta("Bacon", 150, 2)),
                new Aggiunta("Cheddar", 100, 1))));
        LocalTime adesso = LocalTime.of(18, 0, 37);

        LOGGER.info(() -> "primo orario → " + cucina.calcolaPrimoOrarioDisponibile(nuovoOrdine, adesso)
                + " (atteso 18:29)");
        LOGGER.info(() -> "orari selezionabili → " + cucina.calcolaOrariSelezionabili(nuovoOrdine, adesso)
                + " (attesi 7, da 18:29 a 19:29)");

        // FR-4: bordi della finestra [primo, primo + 60]
        LOGGER.info(() -> "18:28 valido? " + cucina.isOrarioValido(LocalTime.of(18, 28), nuovoOrdine, adesso)
                + " (atteso false)");
        LOGGER.info(() -> "18:29 valido? " + cucina.isOrarioValido(LocalTime.of(18, 29), nuovoOrdine, adesso)
                + " (atteso true)");
        LOGGER.info(() -> "19:29 valido? " + cucina.isOrarioValido(LocalTime.of(19, 29), nuovoOrdine, adesso)
                + " (atteso true)");
        LOGGER.info(() -> "19:30 valido? " + cucina.isOrarioValido(LocalTime.of(19, 30), nuovoOrdine, adesso)
                + " (atteso false)");

        // casi d'errore (devono TUTTI lanciare un'eccezione)
        provaErrore("avanza su B, che non è il primo", () -> cucina.avanza(ordineB));
        provaErrore("accoda A due volte", () -> cucina.accoda(ordineA));
        provaErrore("accoda ordine non confermato", () -> cucina.accoda(nuovoOrdine));
        provaErrore("accoda null", () -> cucina.accoda(null));

        // il cuoco lavora A: IN_CODA → IN_PREPARAZIONE → PRONTO (esce dalla coda)
        cucina.avanza(ordineA);
        LOGGER.info(() -> "1° avanza A → stato: " + ordineA.getStato() + ", in coda: " + cucina.getCoda().size()
                + " (atteso IN_PREPARAZIONE, 2)");
        cucina.avanza(ordineA);
        LOGGER.info(() -> "2° avanza A → stato: " + ordineA.getStato() + ", in coda: " + cucina.getCoda().size()
                + " (atteso PRONTO, 1)");

        LOGGER.info(() -> "primo orario dopo l'uscita di A → "
                + cucina.calcolaPrimoOrarioDisponibile(nuovoOrdine, adesso) + " (atteso 18:21)");
    }

    // ---- Persistenza: DaoFactory Singleton e DAO Demo condivisi (B13c) ----
    private static void provaPersistenza() {
        DaoFactory factory = DaoFactory.getInstance();
        LOGGER.info(() -> "factory → " + factory.getClass().getSimpleName() + ", stessa istanza: "
                + (factory == DaoFactory.getInstance()) + " (atteso DemoDaoFactory, true)");

        OrdineDao ordineDao = factory.creaOrdineDao();
        LOGGER.info(() -> "OrdineDao non null e sempre lo stesso: "
                + (ordineDao != null && ordineDao == factory.creaOrdineDao()) + " (atteso true)");

        // utenti e catalogo del seed
        UtenteDao utenteDao = factory.creaUtenteDao();
        LOGGER.info(() -> "mike presente: " + utenteDao.trovaPerEmail("mike@example.com").isPresent()
                + ", email inventata presente: " + utenteDao.trovaPerEmail("nessuno@example.com").isPresent()
                + " (atteso true, false)");

        CatalogoDao catalogoDao = factory.creaCatalogoDao();
        LOGGER.info(() -> "catalogo → " + catalogoDao.trovaProdottiBase().size() + " burger, "
                + catalogoDao.trovaAggiunte().size() + " aggiunte (atteso 3, 4)");

        // ordine salvato con un DAO e ritrovato con il DAO richiesto di nuovo alla factory
        Utente mike = utenteDao.trovaPerEmail("mike@example.com").orElseThrow();
        Ordine ordine = new Ordine(mike, List.of(catalogoDao.trovaProdottiBase().get(0)));
        int numero = ordineDao.prossimoNumero();
        ordine.conferma(numero, LocalTime.of(19, 0));
        ordineDao.salva(ordine);

        OrdineDao stessoDao = DaoFactory.getInstance().creaOrdineDao();
        LOGGER.info(() -> "numero assegnato: " + numero + ", prossimo: " + stessoDao.prossimoNumero()
                + " (atteso 1, 2)");
        LOGGER.info(() -> "ordine " + numero + " trovato: " + stessoDao.trovaPerNumero(numero).isPresent()
                + ", ordine 99 trovato: " + stessoDao.trovaPerNumero(99).isPresent() + " (atteso true, false)");

        // voucher: segnato come usato, salvato e riletto
        VoucherDao voucherDao = factory.creaVoucherDao();
        Voucher benvenuto = voucherDao.trovaPerCodice("BENVENUTO5").orElseThrow();
        benvenuto.segnaUsato();
        voucherDao.aggiorna(benvenuto);
        LOGGER.info(() -> "BENVENUTO5 riletto → usato: "
                + DaoFactory.getInstance().creaVoucherDao().trovaPerCodice("BENVENUTO5").orElseThrow().isUsato()
                + " (atteso true)");

        // casi d'errore (devono TUTTI lanciare un'eccezione)
        provaErrore("salva lo stesso ordine due volte", () -> stessoDao.salva(ordine));
        provaErrore("aggiorna voucher inesistente", () -> voucherDao.aggiorna(new Voucher("FANTASMA", 100, false)));
    }

    // ---- Login: LoginController con UtenteDao dalla factory (B13d) ----
    private static void provaLogin() {
        LoginController loginController = new LoginController();

        // login riusciti: dati presi dal model, ruolo come String
        provaLoginRiuscito(loginController, new CredenzialiBean("mike@example.com", "1234"),
                "mike@example.com, mike, CLIENTE");
        provaLoginRiuscito(loginController, new CredenzialiBean(" test@example.com ", "5678"),
                "test@example.com, test, CUOCO");

        // login falliti: stessa eccezione checked e stesso messaggio (B13d-D3)
        provaLoginFallito("password errata", loginController, new CredenzialiBean("mike@example.com", "0000"));
        provaLoginFallito("email inesistente", loginController, new CredenzialiBean("nessuno@example.com", "1234"));
        provaLoginFallito("accedi con null (atteso IAE)", loginController, null);

        // validazione sintattica del bean (devono TUTTI lanciare IAE)
        provaErrore("bean con email vuota", () -> new CredenzialiBean("", "1234"));
        provaErrore("bean con email senza @", () -> new CredenzialiBean("mikeexample.com", "1234"));
        provaErrore("bean con password di soli spazi", () -> new CredenzialiBean("mike@example.com", "   "));
    }

    private static void provaLoginRiuscito(LoginController controller, CredenzialiBean credenziali, String atteso) {
        try {
            UtenteBean utente = controller.accedi(credenziali);
            LOGGER.info(() -> "login riuscito → " + utente.getEmail() + ", " + utente.getNome() + ", "
                    + utente.getRuolo() + " (atteso " + atteso + ")");
        } catch (CredenzialiNonValideException e) {
            LOGGER.warning(() -> "login RIFIUTATO, c'è un bug: " + credenziali.getEmail() + " → " + e.getMessage());
        }
    }

    private static void provaLoginFallito(String descrizione, LoginController controller,
                                          CredenzialiBean credenziali) {
        try {
            controller.accedi(credenziali);
            LOGGER.warning(() -> "NESSUNA eccezione, c'è un bug: " + descrizione);
        } catch (CredenzialiNonValideException | IllegalArgumentException e) {
            LOGGER.info(() -> descrizione + " → " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
