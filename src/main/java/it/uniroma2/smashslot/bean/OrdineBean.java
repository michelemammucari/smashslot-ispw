package it.uniroma2.smashslot.bean;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class OrdineBean {
    private final String emailCliente;

    private final List<RigaOrdineBean> righe = new ArrayList<>();
    private String codiceVoucher;
    private LocalTime orarioScelto;

    public OrdineBean(String emailCliente) {
        if (emailCliente == null || emailCliente.isBlank()) {
            throw new IllegalArgumentException("Cliente mancante");
        }
        this.emailCliente = emailCliente;
    }

    public String getEmailCliente() {
        return emailCliente;
    }

    public List<RigaOrdineBean> getRighe() {
        return List.copyOf(righe);
    }

    public boolean isVuotoRighe() {
        return righe.isEmpty();
    }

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

    public void aggiungiRiga(RigaOrdineBean riga) {
        if (riga == null) {
            throw new IllegalArgumentException("Riga mancante");
        }
        this.righe.add(riga);
    }
}
