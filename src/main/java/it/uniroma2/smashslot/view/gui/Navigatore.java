package it.uniroma2.smashslot.view.gui;

import it.uniroma2.smashslot.bean.UtenteBean;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import it.uniroma2.smashslot.controller.EvadiOrdineController;
import it.uniroma2.smashslot.controller.OrdinaController;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.function.Supplier;

// Tiene la finestra e decide quale schermata mostrare:
// i controller grafici chiedono a lui di cambiare schermata
public final class Navigatore {
    private final Stage finestra;
    private static final String RUOLO_CLIENTE = "CLIENTE";
    private static final String RUOLO_CUOCO = "CUOCO";
    private static final double DISTANZA_FINESTRE = 40;
    private final Supplier<OrdinaController> nuovoOrdine;
    private final EvadiOrdineController evadiOrdineController;
    private SchermataChiudibile schermataAperta;   // null se la schermata non ha niente da chiudere

    public Navigatore(Stage finestra, Supplier<OrdinaController> nuovoOrdine,
                      EvadiOrdineController evadiOrdineController) {
        if (finestra == null) {
            throw new IllegalArgumentException("Finestra mancante");
        }
        if (nuovoOrdine == null) {
            throw new IllegalArgumentException("Ordine mancante");
        }
        if (evadiOrdineController == null) {
            throw new IllegalArgumentException("Controller della coda mancante");
        }
        this.finestra = finestra;
        this.nuovoOrdine = nuovoOrdine;
        this.evadiOrdineController = evadiOrdineController;
        finestra.setOnHidden(evento -> chiudiSchermata());   // la X della finestra
    }

    // la prima schermata del programma
    public void mostraLogin() {
        mostra("login.fxml", new LoginGuiController(this), "accesso");
    }

    // il cliente va all'ordine, il cuoco alla coda, il gestore vede un avviso
    void dopoAccesso(UtenteBean utente) {
        String ruolo = utente.getRuolo();
        if (RUOLO_CLIENTE.equals(ruolo)) {
            String email = utente.getEmail();
            mostraOrdine(email);
        } else if (RUOLO_CUOCO.equals(ruolo)) {
            mostraCoda();
        } else {
            mostraAvviso(utente);
        }
    }

    // ogni volta un OrdinaController nuovo: un'istanza per ogni ordine
    void mostraOrdine(String emailCliente) {
        OrdinaController ordinaController = nuovoOrdine.get();
        CarrelloGuiController carrello = new CarrelloGuiController(this, ordinaController, emailCliente);
        mostra("carrello.fxml", carrello, "nuovo ordine");
    }

    // il gestore non ha ancora una schermata: lo avviso, come fa la CLI
    private void mostraAvviso(UtenteBean utente) {
        Label avviso = new Label("Benvenuto, " + utente.getNome() + "! Schermata "
                + utente.getRuolo().toLowerCase(Locale.ROOT) + " non ancora disponibile.");
        finestra.setScene(new Scene(new StackPane(avviso), 480, 320));
    }

    // carica il file FXML, gli collega il controller grafico già creato e lo mette nella finestra
    private void mostra(String fileFxml, Object controllerGrafico, String titolo) {
        chiudiSchermata();   // prima saluto la schermata vecchia
        FXMLLoader loader = new FXMLLoader(Navigatore.class.getResource(fileFxml));
        loader.setController(controllerGrafico);
        try {
            Parent radice = loader.load();
            finestra.setScene(new Scene(radice));
        } catch (IOException e) {
            throw new UncheckedIOException("Schermata non caricabile: " + fileFxml, e);
        }
        finestra.setTitle("SmashSlot - " + titolo);
        finestra.sizeToScene(); // ogni schermata ha la sua misura
        finestra.show();
    }

    // mostra il riepilogo dell'ordine
    void mostraRiepilogo(OrdinaController ordinaController, String emailCliente) {
        RiepilogoGuiController riepilogo = new RiepilogoGuiController(this, ordinaController, emailCliente);
        mostra("riepilogo.fxml", riepilogo, "riepilogo");
        schermataAperta = riepilogo;   // così il timer si ferma quando si esce
    }

    void mostraStatoOrdine(OrdinaController ordinaController, String emailCliente) {
        StatoOrdineGuiController statoOrdine = new StatoOrdineGuiController(this, ordinaController, emailCliente);
        mostra("statoOrdine.fxml", statoOrdine, "il tuo ordine");
        schermataAperta = statoOrdine;
    }

    private void mostraCoda() {
        CodaCuocoGuiController coda = new CodaCuocoGuiController(this, evadiOrdineController);
        mostra("codaCuoco.fxml", coda, "cucina");
        schermataAperta = coda;
    }

    // per avere cliente e cuoco aperti insieme
    void apriAltraFinestra() {
        Navigatore altro = creaAltraFinestra();
        altro.mostraLogin();
    }

    // l'ordine nuovo va in un'altra finestra, così questa può ancora avvisare che il primo è pronto
    void apriAltroOrdine(String emailCliente) {
        Navigatore altro = creaAltraFinestra();
        altro.mostraOrdine(emailCliente);
    }

    // finestra nuova ma stessi controller, quindi stessa cucina
    private Navigatore creaAltraFinestra() {
        Stage altraFinestra = new Stage();
        altraFinestra.setX(finestra.getX() + DISTANZA_FINESTRE);   // spostata, per non coprire questa
        altraFinestra.setY(finestra.getY() + DISTANZA_FINESTRE);
        return new Navigatore(altraFinestra, nuovoOrdine, evadiOrdineController);
    }

    private void chiudiSchermata() {
        if (schermataAperta != null) {
            schermataAperta.chiudi();
            schermataAperta = null;
        }
    }
}
