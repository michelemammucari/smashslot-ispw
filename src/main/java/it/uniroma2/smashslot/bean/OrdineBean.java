package it.uniroma2.smashslot.bean;

import java.time.LocalTime;
import java.util.Locale;

// Dati che il cliente inserisce nel riepilogo. Il carrello e il cliente
// stanno nell'istanza di OrdinaController (B14c-D3), non qui.
public final class OrdineBean {
    private String codiceVoucher;
    private LocalTime orarioScelto;

    public String getCodiceVoucher() {
        return codiceVoucher;
    }

    public void setCodiceVoucher(String nuovoCodiceVoucher) {
        if (nuovoCodiceVoucher == null || nuovoCodiceVoucher.isBlank()) {
            this.codiceVoucher = null;
        } else {
            this.codiceVoucher = nuovoCodiceVoucher.trim().toUpperCase(Locale.ROOT);
        }
    }

    public LocalTime getOrarioScelto() {
        return orarioScelto;
    }

    public void setOrarioScelto(LocalTime nuovoOrarioScelto) {
        this.orarioScelto = nuovoOrarioScelto;
    }
}
