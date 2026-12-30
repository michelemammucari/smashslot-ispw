package it.uniroma2.smashslot.controller;

import it.uniroma2.smashslot.bean.OrdineBean;
import it.uniroma2.smashslot.bean.RicevutaBean;
import it.uniroma2.smashslot.bean.RiepilogoBean;
import it.uniroma2.smashslot.bean.SceltaProdottoBean;
import it.uniroma2.smashslot.dao.OrdineDao;
import it.uniroma2.smashslot.dao.VoucherDao;
import it.uniroma2.smashslot.dao.demo.CatalogoDaoDemo;
import it.uniroma2.smashslot.dao.demo.OrdineDaoDemo;
import it.uniroma2.smashslot.dao.demo.UtenteDaoDemo;
import it.uniroma2.smashslot.dao.demo.VoucherDaoDemo;
import it.uniroma2.smashslot.dao.memoria.OrdineDaoMemoria;
import it.uniroma2.smashslot.exception.OrarioRitiroNonValidoException;
import it.uniroma2.smashslot.exception.PagamentoRifiutatoException;
import it.uniroma2.smashslot.exception.PersistenzaException;
import it.uniroma2.smashslot.exception.VoucherNonValidoException;
import it.uniroma2.smashslot.model.Cucina;
import it.uniroma2.smashslot.model.Ordine;
import it.uniroma2.smashslot.model.Voucher;
import it.uniroma2.smashslot.pagamento.ServizioPagamento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Responsabile: Michele Mammucari
class OrdinaControllerTest {
    // utenti e voucher che esistono già nei dati demo
    private static final String CLIENTE = "mike@example.com";
    private static final String CUOCO = "test@example.com";
    private static final String VOUCHER_VALIDO = "BENVENUTO5";     // 5 euro di sconto, mai usato
    private static final String VOUCHER_USATO = "USATO7";          // già usato in passato
    private static final ZoneId ROMA = ZoneId.of("Europe/Rome");

    private final List<Integer> addebiti = new ArrayList<>();
    private Cucina cucina;
    private VoucherDaoSpia voucherDao;
    private OrdineDao ordineDao;
    private OrologioFinto orologio;

    @BeforeEach
    void preparaScenario() {
        // ricreo tutto prima di ogni test, così un test non si porta dietro i dati di quello prima
        cucina = new Cucina(60);
        voucherDao = new VoucherDaoSpia();
        ordineDao = new OrdineDaoDemo();
        LocalDateTime inizio = LocalDateTime.of(2026, 12, 18, 18, 0);
        Instant istanteIniziale = inizio.atZone(ROMA).toInstant();
        orologio = new OrologioFinto(istanteIniziale);
    }

    @Test
    void confermaOrdineAccodaEAddebita() throws Exception {
        OrdinaController controller = nuovoController(pagamentoApprovato());
        RiepilogoBean riepilogo = preparaOrdine(controller, "Smash Classic", "Bacon");

        RicevutaBean ricevuta = controller.confermaOrdine(dati(null, riepilogo.getOrarioProposto()));

        assertEquals(1, ricevuta.getNumero());
        assertEquals("IN_CODA", ricevuta.getStato());
        assertEquals(600, ricevuta.getTotaleCentesimi());
        assertEquals(riepilogo.getOrarioProposto(), ricevuta.getOrarioRitiro());
        assertEquals(List.of(600), addebiti);
        assertEquals(1, cucina.getCoda().size());
    }

    @Test
    void voucherScontaEVieneSegnatoUsato() throws Exception {
        OrdinaController controller = nuovoController(pagamentoApprovato());
        preparaOrdine(controller, "Smash Crispy");

        RiepilogoBean riepilogo = controller.applicaVoucher(dati(VOUCHER_VALIDO, null));
        controller.confermaOrdine(dati(null, riepilogo.getOrarioProposto()));

        assertEquals(500, riepilogo.getTotaleCentesimi());
        assertEquals(500, riepilogo.getScontoCentesimi());
        assertEquals(List.of(500), addebiti);
        assertFalse(voucher(VOUCHER_VALIDO).isUtilizzabile());
        assertEquals(1, voucherDao.getAggiornamenti());   // non basta modificarlo, va anche salvato
    }

    @Test
    void voucherGiaUtilizzatoRifiutato() {
        OrdinaController controller = nuovoController(pagamentoApprovato());
        preparaOrdine(controller, "Smash Classic");
        OrdineBean dati = dati(VOUCHER_USATO, null);

        assertThrows(VoucherNonValidoException.class, () -> controller.applicaVoucher(dati));
    }

    @Test
    void pagamentoRifiutatoNonModificaNulla() throws Exception {
        OrdinaController controller = nuovoController(pagamentoRifiutato());
        preparaOrdine(controller, "Smash Crispy");
        RiepilogoBean riepilogo = controller.applicaVoucher(dati(VOUCHER_VALIDO, null));
        OrdineBean dati = dati(null, riepilogo.getOrarioProposto());

        assertThrows(PagamentoRifiutatoException.class, () -> controller.confermaOrdine(dati));

        // il pagamento è fallito, quindi l'ordine non deve aver lasciato tracce
        assertTrue(cucina.getCoda().isEmpty());
        assertTrue(voucher(VOUCHER_VALIDO).isUtilizzabile());
        assertEquals(0, voucherDao.getAggiornamenti());
        assertThrows(IllegalStateException.class, controller::leggiRicevuta);
    }

    @Test
    void orarioFuoriFinestraRifiutato() {
        OrdinaController controller = nuovoController(pagamentoApprovato());
        preparaOrdine(controller, "Smash Classic");
        OrdineBean dati = dati(null, LocalTime.of(3, 0));

        assertThrows(OrarioRitiroNonValidoException.class, () -> controller.confermaOrdine(dati));

        assertTrue(addebiti.isEmpty());   // l'orario si controlla prima di pagare
        assertTrue(cucina.getCoda().isEmpty());
    }

    @Test
    void ordineGratuitoNonChiamaLaBanca() throws Exception {
        OrdinaController controller = nuovoController(pagamentoApprovato());
        preparaOrdine(controller, "Smash Classic");   // panino da 5 euro e voucher da 5: totale zero

        RiepilogoBean riepilogo = controller.applicaVoucher(dati(VOUCHER_VALIDO, null));
        RicevutaBean ricevuta = controller.confermaOrdine(dati(null, riepilogo.getOrarioProposto()));

        assertEquals(0, ricevuta.getTotaleCentesimi());
        assertTrue(addebiti.isEmpty());   // con totale zero la banca non va chiamata (B14c-D5)
        assertEquals(1, cucina.getCoda().size());
    }

    @Test
    void cuocoNonPuoOrdinare() {
        OrdinaController controller = nuovoController(pagamentoApprovato());

        assertThrows(IllegalArgumentException.class, () -> controller.avviaOrdine(CUOCO));
    }

    @Test
    void riepilogoScadeDopoCinqueMinuti() {
        OrdinaController controller = nuovoController(pagamentoApprovato());
        RiepilogoBean primo = preparaOrdine(controller, "Smash Classic");

        orologio.avanti(4);
        assertFalse(controller.isRiepilogoScaduto());

        orologio.avanti(1);
        assertTrue(controller.isRiepilogoScaduto());

        RiepilogoBean aggiornato = controller.preparaRiepilogo();
        assertFalse(controller.isRiepilogoScaduto());   // orari nuovi, i 5 minuti ripartono
        assertEquals(primo.getOrarioProposto().plusMinutes(5), aggiornato.getOrarioProposto());
    }

    @Test
    void databaseSpentoNonAddebita() throws Exception {
        ordineDao = new OrdineDaoGuasto();   // va messo prima di creare il controller
        OrdinaController controller = nuovoController(pagamentoApprovato());
        preparaOrdine(controller, "Smash Crispy");
        RiepilogoBean riepilogo = controller.applicaVoucher(dati(VOUCHER_VALIDO, null));
        OrdineBean dati = dati(null, riepilogo.getOrarioProposto());

        assertThrows(PersistenzaException.class, () -> controller.confermaOrdine(dati));

        assertTrue(addebiti.isEmpty());   // il numero si chiede prima di pagare
        assertTrue(voucher(VOUCHER_VALIDO).isUtilizzabile());
        assertTrue(cucina.getCoda().isEmpty());
    }

    // metodi di supporto ai test
    private OrdinaController nuovoController(ServizioPagamento pagamento) {
        return new OrdinaController(cucina, pagamento, orologio,
                new UtenteDaoDemo(), new CatalogoDaoDemo(), voucherDao, ordineDao);
    }

    // pagamento finto che accetta sempre e si annota gli importi
    private ServizioPagamento pagamentoApprovato() {
        return addebiti::add;
    }

    // pagamento finto che rifiuta sempre
    private static ServizioPagamento pagamentoRifiutato() {
        return importo -> {
            throw new PagamentoRifiutatoException("Carta rifiutata");
        };
    }

    private static RiepilogoBean preparaOrdine(OrdinaController controller, String base, String... aggiunte) {
        controller.avviaOrdine(CLIENTE);
        controller.componiProdotto(new SceltaProdottoBean(base, List.of(aggiunte)));
        return controller.preparaRiepilogo();
    }

    private static OrdineBean dati(String codiceVoucher, LocalTime orario) {
        OrdineBean dati = new OrdineBean();
        dati.setCodiceVoucher(codiceVoucher);
        dati.setOrarioScelto(orario);
        return dati;
    }

    private Voucher voucher(String codice) {
        return voucherDao.trovaPerCodice(codice).orElseThrow();
    }

    // orologio fermo, che va avanti solo quando lo dice il test
    private static final class OrologioFinto extends Clock {
        private Instant istante;

        OrologioFinto(Instant istante) {
            this.istante = istante;
        }

        void avanti(int minuti) {
            istante = istante.plus(minuti, ChronoUnit.MINUTES);
        }

        @Override
        public Instant instant() {
            return istante;
        }

        @Override
        public ZoneId getZone() {
            return ROMA;
        }

        @Override
        public Clock withZone(ZoneId zona) {
            throw new UnsupportedOperationException("Non serve nei test");
        }
    }

    // Fa le stesse cose del VoucherDao demo, ma conta quante volte viene chiamato aggiorna.
    // In demo aggiorna non cambia niente di visibile: è l'unico modo per sapere se il controller lo chiama.
    private static final class VoucherDaoSpia implements VoucherDao {
        private final VoucherDao reale = new VoucherDaoDemo();
        private int aggiornamenti;

        @Override
        public Optional<Voucher> trovaPerCodice(String codice) {
            return reale.trovaPerCodice(codice);
        }

        @Override
        public void salva(Voucher voucher) {
            reale.salva(voucher);
        }

        @Override
        public void aggiorna(Voucher voucher) {
            aggiornamenti++;
            reale.aggiorna(voucher);
        }

        int getAggiornamenti() {
            return aggiornamenti;
        }
    }

    // DAO degli ordini con il database spento: si ferma già alla richiesta del numero
    private static final class OrdineDaoGuasto extends OrdineDaoMemoria {
        @Override
        protected int ultimoNumeroSalvato() {
            throw new PersistenzaException("Database spento", null);
        }

        @Override
        protected Optional<Ordine> carica(int numero) {
            return Optional.empty();
        }

        @Override
        protected List<Integer> caricaNumeriNonPronti() {
            return List.of();
        }

        @Override
        protected void inserisci(Ordine ordine) {
            // non ci si arriva
        }

        @Override
        protected void modifica(Ordine ordine) {
            // non ci si arriva
        }
    }
}
