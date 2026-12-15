package it.uniroma2.smashslot.bean;

import java.time.LocalTime;
import java.util.List;

public final class RiepilogoBean {
    private final int totaleCentesimi;
    private final int scontoCentesimi;
    private final LocalTime orarioProposto;
    private final List<LocalTime> orariSelezionabili;

    public RiepilogoBean(int totaleCentesimi, int scontoCentesimi,
                         LocalTime orarioProposto, List<LocalTime> orariSelezionabili) {
        this.totaleCentesimi = totaleCentesimi;
        this.scontoCentesimi = scontoCentesimi;
        this.orarioProposto = orarioProposto;
        this.orariSelezionabili = List.copyOf(orariSelezionabili);
    }

    public int getTotaleCentesimi() {
        return totaleCentesimi;
    }

    public int getScontoCentesimi() {
        return scontoCentesimi;
    }

    public LocalTime getOrarioProposto() {
        return orarioProposto;
    }

    public List<LocalTime> getOrariSelezionabili() {
        return orariSelezionabili;
    }
}
