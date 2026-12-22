package it.uniroma2.smashslot.view.gui;

import it.uniroma2.smashslot.bean.UtenteBean;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Locale;

// Tiene la finestra e decide quale schermata mostrare:
// i controller grafici chiedono a lui di cambiare schermata
public final class Navigatore {
    private final Stage finestra;

    public Navigatore(Stage finestra) {
        if (finestra == null) {
            throw new IllegalArgumentException("Finestra mancante");
        }
        this.finestra = finestra;
    }

    // la prima schermata del programma
    public void mostraLogin() {
        mostra("login.fxml", new LoginGuiController(this), "accesso");
    }

    // per ora nessun ruolo ha una schermata dopo il login: lo dico, come fa la CLI
    void dopoAccesso(UtenteBean utente) {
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
            // il file fa parte del programma: se non si carica è un errore nostro, non dell'utente
            throw new UncheckedIOException("Schermata non caricabile: " + fileFxml, e);
        }
        finestra.setTitle("SmashSlot - " + titolo);
        finestra.show();
    }
}