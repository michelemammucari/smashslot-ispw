package it.uniroma2.smashslot.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Responsabile: Michele Mammucari
class CucinaTest {
    private Cucina cucina;
    private Ordine ordine;   // un panino da 10 minuti

    @BeforeEach
    void preparaScenario() {
        cucina = new Cucina(60);
        ordine = nuovoOrdine();
    }

    @Test
    void orarioGiaMultiploDiCinqueNonCambia() {
        LocalTime primo = cucina.calcolaPrimoOrarioDisponibile(ordine, LocalTime.of(18, 0));

        assertEquals(LocalTime.of(18, 10), primo);
    }

    @Test
    void orarioArrotondatoAlMultiploSuccessivo() {
        LocalTime primo = cucina.calcolaPrimoOrarioDisponibile(ordine, LocalTime.of(18, 1));

        assertEquals(LocalTime.of(18, 15), primo);
    }

    @Test
    void ordiniInCodaSpostanoIlPrimoOrario() {
        Ordine inCoda = nuovoOrdine();
        inCoda.conferma(1, LocalTime.of(18, 10));
        cucina.accoda(inCoda);

        LocalTime primo = cucina.calcolaPrimoOrarioDisponibile(ordine, LocalTime.of(18, 1));

        assertEquals(LocalTime.of(18, 25), primo);   // 18:01 + 10 + 10 = 18:21
    }

    @Test
    void orariSelezionabiliOgniCinqueMinutiPerUnOra() {
        List<LocalTime> orari = cucina.calcolaOrariSelezionabili(ordine, LocalTime.of(18, 1));

        assertEquals(13, orari.size());
        assertEquals(LocalTime.of(18, 15), orari.get(0));
        assertEquals(LocalTime.of(18, 20), orari.get(1));
        assertEquals(LocalTime.of(19, 15), orari.get(12));
    }

    @Test
    void validiSoloGliOrariDentroLaFinestra() {
        LocalTime adesso = LocalTime.of(18, 1);

        assertFalse(cucina.isOrarioValido(LocalTime.of(18, 10), ordine, adesso));
        assertTrue(cucina.isOrarioValido(LocalTime.of(18, 15), ordine, adesso));
        assertTrue(cucina.isOrarioValido(LocalTime.of(19, 15), ordine, adesso));
        assertFalse(cucina.isOrarioValido(LocalTime.of(19, 20), ordine, adesso));
    }

    @Test
    void orarioNonMultiploDiCinqueRifiutato() {
        LocalTime adesso = LocalTime.of(18, 1);

        assertFalse(cucina.isOrarioValido(LocalTime.of(18, 17), ordine, adesso));
    }

    @Test
    void laFinestraSiFermaAMezzanotte() {
        List<LocalTime> orari = cucina.calcolaOrariSelezionabili(ordine, LocalTime.of(23, 31));

        int ultimaPosizione = orari.size() - 1;
        assertEquals(LocalTime.of(23, 45), orari.get(0));
        assertEquals(LocalTime.of(23, 55), orari.get(ultimaPosizione));
    }

    // un panino da 10 minuti, ancora da confermare
    private static Ordine nuovoOrdine() {
        Utente cliente = new Utente("cliente@example.com", "prova", "Cliente", Ruolo.CLIENTE);
        Prodotto panino = new ProdottoBase("Smash Classic", 500, 10);
        return new Ordine(cliente, List.of(panino));
    }

    @Test
    void ordineProntoNonTornaInCoda() {
        ordine.conferma(1, LocalTime.of(18, 10));
        ordine.avanza();   // IN_PREPARAZIONE
        ordine.avanza();   // PRONTO
        List<Ordine> ordini = List.of(ordine);

        assertThrows(IllegalArgumentException.class, () -> cucina.ricarica(ordini));

        assertTrue(cucina.getCoda().isEmpty());
    }
}
