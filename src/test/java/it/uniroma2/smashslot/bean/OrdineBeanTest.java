package it.uniroma2.smashslot.bean;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

// Responsabile: Michele Mammucari
class OrdineBeanTest {
    // JUnit 5 crea una nuova istanza della classe di test per ogni @Test,
    // quindi ogni test parte da un OrdineBean "pulito"
    private final OrdineBean ordine = new OrdineBean();

    @Test
    void codiceVoucherNormalizzato() {
        ordine.setCodiceVoucher("  benvenuto5 ");
        assertEquals("BENVENUTO5", ordine.getCodiceVoucher());
    }

    @Test
    void codiceVoucherVuotoDiventaNull() {
        ordine.setCodiceVoucher("   ");
        assertNull(ordine.getCodiceVoucher());
    }
}
