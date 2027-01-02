package it.uniroma2.smashslot.dao.fs;
import it.uniroma2.smashslot.dao.OrdineDao;
import it.uniroma2.smashslot.dao.VoucherDao;
import it.uniroma2.smashslot.dao.demo.OrdineDaoDemo;
import it.uniroma2.smashslot.exception.PersistenzaException;
import it.uniroma2.smashslot.model.Ordine;
import it.uniroma2.smashslot.model.Prodotto;
import it.uniroma2.smashslot.model.ProdottoBase;
import it.uniroma2.smashslot.model.Ruolo;
import it.uniroma2.smashslot.model.Utente;
import it.uniroma2.smashslot.model.Voucher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Responsabile: Michele Mammucari
// Ogni test usa una cartella temporanea, che JUnit cancella alla fine.
// Per simulare un riavvio creo un DAO nuovo sullo stesso file
class VoucherDaoFsTest {
    @TempDir
    private Path cartella;
    private Path file;

    @BeforeEach
    void preparaFile() {
        file = cartella.resolve("voucher.csv");
    }

    @Test
    void voucherUsatoRestaUsatoDopoIlRiavvio() {
        VoucherDao primaDelRiavvio = new VoucherDaoFs(file);
        Voucher voucher = trova(primaDelRiavvio, "BENVENUTO5");
        voucher.segnaUsato();
        primaDelRiavvio.aggiorna(voucher);

        VoucherDao dopoIlRiavvio = new VoucherDaoFs(file);

        Voucher riletto = trova(dopoIlRiavvio, "BENVENUTO5");
        assertTrue(riletto.isUsato());
        assertEquals(500, riletto.getScontoCentesimi());
        // l'altro voucher non si è perso
        Voucher altro = trova(dopoIlRiavvio, "USATO7");
        assertEquals(700, altro.getScontoCentesimi());
    }

    @Test
    void voucherNuovoRestaDopoIlRiavvio() {
        VoucherDao primaDelRiavvio = new VoucherDaoFs(file);
        primaDelRiavvio.salva(new Voucher("PROVA27", 300, false));

        VoucherDao dopoIlRiavvio = new VoucherDaoFs(file);

        Voucher riletto = trova(dopoIlRiavvio, "PROVA27");
        assertEquals(300, riletto.getScontoCentesimi());
        assertTrue(riletto.isUtilizzabile());
        Voucher doppione = new Voucher("PROVA27", 900, false);
        assertThrows(IllegalStateException.class, () -> dopoIlRiavvio.salva(doppione));
    }

    @Test
    void ordineSalvatoSegnaIlVoucherAncheNelFile() {
        VoucherDao voucherDao = new VoucherDaoFs(file);
        OrdineDao ordineDao = new OrdineDaoDemo(voucherDao);
        Voucher voucher = trova(voucherDao, "BENVENUTO5");
        Utente cliente = new Utente("cliente@example.com", "prova", "Cliente", Ruolo.CLIENTE);
        Prodotto panino = new ProdottoBase("Smash Classic", 500, 10);
        Ordine ordine = new Ordine(cliente, List.of(panino));
        ordine.applicaVoucher(voucher);
        ordine.conferma(1, LocalTime.of(19, 30));
        voucher.segnaUsato();

        ordineDao.salva(ordine);

        VoucherDao dopoIlRiavvio = new VoucherDaoFs(file);
        Voucher riletto = trova(dopoIlRiavvio, "BENVENUTO5");
        assertTrue(riletto.isUsato());
    }

    @Test
    void rigaRovinataFermaLAvvio() throws IOException {
        Files.writeString(file, "BENVENUTO5;500;forse\n");

        assertThrows(PersistenzaException.class, () -> new VoucherDaoFs(file));
    }

    private static Voucher trova(VoucherDao voucherDao, String codice) {
        Optional<Voucher> risultato = voucherDao.trovaPerCodice(codice);
        assertTrue(risultato.isPresent());
        return risultato.get();
    }
}
