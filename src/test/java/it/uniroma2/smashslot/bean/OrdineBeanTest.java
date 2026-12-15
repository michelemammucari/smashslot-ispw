package it.uniroma2.smashslot.bean;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrdineBeanTest {
    // JUnit 5 crea una nuova istanza della classe di test per ogni @Test,
    // quindi ogni test parte da un OrdineBean "pulito"
    private final OrdineBean ordine = new OrdineBean("cliente@example.com");

    @Test
    void emailVuotaRifiutata() {
        assertThrows(IllegalArgumentException.class, () -> new OrdineBean(" "));
    }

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

    @Test
    void righeNonModificabiliDallEsterno() {
        RigaOrdineBean riga = new RigaOrdineBean("Smash Classic", List.of(), 850, 6);
        List<RigaOrdineBean> righe = ordine.getRighe();
        assertThrows(UnsupportedOperationException.class, () -> righe.add(riga));
    }
}
