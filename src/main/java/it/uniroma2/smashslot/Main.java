package it.uniroma2.smashslot;

import it.uniroma2.smashslot.bean.UtenteBean;
import it.uniroma2.smashslot.controller.OrdinaController;
import it.uniroma2.smashslot.dao.factory.DaoFactory;
import it.uniroma2.smashslot.model.Cucina;
import it.uniroma2.smashslot.model.Ruolo;
import it.uniroma2.smashslot.pagamento.PagamentoSimulatoAdapter;
import it.uniroma2.smashslot.pagamento.ServizioPagamento;
import it.uniroma2.smashslot.pagamento.gateway.GatewayPagamentoSimulato;
import it.uniroma2.smashslot.view.cli.LoginCliController;
import it.uniroma2.smashslot.view.cli.OrdinaCliController;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;

// Punto di partenza del programma. Qui creo una volta sola gli oggetti che servono a tutti
// (cucina, pagamento, orologio) e li passo alle schermate: nessuno se li va a prendere da solo
public final class Main {
    // il cliente può scegliere il ritiro fino a un'ora dopo il primo orario libero
    private static final int FINESTRA_PRENOTAZIONE_MINUTI = 60;
    // la carta finta rifiuta i pagamenti sopra i 50 €, così si può provare anche il rifiuto
    private static final BigDecimal PLAFOND_CARTA = new BigDecimal("50.00");

    private Main() {
        // serve solo a far partire il programma, non ha senso crearne un oggetto
    }

    public static void main(String[] args) {
        PrintStream out = System.out;
        // Prima di tutto controllo il file di configurazione.
        // se è sbagliato è inutile far partire il resto: avviso e mi fermo
        if (!persistenzaPronta(out)) {
            return;
        }
        // la cucina è una sola e la coda è condivisa da tutti gli ordini
        Cucina cucina = new Cucina(FINESTRA_PRENOTAZIONE_MINUTI);
        ServizioPagamento pagamento = new PagamentoSimulatoAdapter(new GatewayPagamentoSimulato(PLAFOND_CARTA));
        Clock orologio = Clock.systemDefaultZone();

        // uno Scanner solo per tutto il programma, che passo alle schermate.
        // lo chiudo qui alla fine, perché chiuderlo vuol dire chiudere anche la tastiera
        try (Scanner in = new Scanner(System.in)) {
            Optional<UtenteBean> utente = new LoginCliController(in, out).avvia();
            // login fallito o input finito: non c'è altro da fare
            if (utente.isEmpty()) {
                return;
            }
            if (Ruolo.CLIENTE.name().equals(utente.get().getRuolo())) {
                // non passo un controller ma il modo di crearne uno: ogni ordine ne vuole uno nuovo,
                // e la schermata non deve sapere niente di cucina e pagamento
                new OrdinaCliController(() -> new OrdinaController(cucina, pagamento, orologio),
                        utente.get().getEmail(), in, out).avvia();
            } else {
                // cuoco e gestore non hanno ancora una schermata: per ora li avviso e basta
                out.println("Schermata " + utente.get().getRuolo().toLowerCase(Locale.ROOT)
                        + " non ancora disponibile.");
            }
        }
    }

    // Chiedo subito la factory dei DAO, così legge il file di configurazione adesso.
    // se qualcosa non va (file mancante, valore sbagliato, persistenza non ancora pronta)
    // stampo il motivo invece dello stack trace e dico cosa fare
    private static boolean persistenzaPronta(PrintStream out) {
        try {
            DaoFactory.getInstance();
            return true;
        } catch (IllegalStateException e) {
            out.println("Avvio impossibile. " + e.getMessage());
            out.println("Correggi config/smashslot.properties e riavvia.");
            return false;
        }
    }
}