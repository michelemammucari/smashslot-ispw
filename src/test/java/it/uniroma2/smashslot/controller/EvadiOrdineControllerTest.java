package it.uniroma2.smashslot.controller;

import it.uniroma2.smashslot.bean.OrdineCucinaBean;
import it.uniroma2.smashslot.dao.OrdineDao;
import it.uniroma2.smashslot.dao.demo.OrdineDaoDemo;
import it.uniroma2.smashslot.dao.demo.VoucherDaoDemo;
import it.uniroma2.smashslot.model.Cucina;
import it.uniroma2.smashslot.model.Ordine;
import it.uniroma2.smashslot.model.Prodotto;
import it.uniroma2.smashslot.model.ProdottoBase;
import it.uniroma2.smashslot.model.Ruolo;
import it.uniroma2.smashslot.model.StatoOrdine;
import it.uniroma2.smashslot.model.Utente;
import it.uniroma2.smashslot.observer.Osservatore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Responsabile: Michele Mammucari
class EvadiOrdineControllerTest {
    private static final LocalTime ORARIO = LocalTime.of(19, 30);

    private Cucina cucina;
    private OrdineDaoSpia ordineDao;
    private EvadiOrdineController controller;

    @BeforeEach
    void preparaScenario() {
        cucina = new Cucina(60);
        ordineDao = new OrdineDaoSpia();
        controller = new EvadiOrdineController(cucina, ordineDao);
    }

    @Test
    void codaMostraNumeroProdottiEOrario() {
        accodaOrdine(1);

        List<OrdineCucinaBean> coda = controller.getCoda();

        assertEquals(1, coda.size());
        OrdineCucinaBean primo = coda.get(0);
        assertEquals(1, primo.getNumero());
        assertEquals(List.of("Smash Classic"), primo.getProdotti());
        assertEquals(ORARIO, primo.getOrarioRitiro());
        assertEquals("IN_CODA", primo.getStato());
    }

    @Test
    void avanzaMetteInPreparazioneESalva() {
        accodaOrdine(1);

        controller.avanza(1);

        OrdineCucinaBean primo = controller.getCoda().get(0);
        assertEquals("IN_PREPARAZIONE", primo.getStato());
        assertEquals(List.of(StatoOrdine.IN_PREPARAZIONE), ordineDao.getStatiSalvati());
    }

    @Test
    void ordineProntoEsceDallaCoda() {
        accodaOrdine(1);
        accodaOrdine(2);

        controller.avanza(1);   // IN_CODA → IN_PREPARAZIONE
        controller.avanza(1);   // IN_PREPARAZIONE → PRONTO

        List<OrdineCucinaBean> coda = controller.getCoda();
        assertEquals(1, coda.size());
        assertEquals(2, coda.get(0).getNumero());
        assertEquals(List.of(StatoOrdine.IN_PREPARAZIONE, StatoOrdine.PRONTO), ordineDao.getStatiSalvati());
    }

    @Test
    void soloIlPrimoPuoAvanzare() {
        accodaOrdine(1);
        accodaOrdine(2);

        assertThrows(IllegalStateException.class, () -> controller.avanza(2));

        OrdineCucinaBean secondo = controller.getCoda().get(1);
        assertEquals("IN_CODA", secondo.getStato());
        assertTrue(ordineDao.getStatiSalvati().isEmpty());
    }

    @Test
    void numeroNonInCodaRifiutato() {
        accodaOrdine(1);

        assertThrows(IllegalArgumentException.class, () -> controller.avanza(99));
    }

    @Test
    void osservatoreAvvisatoFinoAllaRimozione() {
        OsservatoreSpia cuoco = new OsservatoreSpia();
        controller.aggiungiOsservatore(cuoco);

        accodaOrdine(1);
        controller.avanza(1);
        assertEquals(2, cuoco.getAvvisi());   // un avviso da accoda, uno da avanza

        controller.rimuoviOsservatore(cuoco);
        controller.avanza(1);
        assertEquals(2, cuoco.getAvvisi());   // rimosso: il numero non cambia più
    }

    // un ordine già confermato e pagato, come lo lascia OrdinaController
    private void accodaOrdine(int numero) {
        Utente cliente = new Utente("cliente@example.com", "prova", "Cliente", Ruolo.CLIENTE);
        Prodotto panino = new ProdottoBase("Smash Classic", 500, 10);
        Ordine ordine = new Ordine(cliente, List.of(panino));
        ordine.conferma(numero, ORARIO);
        ordineDao.salva(ordine);
        cucina.accoda(ordine);
    }

    @Test
    void codaRicaricataDopoIlRiavvio() {
        accodaOrdine(1);
        accodaOrdine(2);
        accodaOrdine(3);
        controller.avanza(1);
        controller.avanza(1);   // 1 è PRONTO
        controller.avanza(2);   // 2 è IN_PREPARAZIONE

        // riavvio: cucina vuota, stesso DAO
        Cucina cucinaNuova = new Cucina(60);
        EvadiOrdineController dopoIlRiavvio = new EvadiOrdineController(cucinaNuova, ordineDao);
        dopoIlRiavvio.ricaricaCoda();

        List<OrdineCucinaBean> coda = dopoIlRiavvio.getCoda();
        assertEquals(2, coda.size());
        OrdineCucinaBean primo = coda.get(0);
        OrdineCucinaBean secondo = coda.get(1);
        assertEquals(2, primo.getNumero());
        assertEquals("IN_PREPARAZIONE", primo.getStato());
        assertEquals(3, secondo.getNumero());

        // il cuoco riprende da dove era rimasto
        dopoIlRiavvio.avanza(2);
        assertEquals(1, dopoIlRiavvio.getCoda().size());
    }

    // conta quante volte viene avvisato
    private static final class OsservatoreSpia implements Osservatore {
        private int avvisi;

        @Override
        public void aggiorna() {
            avvisi++;
        }

        int getAvvisi() {
            return avvisi;
        }
    }

    // Si annota lo stato dell'ordine a ogni aggiorna
    private static final class OrdineDaoSpia implements OrdineDao {
        private final OrdineDao reale = new OrdineDaoDemo(new VoucherDaoDemo());
        private final List<StatoOrdine> statiSalvati = new ArrayList<>();

        @Override
        public int prossimoNumero() {
            return reale.prossimoNumero();
        }

        @Override
        public void salva(Ordine ordine) {
            reale.salva(ordine);
        }

        @Override
        public void aggiorna(Ordine ordine) {
            statiSalvati.add(ordine.getStato());
            reale.aggiorna(ordine);
        }

        @Override
        public List<Ordine> trovaNonPronti() {
            return reale.trovaNonPronti();
        }

        @Override
        public Optional<Ordine> trovaPerNumero(int numero) {
            return reale.trovaPerNumero(numero);
        }

        List<StatoOrdine> getStatiSalvati() {
            return statiSalvati;
        }
    }
}
