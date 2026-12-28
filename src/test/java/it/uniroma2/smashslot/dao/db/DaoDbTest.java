package it.uniroma2.smashslot.dao.db;

import it.uniroma2.smashslot.dao.CatalogoDao;
import it.uniroma2.smashslot.dao.UtenteDao;
import it.uniroma2.smashslot.dao.VoucherDao;
import it.uniroma2.smashslot.model.Aggiunta;
import it.uniroma2.smashslot.model.Ruolo;
import it.uniroma2.smashslot.model.Utente;
import it.uniroma2.smashslot.model.Voucher;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

// Responsabile: Michele Mammucari
// Ogni test lavora in una transazione che alla fine viene annullata: il database resta com'era
class DaoDbTest {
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
            connessione.rollback();
            ConnessioneDb.getInstance().chiudi();
        }
    }

    @Test
    void utenteLettoConIlSuoRuolo() {
        UtenteDao utenteDao = new UtenteDaoDb();

        Optional<Utente> cuoco = utenteDao.trovaPerEmail("test@example.com");

        assertTrue(cuoco.isPresent());
        assertEquals(Ruolo.CUOCO, cuoco.get().getRuolo());
    }

    @Test
    void emailConSqlDentroNonTrovaNessuno() {
        UtenteDao utenteDao = new UtenteDaoDb();

        Optional<Utente> risultato = utenteDao.trovaPerEmail("x' OR '1'='1");

        assertTrue(risultato.isEmpty());
    }

    @Test
    void aggiunteLetteInOrdineDiNome() {
        CatalogoDao catalogoDao = new CatalogoDaoDb();

        List<Aggiunta> aggiunte = catalogoDao.trovaAggiunte();

        assertEquals(4, aggiunte.size());
        assertEquals("Bacon", aggiunte.get(0).getNome());
        assertEquals("Jalapeño", aggiunte.get(3).getNome());
    }

    @Test
    void voucherUsatoRestaUsatoDopoIlRiavvio() {
        VoucherDao primaDelRiavvio = new VoucherDaoDb();
        Voucher voucher = new Voucher("PROVA25", 300, false);
        primaDelRiavvio.salva(voucher);
        voucher.segnaUsato();
        primaDelRiavvio.aggiorna(voucher);

        // un DAO nuovo non ha niente in memoria: deve leggere dal database
        VoucherDao dopoIlRiavvio = new VoucherDaoDb();
        Optional<Voucher> riletto = dopoIlRiavvio.trovaPerCodice("PROVA25");

        assertTrue(riletto.isPresent());
        assertTrue(riletto.get().isUsato());
        assertEquals(300, riletto.get().getScontoCentesimi());
    }

    @Test
    void stessoVoucherStessoOggetto() {
        VoucherDao voucherDao = new VoucherDaoDb();

        Optional<Voucher> prima = voucherDao.trovaPerCodice("USATO7");
        Optional<Voucher> seconda = voucherDao.trovaPerCodice("USATO7");

        assertTrue(prima.isPresent());
        assertTrue(seconda.isPresent());
        assertSame(prima.get(), seconda.get());
    }

    @Test
    void codiceDoppioRifiutato() {
        VoucherDao voucherDao = new VoucherDaoDb();
        Voucher doppio = new Voucher("BENVENUTO5", 100, false);

        assertThrows(IllegalStateException.class, () -> voucherDao.salva(doppio));
    }
}
