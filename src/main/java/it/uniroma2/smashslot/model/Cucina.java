package it.uniroma2.smashslot.model;

import it.uniroma2.smashslot.observer.Osservabile;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.time.temporal.ChronoUnit;

public class Cucina extends Osservabile {
    private static final int PASSO_MINUTI = 10;
    private final int finestraPrenotazioneMinuti;
    private final List<Ordine> coda = new ArrayList<>();

    public Cucina(int finestraPrenotazioneMinuti) {
        if (finestraPrenotazioneMinuti <= 0) {
            throw new IllegalArgumentException("Finestra di prenotazione non valida: " + finestraPrenotazioneMinuti);
        }
        this.finestraPrenotazioneMinuti = finestraPrenotazioneMinuti;
    }

    private void rimuovi(Ordine ordine) {
        coda.remove(ordine);
    }

    public List<Ordine> getCoda() {
        return List.copyOf(coda);
    }

    public LocalTime calcolaPrimoOrarioDisponibile(Ordine ordine, LocalTime adesso) {
        if (ordine == null) {
            throw new IllegalArgumentException("Ordine mancante");
        }
        if (adesso == null) {
            throw new IllegalArgumentException("Orario corrente mancante");
        }

        int minuti = ordine.getTempoPreparazione();
        for (Ordine ordineCoda : coda) {
            minuti += ordineCoda.getTempoPreparazione();
        }
        return adesso.truncatedTo(ChronoUnit.MINUTES).plusMinutes(minuti);
    }

    public List<LocalTime> calcolaOrariSelezionabili(Ordine ordine, LocalTime adesso) {
        LocalTime primo = calcolaPrimoOrarioDisponibile(ordine, adesso);
        List<LocalTime> orari = new ArrayList<>();
        for (int minuti = 0; minuti <= finestraPrenotazioneMinuti; minuti += PASSO_MINUTI) {
            LocalTime orario = primo.plusMinutes(minuti);
            if (orario.isBefore(primo)) {   // passata la mezzanotte l'orario torna a 00:xx, quindi mi fermo
                break;
            }
            orari.add(orario);
        }
        return List.copyOf(orari);
    }

    public boolean isOrarioValido(LocalTime orario, Ordine ordine, LocalTime adesso) {
        if (orario == null) {
            throw new IllegalArgumentException("Orario di ritiro mancante");
        }
        LocalTime primo = calcolaPrimoOrarioDisponibile(ordine, adesso);
        LocalTime ultimo = primo.plusMinutes(finestraPrenotazioneMinuti);
        if (ultimo.isBefore(primo)) {   // la finestra passerebbe la mezzanotte: la chiudo a fine giornata
            ultimo = LocalTime.MAX;
        }
        return !orario.isBefore(primo) && !orario.isAfter(ultimo);
    }

    public void accoda(Ordine ordine) {
        if (ordine == null) {
            throw new IllegalArgumentException("Ordine mancante");
        }
        if (ordine.getStato() != StatoOrdine.IN_CODA) {
            throw new IllegalStateException("Ordine non accodabile: " + ordine.getStato());
        }
        if (coda.contains(ordine)) {
            throw new IllegalStateException("Ordine già in coda: " + ordine.getNumero());
        }
        coda.add(ordine);
        notificaOsservatori();
    }

    public void avanza(Ordine ordine) {
        if (ordine == null) {
            throw new IllegalArgumentException("Ordine mancante");
        }
        if (coda.indexOf(ordine) != 0) {
            throw new IllegalStateException("Ordine non primo in coda: " + ordine.getNumero());
        }
        ordine.avanza();
        if (ordine.getStato() == StatoOrdine.PRONTO) {
            rimuovi(ordine);
        }
        notificaOsservatori();
    }
}
