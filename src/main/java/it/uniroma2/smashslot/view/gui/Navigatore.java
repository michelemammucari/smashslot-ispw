package it.uniroma2.smashslot.view.gui;

import it.uniroma2.smashslot.bean.UtenteBean;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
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
    private final Supplier<OrdinaController> nuovoOrdine;

    public Navigatore(Stage finestra, Supplier<OrdinaController> nuovoOrdine) {
        if (finestra == null) {
            throw new IllegalArgumentException("Finestra mancante");
        }
        if (nuovoOrdine == null) {
            throw new IllegalArgumentException("Ordine mancante");
        }
        this.finestra = finestra;
        this.nuovoOrdine = nuovoOrdine;
    }

    // la prima schermata del programma
    public void mostraLogin() {
        mostra("login.fxml", new LoginGuiController(this), "accesso");
    }

    // il cliente va all'ordine, gli altri ruoli vedono un avviso
    void dopoAccesso(UtenteBean utente) {
        String ruolo = utente.getRuolo();
        if (RUOLO_CLIENTE.equals(ruolo)) {
            String email = utente.getEmail();
            mostraOrdine(email);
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

    // cuoco e gestore non hanno ancora una schermata: li avviso, come fa la CLI
    private void mostraAvviso(UtenteBean utente) {
        Label avviso = new Label("Benvenuto, " + utente.getNome() + "! Schermata "
                + utente.getRuolo().toLowerCase(Locale.ROOT) + " non ancora disponibile.");
        finestra.setScene(new Scene(new StackPane(avviso), 480, 320));
    }

    // carica il file FXML, gli collega il controller grafico già creato e lo mette nella finestra
    private void mostra(String fileFxml, Object controllerGrafico, String titolo) {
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
    }

    void mostraStatoOrdine(OrdinaController ordinaController, String emailCliente) {
        StatoOrdineGuiController statoOrdine = new StatoOrdineGuiController(this, ordinaController, emailCliente);
        mostra("statoOrdine.fxml", statoOrdine, "il tuo ordine");
    }
}