package it.uniroma2.smashslot.model;

import it.uniroma2.smashslot.observer.Osservabile;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.time.temporal.ChronoUnit;

public class Cucina extends Osservabile {
    private static final int PASSO_MINUTI = 5;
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

        //calcolo del primo orario in cui il cliente può ritirare l'ordine
        int minuti = ordine.getTempoPreparazione();
        for (Ordine ordineCoda : coda) {
            minuti += ordineCoda.getTempoPreparazione();
        }
        LocalTime adessoAlMinuto = adesso.truncatedTo(ChronoUnit.MINUTES); //toglie i secondi
        LocalTime fineLavoro = adessoAlMinuto.plusMinutes(minuti);
        return arrotonda(fineLavoro); //arrotonda al multiplo di 5 con il metodo arrotonda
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
        List<LocalTime> orari = calcolaOrariSelezionabili(ordine, adesso);
        return orari.contains(orario);
    }

    // porta l'orario al multiplo di 5 minuti uguale o successivo
    private static LocalTime arrotonda(LocalTime orario) {
        int resto = orario.getMinute() % PASSO_MINUTI;
        if (resto == 0) {
            return orario;
        }
        int mancanti = PASSO_MINUTI - resto;
        return orario.plusMinutes(mancanti);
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

    // all'avvio: rimette in coda gli ordini rimasti da preparare, nell'ordine in cui li riceve
    public void ricarica(List<Ordine> ordini) {
        if (ordini == null) {
            throw new IllegalArgumentException("Ordini mancanti");
        }
        if (!coda.isEmpty()) {
            throw new IllegalStateException("Coda già caricata");
        }
        for (Ordine ordine : ordini) {
            StatoOrdine stato = ordine.getStato();
            if (stato != StatoOrdine.IN_CODA && stato != StatoOrdine.IN_PREPARAZIONE) {
                throw new IllegalArgumentException("Ordine non da preparare: " + ordine.getNumero());
            }
        }
        coda.addAll(ordini);
        notificaOsservatori();
    }


}
