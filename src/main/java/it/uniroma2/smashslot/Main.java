package it.uniroma2.smashslot;

import it.uniroma2.smashslot.bean.UtenteBean;
import it.uniroma2.smashslot.configurazione.Configurazione;
import it.uniroma2.smashslot.controller.EvadiOrdineController;
import it.uniroma2.smashslot.controller.OrdinaController;
import it.uniroma2.smashslot.dao.factory.DaoFactory;
import it.uniroma2.smashslot.exception.PersistenzaException;
import it.uniroma2.smashslot.model.Cucina;
import it.uniroma2.smashslot.model.Ruolo;
import it.uniroma2.smashslot.pagamento.PagamentoSimulatoAdapter;
import it.uniroma2.smashslot.pagamento.ServizioPagamento;
import it.uniroma2.smashslot.pagamento.gateway.GatewayPagamentoSimulato;
import it.uniroma2.smashslot.view.TipoInterfaccia;
import it.uniroma2.smashslot.view.cli.LoginCliController;
import it.uniroma2.smashslot.view.cli.OrdinaCliController;
import it.uniroma2.smashslot.view.gui.Navigatore;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Supplier;

// Punto di partenza del programma. Qui creo una volta sola gli oggetti che servono a tutti
// (cucina, pagamento, orologio) e li passo alle schermate: nessuno se li va a prendere da solo
public final class Main {
    // il cliente può scegliere il ritiro fino a un'ora dopo il primo orario libero
    private static final int FINESTRA_PRENOTAZIONE_MINUTI = 60;
    // la carta finta rifiuta i pagamenti sopra i 50 €, così si può provare anche il rifiuto
    private static final BigDecimal PLAFOND_CARTA = new BigDecimal("50.00");
    private static final String CHIAVE_INTERFACCIA = "interfaccia";

    private Main() {
        // serve solo a far partire il programma, non ha senso crearne un oggetto
    }

    public static void main(String[] args) {
        PrintStream out = System.out;
        // prima di tutto leggo il file di configurazione: se è sbagliato avviso e mi fermo
        Optional<TipoInterfaccia> interfaccia = leggiConfigurazione(out);
        if (interfaccia.isEmpty()) {
            return;
        }

        // quando il programma finisce, in qualunque modo, chiudo la connessione
        Thread chiusura = new Thread(() -> DaoFactory.getInstance().chiudi());
        Runtime.getRuntime().addShutdownHook(chiusura);

        // la cucina è una sola e la coda è condivisa da tutti gli ordini
        Cucina cucina = new Cucina(FINESTRA_PRENOTAZIONE_MINUTI);

        EvadiOrdineController evadiOrdine = new EvadiOrdineController(cucina);
        boolean codaPronta = ricaricaCoda(evadiOrdine, out);
        if (!codaPronta) {
            return;
        }

        ServizioPagamento pagamento = new PagamentoSimulatoAdapter(new GatewayPagamentoSimulato(PLAFOND_CARTA));
        Clock orologio = Clock.systemDefaultZone();
        // non passo un controller ma il modo di crearne uno: ogni ordine ne vuole uno nuovo,
        // e la schermata non deve sapere niente di cucina e pagamento
        Supplier<OrdinaController> nuovoOrdine = () -> new OrdinaController(cucina, pagamento, orologio);

        if (interfaccia.get() == TipoInterfaccia.GUI) {
            avviaGui(nuovoOrdine, evadiOrdine);
        } else {
            avviaCli(nuovoOrdine, out);
        }
    }

    // persistenza e interfaccia: se una delle due è sbagliata, o il database non risponde, stampo il motivo invece dello stack trace
    private static Optional<TipoInterfaccia> leggiConfigurazione(PrintStream out) {
        try {
            DaoFactory.getInstance();
            return Optional.of(Configurazione.leggiScelta(CHIAVE_INTERFACCIA, TipoInterfaccia.class));
        } catch (IllegalStateException | PersistenzaException e) {
            out.println("Avvio impossibile. " + e.getMessage());
            out.println("Controlla i file nella cartella config e riavvia.");
            return Optional.empty();
        }
    }

    // Gli ordini già in coda spostano in avanti gli orari di ritiro
    private static boolean ricaricaCoda(EvadiOrdineController evadiOrdine, PrintStream out) {
        try {
            evadiOrdine.ricaricaCoda();
            return true;
        } catch (IllegalStateException | PersistenzaException e) {
            out.println("Avvio impossibile. " + e.getMessage());
            return false;
        }
    }

    // avvia JavaFX e gli fa aprire la finestra del login; il programma finisce quando si chiude l'ultima finestra
    private static void avviaGui(Supplier<OrdinaController> nuovoOrdine, EvadiOrdineController evadiOrdine) {
        Platform.startup(() -> {
            Stage finestra = new Stage();
            Navigatore navigatore = new Navigatore(finestra, nuovoOrdine, evadiOrdine);
            navigatore.mostraLogin();
        });
    }

    private static void avviaCli(Supplier<OrdinaController> nuovoOrdine, PrintStream out) {
        // uno Scanner solo per tutto il programma, che passo alle schermate.
        // lo chiudo qui alla fine, perché chiuderlo vuol dire chiudere anche la tastiera
        try (Scanner in = new Scanner(System.in)) {
            Optional<UtenteBean> utente = new LoginCliController(in, out).avvia();
            // input finito: non c'è altro da fare
            if (utente.isEmpty()) {
                return;
            }
            if (Ruolo.CLIENTE.name().equals(utente.get().getRuolo())) {
                new OrdinaCliController(nuovoOrdine, utente.get().getEmail(), in, out).avvia();
            } else {
                // cuoco e gestore non hanno ancora una schermata: per ora li avviso e basta
                out.println("Schermata " + utente.get().getRuolo().toLowerCase(Locale.ROOT)
                        + " non ancora disponibile.");
            }
        } catch (PersistenzaException e) {
            out.println(e.getMessage() + ": avvisa il personale del chiosco.");
        }
    }
}