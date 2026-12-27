package it.uniroma2.smashslot.view.cli;

import it.uniroma2.smashslot.bean.OrdineBean;
import it.uniroma2.smashslot.bean.ProdottoBean;
import it.uniroma2.smashslot.bean.RicevutaBean;
import it.uniroma2.smashslot.bean.RiepilogoBean;
import it.uniroma2.smashslot.bean.SceltaProdottoBean;
import it.uniroma2.smashslot.controller.OrdinaController;
import it.uniroma2.smashslot.exception.OrarioRitiroNonValidoException;
import it.uniroma2.smashslot.exception.PagamentoRifiutatoException;
import it.uniroma2.smashslot.exception.VoucherNonValidoException;
import static it.uniroma2.smashslot.view.Formattatore.euro;

import java.io.PrintStream;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Scanner;
import java.util.function.Supplier;

// Schermata a riga di comando per ordinare (UC-1). Fa solo da tramite: legge quello che scrive il cliente,
// lo mette nei bean e lo passa a OrdinaController. Le regole dell'ordine stanno tutte lì, non qui
public final class OrdinaCliController {
    private static final String ANNULLA = "0";
    private final Supplier<OrdinaController> nuovoOrdine;
    private final String emailCliente;
    private final Scanner in;
    private final PrintStream out;

    // mi faccio passare tutto da fuori, anche lo Scanner: così questa classe non crea niente da sola
    // e in una prova posso darle un input finto
    public OrdinaCliController(Supplier<OrdinaController> nuovoOrdine, String emailCliente,
                               Scanner in, PrintStream out) {
        if (nuovoOrdine == null) {
            throw new IllegalArgumentException("Ordine mancante");
        }
        if (emailCliente == null) {
            throw new IllegalArgumentException("Email cliente mancante");
        }
        if (in == null) {
            throw new IllegalArgumentException("Input mancante");
        }
        if (out == null) {
            throw new IllegalArgumentException("Output mancante");
        }
        this.nuovoOrdine = nuovoOrdine;
        this.emailCliente = emailCliente;
        this.in = in;
        this.out = out;
    }

    // ogni giro del while è un ordine nuovo, con un OrdinaController nuovo.
    // si ricomincia da capo solo se al momento di pagare il voucher non vale più:
    // con quel controller non si può più andare avanti, quindi lo butto e ne chiedo un altro
    public void avvia() {
        while (true) {
            OrdinaController controller = nuovoOrdine.get();
            controller.avviaOrdine(emailCliente);
            try {
                Optional<RicevutaBean> ricevuta = eseguiOrdine(controller);
                ricevuta.ifPresentOrElse(this::stampaRicevuta, () -> out.println("Ordine annullato."));
                return;
            } catch (VoucherNonValidoException e) {
                out.println(e.getMessage() + ": l'ordine riparte da capo.");
            }
        }
    }

    // mette in fila i passi dell'ordine: carrello, voucher, orario e pagamento.
    // se a un certo punto il cliente annulla, restituisco un Optional vuoto
    private Optional<RicevutaBean> eseguiOrdine(OrdinaController controller) throws VoucherNonValidoException {
        if (!componiCarrello(controller)) {
            return Optional.empty();
        }
        Optional<RiepilogoBean> riepilogo = chiediVoucher(controller, controller.preparaRiepilogo());
        if (riepilogo.isEmpty()) {
            return Optional.empty();
        }
        return conferma(controller, riepilogo.get());
    }

    // il cliente sceglie un panino e le sue aggiunte, e si continua finché non dice che ha finito.
    // restituisce false se annulla con 0
    private boolean componiCarrello(OrdinaController controller) {
        do {
            List<ProdottoBean> basi = controller.getProdottiBase();
            stampaElenco("Panini", basi);
            OptionalInt base = leggiScelta("Scegli il panino (0 = annulla): ", basi.size());
            if (base.isEmpty()) {
                return false;
            }
            List<ProdottoBean> aggiunte = controller.getAggiunte();
            stampaElenco("Aggiunte", aggiunte);
            Optional<List<String>> nomiAggiunte = leggiAggiunte(aggiunte);
            if (nomiAggiunte.isEmpty()) {
                return false;
            }
            String nomeBase = basi.get(base.getAsInt() - 1).getNome();
            ProdottoBean panino = controller.componiProdotto(new SceltaProdottoBean(nomeBase, nomiAggiunte.get()));
            out.println("Aggiunto: " + panino.getNome() + " - " + euro(panino.getPrezzoCentesimi()));
        } while (chiediSiNo("Vuoi un altro panino? (s/n): "));
        return true;
    }

    // mostra il riepilogo e chiede un voucher, che si può anche saltare.
    // se il codice è sbagliato lo dico e lo richiedo, senza far ripartire l'ordine
    private Optional<RiepilogoBean> chiediVoucher(OrdinaController controller, RiepilogoBean riepilogo) {
        while (true) {
            stampaRiepilogo(controller, riepilogo);
            String codice = chiedi("Codice voucher (Invio = nessuno, 0 = annulla): ");
            if (codice == null || codice.equals(ANNULLA)) {
                return Optional.empty();
            }
            if (codice.isBlank()) {
                return Optional.of(riepilogo);
            }
            OrdineBean dati = new OrdineBean();
            dati.setCodiceVoucher(codice);
            try {
                RiepilogoBean conSconto = controller.applicaVoucher(dati);
                out.println("Voucher applicato.");
                stampaRiepilogo(controller, conSconto);
                return Optional.of(conSconto);
            } catch (VoucherNonValidoException e) {
                out.println(e.getMessage());
            }
        }
    }

    // ultimo passo: il cliente sceglie l'orario e paga.
    // se nel frattempo l'orario è stato preso gli mostro quelli nuovi, se la carta viene rifiutata
    // gli chiedo se vuole riprovare. il voucher non valido invece non lo gestisco qui: lo lascio salire fino ad avvia()
    private Optional<RicevutaBean> conferma(OrdinaController controller, RiepilogoBean riepilogo)
            throws VoucherNonValidoException {
        RiepilogoBean attuale = riepilogo;
        while (true) {
            attuale = aggiornaSeScaduto(controller, attuale);
            Optional<LocalTime> orario = scegliOrario(attuale);
            if (orario.isEmpty()) {
                return Optional.empty();
            }
            if (controller.isRiepilogoScaduto()) {
                continue;   // ci ha messo troppo: torno su, ricalcolo e richiedo l'orario
            }
            OrdineBean dati = new OrdineBean();
            dati.setOrarioScelto(orario.get());
            try {
                return Optional.of(controller.confermaOrdine(dati));
            } catch (OrarioRitiroNonValidoException e) {
                out.println(e.getMessage() + ": ecco gli orari aggiornati.");
                attuale = controller.preparaRiepilogo();
            } catch (PagamentoRifiutatoException e) {
                out.println(e.getMessage());
                if (!chiediSiNo("Vuoi riprovare il pagamento? (s/n): ")) {
                    return Optional.empty();
                }
            }
        }
    }

    // Dopo 5 minuti gli orari non valgono più -> ricalcolo degli orari
    private RiepilogoBean aggiornaSeScaduto(OrdinaController controller, RiepilogoBean riepilogo) {
        if (!controller.isRiepilogoScaduto()) {
            return riepilogo;
        }
        int minuti = controller.getMinutiValiditaRiepilogo();
        out.println("Sono passati " + minuti + " minuti: ecco gli orari aggiornati.");
        return controller.preparaRiepilogo();
    }


    // mostra gli orari numerati: con Invio si prende quello proposto, con un numero uno della lista
    private Optional<LocalTime> scegliOrario(RiepilogoBean riepilogo) {
        List<LocalTime> orari = riepilogo.getOrariSelezionabili();
        out.println("Orari di ritiro:");
        for (int i = 0; i < orari.size(); i++) {
            out.println("  " + (i + 1) + ") " + orari.get(i));
        }
        while (true) {
            String riga = chiedi("Scegli l'orario (Invio = " + riepilogo.getOrarioProposto() + ", 0 = annulla): ");
            if (riga == null || riga.trim().equals(ANNULLA)) {
                return Optional.empty();
            }
            if (riga.isBlank()) {
                return Optional.of(riepilogo.getOrarioProposto());
            }
            OptionalInt numero = numeroTra(riga, orari.size());
            if (numero.isPresent()) {
                return Optional.of(orari.get(numero.getAsInt() - 1));
            }
            out.println("Scrivi un numero tra 1 e " + orari.size());
        }
    }

    // legge le aggiunte scritte come "1,3". Invio vuol dire nessuna aggiunta, che non è la stessa cosa di annullare
    private Optional<List<String>> leggiAggiunte(List<ProdottoBean> aggiunte) {
        while (true) {
            String riga = chiedi("Aggiunte, separate da virgola (Invio = nessuna, 0 = annulla): ");
            if (riga == null || riga.trim().equals(ANNULLA)) {
                return Optional.empty();
            }
            if (riga.isBlank()) {
                return Optional.of(List.of());
            }
            Optional<List<String>> nomi = convertiAggiunte(riga, aggiunte);
            if (nomi.isPresent()) {
                return nomi;
            }
            out.println("Scrivi numeri tra 1 e " + aggiunte.size() + ", per esempio 1,3");
        }
    }

    // trasforma "1,3" nei nomi delle aggiunte. se anche un solo numero è sbagliato butto via tutta la riga
    private static Optional<List<String>> convertiAggiunte(String riga, List<ProdottoBean> aggiunte) {
        List<String> nomi = new ArrayList<>();
        for (String pezzo : riga.split(",")) {
            OptionalInt numero = numeroTra(pezzo, aggiunte.size());
            if (numero.isEmpty()) {
                return Optional.empty();
            }
            nomi.add(aggiunte.get(numero.getAsInt() - 1).getNome());
        }
        return Optional.of(nomi);
    }

    // chiede un numero finché non ne arriva uno valido. vuoto se il cliente annulla o se l'input finisce
    private OptionalInt leggiScelta(String domanda, int massimo) {
        while (true) {
            String riga = chiedi(domanda);
            if (riga == null || riga.trim().equals(ANNULLA)) {
                return OptionalInt.empty();
            }
            OptionalInt numero = numeroTra(riga, massimo);
            if (numero.isPresent()) {
                return numero;
            }
            out.println("Scrivi un numero tra 1 e " + massimo);
        }
    }

    // domanda sì/no: accetta solo s o n. se l'input finisce la prendo come un no
    private boolean chiediSiNo(String domanda) {
        while (true) {
            String riga = chiedi(domanda);
            if (riga == null) {
                return false;
            }
            String risposta = riga.trim().toLowerCase(Locale.ROOT);
            if (risposta.equals("s")) {
                return true;
            }
            if (risposta.equals("n")) {
                return false;
            }
            out.println("Rispondi s oppure n");
        }
    }

    // "2" diventa 2, ma solo se sta tra 1 e massimo. lettere o numeri fuori elenco danno un risultato vuoto
    private static OptionalInt numeroTra(String testo, int massimo) {
        try {
            int numero = Integer.parseInt(testo.trim());
            return numero >= 1 && numero <= massimo ? OptionalInt.of(numero) : OptionalInt.empty();
        } catch (NumberFormatException e) {
            return OptionalInt.empty();
        }
    }

    // stampa i prodotti numerati da 1, con prezzo e minuti di preparazione
    private void stampaElenco(String titolo, List<ProdottoBean> prodotti) {
        out.println(titolo + ":");
        for (int i = 0; i < prodotti.size(); i++) {
            ProdottoBean p = prodotti.get(i);
            out.println("  " + (i + 1) + ") " + p.getNome() + " - " + euro(p.getPrezzoCentesimi())
                    + " (" + p.getTempoMinuti() + " min)");
        }
    }

    // il carrello lo chiedo al controller, mentre sconto e totale li prendo dal riepilogo
    private void stampaRiepilogo(OrdinaController controller, RiepilogoBean riepilogo) {
        out.println("Il tuo ordine:");
        for (ProdottoBean p : controller.getCarrello()) {
            out.println("  - " + p.getNome() + " - " + euro(p.getPrezzoCentesimi()));
        }
        if (riepilogo.getScontoCentesimi() > 0) {
            out.println("Sconto: -" + euro(riepilogo.getScontoCentesimi()));
        }
        out.println("Totale: " + euro(riepilogo.getTotaleCentesimi()));
    }

    // stampa la ricevuta quando l'ordine è confermato e pagato
    private void stampaRicevuta(RicevutaBean ricevuta) {
        out.println("Ordine n. " + ricevuta.getNumero() + " confermato! Ritiro alle " + ricevuta.getOrarioRitiro()
                + ", totale " + euro(ricevuta.getTotaleCentesimi()) + " (" + ricevuta.getStato() + ")");
    }

    // stampa la domanda e legge una riga. se l'input è finito restituisce null invece di lanciare un'eccezione
    private String chiedi(String domanda) {
        out.print(domanda);
        return in.hasNextLine() ? in.nextLine() : null;
    }
}
