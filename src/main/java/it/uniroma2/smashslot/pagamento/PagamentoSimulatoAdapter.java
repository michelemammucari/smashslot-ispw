package it.uniroma2.smashslot.pagamento;

import it.uniroma2.smashslot.exception.PagamentoRifiutatoException;
import it.uniroma2.smashslot.pagamento.gateway.GatewayPagamentoSimulato;

import java.math.BigDecimal;
import java.util.Objects;

public final class PagamentoSimulatoAdapter implements ServizioPagamento {
    private static final String VALUTA = "EUR";
    private final GatewayPagamentoSimulato gateway;

    public PagamentoSimulatoAdapter(GatewayPagamentoSimulato gateway) {
        this.gateway = Objects.requireNonNull(gateway, "Gateway mancante");
    }

    @Override
    public void addebita(int importoCentesimi) throws PagamentoRifiutatoException {
        // 1) centesimi → euro: 1250 → 12.50, senza passare da double
        BigDecimal importo = BigDecimal.valueOf(importoCentesimi, 2);   // 1250 → 12.50

        // 2) protocollo a due passi dell'Adaptee
        String id = gateway.creaTransazione(importo, VALUTA);
        int esito = gateway.autorizza(id);

        // 3) traduzione: l'Adapter NON decide, traduce l'esito
        if (esito != GatewayPagamentoSimulato.ESITO_APPROVATO) {
            throw new PagamentoRifiutatoException("Pagamento rifiutato");
        }
    }
}
