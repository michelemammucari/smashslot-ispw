package it.uniroma2.smashslot.dao.db;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

// Responsabile: Michele Mammucari
// Senza config/db.properties questi test vengono saltati, non falliscono
class ConnessioneDbTest {
    private ConnessioneDb connessioneDb;

    @BeforeEach
    void preparaScenario() {
        Path credenziali = Path.of("config/db.properties");
        assumeTrue(Files.exists(credenziali), "Database non configurato");
        connessioneDb = ConnessioneDb.getInstance();
    }

    @AfterEach
    void chiudiConnessione() throws SQLException {
        if (connessioneDb != null) {
            connessioneDb.chiudi();
        }
    }

    @Test
    void laConnessioneEUnaSola() throws SQLException {
        Connection prima = connessioneDb.getConnessione();
        Connection seconda = connessioneDb.getConnessione();

        assertSame(prima, seconda);
    }

    @Test
    void dopoLaChiusuraSiRiapre() throws SQLException {
        Connection prima = connessioneDb.getConnessione();
        connessioneDb.chiudi();

        Connection seconda = connessioneDb.getConnessione();

        assertNotSame(prima, seconda);
        assertTrue(prima.isClosed());
        assertFalse(seconda.isClosed());
    }

    @Test
    void ilMenuECaricato() throws SQLException {
        Connection connessione = connessioneDb.getConnessione();

        try (Statement comando = connessione.createStatement();
             ResultSet righe = comando.executeQuery("SELECT COUNT(*) FROM prodotto_base")) {
            righe.next();
            assertEquals(3, righe.getInt(1));
        }
    }

    @Test
    void appNonPuoCancellare() throws SQLException {
        Connection connessione = connessioneDb.getConnessione();

        try (Statement comando = connessione.createStatement()) {
            assertThrows(SQLException.class,
                    () -> comando.executeUpdate("DELETE FROM voucher WHERE codice = 'INESISTENTE'"));
        }
    }
}
