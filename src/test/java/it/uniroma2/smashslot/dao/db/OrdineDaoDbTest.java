package it.uniroma2.smashslot.dao.db;

import it.uniroma2.smashslot.dao.CatalogoDao;
import it.uniroma2.smashslot.dao.OrdineDao;
import it.uniroma2.smashslot.dao.UtenteDao;
import it.uniroma2.smashslot.dao.VoucherDao;
import it.uniroma2.smashslot.exception.PersistenzaException;
import it.uniroma2.smashslot.model.Aggiunta;
import it.uniroma2.smashslot.model.Ordine;
import it.uniroma2.smashslot.model.Prodotto;
import it.uniroma2.smashslot.model.ProdottoBase;
import it.uniroma2.smashslot.model.ProdottoConAggiunta;
import it.uniroma2.smashslot.model.Ruolo;
import it.uniroma2.smashslot.model.StatoOrdine;
import it.uniroma2.smashslot.model.Utente;
import it.uniroma2.smashslot.model.Voucher;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

// Responsabile: Michele Mammucari
// Ogni test lavora in una transazione che alla fine viene annullata.
// Per simulare un riavvio creo DAO nuovi: non hanno niente in memoria e leggono dal database
class OrdineDaoDbTest {
    private static final LocalTime ORARIO = LocalTime.of(19, 30);

    private final Utente cliente = new Utente("mike@example.com", "1234", "mike", Ruolo.CLIENTE);
    private final Prodotto classic = new ProdottoBase("Smash Classic", 500, 10);
    private final Aggiunta bacon = new Aggiunta("Bacon", 100, 3);
    private Connection connessione;

    @BeforeEach
    void apriTransazione() throws SQLException {
        Path credenziali = Path.of("config/db.properties");
        assumeTrue(Files.exists(credenziali), "Database non configurato");
        connessione = ConnessioneDb.getInstance().getConnessione();
        connessione.setAutoCommit(false);
    }

    @AfterEach
    void annullaTransazione() throws SQLException {
        if (connessione != null) {
            // nel test dell'ordine a metà la transazione l'ha già chiusa il DAO
            if (!connessione.getAutoCommit()) {
                connessione.rollback();
            }
            ConnessioneDb.getInstance().chiudi();
        }
    }

    @Test
    void ordineRilettoUgualeDopoIlRiavvio() {
        // un voucher nuovo, un panino con doppio Bacon e uno semplice
        Voucher voucher = new Voucher("PROVA26", 300, false);
        VoucherDao voucherDao = new VoucherDaoDb();
        voucherDao.salva(voucher);
        Prodotto conBacon = new ProdottoConAggiunta(classic, bacon);
        Prodotto doppioBacon = new ProdottoConAggiunta(conBacon, bacon);
        Ordine ordine = new Ordine(cliente, List.of(doppioBacon, classic));
        ordine.applicaVoucher(voucher);

        OrdineDao primaDelRiavvio = nuovoDao(voucherDao);
        int numero = primaDelRiavvio.prossimoNumero();
        ordine.conferma(numero, ORARIO);
        voucher.segnaUsato();
        primaDelRiavvio.salva(ordine);

        OrdineDao dopoIlRiavvio = nuovoDao(new VoucherDaoDb());
        Optional<Ordine> risultato = dopoIlRiavvio.trovaPerNumero(numero);

        assertTrue(risultato.isPresent());
        Ordine riletto = risultato.get();
        Utente clienteRiletto = riletto.getCliente();
        Voucher voucherRiletto = riletto.getVoucher();
        List<Prodotto> prodotti = riletto.getProdotti();
        assertEquals(ORARIO, riletto.getOrarioRitiro());
        assertEquals(StatoOrdine.IN_CODA, riletto.getStato());
        assertEquals("mike@example.com", clienteRiletto.getEmail());
        assertEquals(2, prodotti.size());
        assertEquals("Smash Classic + Bacon + Bacon", prodotti.get(0).getNome());
        assertEquals("Smash Classic", prodotti.get(1).getNome());
        assertEquals(900, riletto.getTotale());   // 7 + 5 - 3 euro
        assertTrue(voucherRiletto.isUsato());
    }

    @Test
    void numeroRiparteDallUltimoSalvato() {
        OrdineDao primaDelRiavvio = nuovoDao(new VoucherDaoDb());
        Ordine ordine = salvaOrdine(primaDelRiavvio);

        OrdineDao dopoIlRiavvio = nuovoDao(new VoucherDaoDb());
        int prossimo = dopoIlRiavvio.prossimoNumero();

        assertEquals(ordine.getNumero() + 1, prossimo);
    }

    @Test
    void soloGliOrdiniNonProntiTornanoInCoda() {
        OrdineDao primaDelRiavvio = nuovoDao(new VoucherDaoDb());
        Ordine pronto = salvaOrdine(primaDelRiavvio);
        Ordine inPreparazione = salvaOrdine(primaDelRiavvio);
        pronto.avanza();   // IN_PREPARAZIONE
        pronto.avanza();   // PRONTO
        primaDelRiavvio.aggiorna(pronto);
        inPreparazione.avanza();
        primaDelRiavvio.aggiorna(inPreparazione);

        OrdineDao dopoIlRiavvio = nuovoDao(new VoucherDaoDb());
        List<Ordine> nonPronti = dopoIlRiavvio.trovaNonPronti();

        // nel database possono esserci già altri ordini: il mio è l'ultimo arrivato
        assertFalse(nonPronti.isEmpty());
        Ordine ultimo = nonPronti.get(nonPronti.size() - 1);
        assertEquals(inPreparazione.getNumero(), ultimo.getNumero());
        assertEquals(StatoOrdine.IN_PREPARAZIONE, ultimo.getStato());
        for (Ordine ordine : nonPronti) {
            assertNotEquals(pronto.getNumero(), ordine.getNumero());
        }
    }

    @Test
    void ordineAMetaNonRestaNelDatabase() throws SQLException {
        connessione.setAutoCommit(true);   // qui la transazione la deve aprire e annullare il DAO
        // USATO7 al contrario: lo passo non usato, e il rollback lo deve rimettere usato
        Voucher voucher = new Voucher("USATO7", 700, false);
        Aggiunta inesistente = new Aggiunta("Non esiste", 100, 1);   // la tabella la rifiuta
        Prodotto panino = new ProdottoConAggiunta(classic, inesistente);
        OrdineDao ordineDao = nuovoDao(new VoucherDaoDb());
        int numero = ordineDao.prossimoNumero();
        Ordine ordine = new Ordine(numero, ORARIO, StatoOrdine.IN_CODA, List.of(panino), voucher, cliente);

        assertThrows(PersistenzaException.class, () -> ordineDao.salva(ordine));

        VoucherDao voucherDopo = new VoucherDaoDb();
        OrdineDao ordiniDopo = nuovoDao(voucherDopo);
        Optional<Ordine> ordineSalvato = ordiniDopo.trovaPerNumero(numero);
        Optional<Voucher> voucherSalvato = voucherDopo.trovaPerCodice("USATO7");
        assertTrue(ordineSalvato.isEmpty());
        assertTrue(voucherSalvato.isPresent());
        assertTrue(voucherSalvato.get().isUsato());
        assertTrue(connessione.getAutoCommit());   // la connessione torna com'era
    }

    // metodi di supporto ai test
    private static OrdineDao nuovoDao(VoucherDao voucherDao) {
        UtenteDao utenteDao = new UtenteDaoDb();
        CatalogoDao catalogoDao = new CatalogoDaoDb();
        return new OrdineDaoDb(utenteDao, catalogoDao, voucherDao);
    }

    private Ordine salvaOrdine(OrdineDao ordineDao) {
        Ordine ordine = new Ordine(cliente, List.of(classic));
        int numero = ordineDao.prossimoNumero();
        ordine.conferma(numero, ORARIO);
        ordineDao.salva(ordine);
        return ordine;
    }
}
