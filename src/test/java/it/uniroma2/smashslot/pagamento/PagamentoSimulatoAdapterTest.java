package it.uniroma2.smashslot.pagamento;

import it.uniroma2.smashslot.exception.PagamentoRifiutatoException;
import it.uniroma2.smashslot.pagamento.gateway.GatewayPagamentoSimulato;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Responsabile: Michele Mammucari
class PagamentoSimulatoAdapterTest {
    // tipo statico = Target: il test usa il servizio come lo userà OrdinaController
    private final ServizioPagamento servizio =
            new PagamentoSimulatoAdapter(new GatewayPagamentoSimulato(new BigDecimal("50.00")));

    @Test
    void addebitoEntroIlPlafondApprovato() {
        assertDoesNotThrow(() -> servizio.addebita(1250));
    }

    @Test
    void addebitoUgualeAlPlafondApprovato() {   // caso limite
        assertDoesNotThrow(() -> servizio.addebita(5000));
    }

    @Test
    void addebitoOltreIlPlafondRifiutato() {
        assertThrows(PagamentoRifiutatoException.class, () -> servizio.addebita(5001));
    }
}
