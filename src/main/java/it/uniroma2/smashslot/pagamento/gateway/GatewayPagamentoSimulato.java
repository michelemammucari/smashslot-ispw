package it.uniroma2.smashslot.pagamento.gateway;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Simula la libreria di un fornitore esterno di pagamenti (Adaptee del pattern Adapter).
 * Non dipende da nessuna classe di SmashSlot: espone la propria interfaccia
 * (BigDecimal, valuta, protocollo a due passi, esiti come codici int).
 * Un addebito oltre il plafond viene rifiutato, così il rifiuto è deterministico e testabile.
 * È final perché va usata per composizione (object adapter), non estesa.
 */

public final class GatewayPagamentoSimulato {
    public static final int ESITO_APPROVATO = 0;
    public static final int ESITO_FONDI_INSUFFICIENTI = 51;
    private static final String VALUTA_SUPPORTATA = "EUR";

    private final BigDecimal plafond;
    private final Map<String, BigDecimal> transazioni = new HashMap<>();

    public GatewayPagamentoSimulato(BigDecimal plafond) {
        if (plafond == null || plafond.signum() <= 0) {
            throw new IllegalArgumentException("Plafond non valido");
        }
        this.plafond = plafond;
    }

    public String creaTransazione(BigDecimal importo, String valuta) {
        if (importo == null || importo.signum() <= 0) {
            throw new IllegalArgumentException("Importo non valido");
        }
        if (!VALUTA_SUPPORTATA.equals(valuta)) {
            throw new IllegalArgumentException("Valuta non valida");
        }

        String id = UUID.randomUUID().toString();
        transazioni.put(id, importo);
        return id;
    }

    public int autorizza(String idTransazione) {
        BigDecimal importo = transazioni.remove(idTransazione);
        if (importo == null) {
            throw new IllegalArgumentException("Transazione sconosciuta");
        }

        return importo.compareTo(plafond) > 0 ? ESITO_FONDI_INSUFFICIENTI : ESITO_APPROVATO;
    }
}
