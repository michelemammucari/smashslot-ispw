package it.uniroma2.smashslot.view.gui;

import it.uniroma2.smashslot.bean.CredenzialiBean;
import it.uniroma2.smashslot.bean.UtenteBean;
import it.uniroma2.smashslot.controller.LoginController;
import it.uniroma2.smashslot.exception.CredenzialiNonValideException;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

// Controller grafico del login in JavaFX: stessi passi di LoginCliController, ma legge dai campi della finestra
public final class LoginGuiController {
    private static final int TENTATIVI_MASSIMI = 3;

    private final LoginController loginController;
    private final Navigatore navigatore;
    private int falliti;

    @FXML
    private TextField campoEmail;
    @FXML
    private PasswordField campoPassword;
    @FXML
    private Button pulsanteAccedi;
    @FXML
    private Label messaggio;

    public LoginGuiController(Navigatore navigatore) {
        if (navigatore == null) {
            throw new IllegalArgumentException("Navigatore mancante");
        }
        this.loginController = new LoginController();
        this.navigatore = navigatore;
    }

    // parte quando si preme "Accedi" (o Invio)
    @FXML
    private void accedi() {
        // controllo sintattico: lo fa il bean
        CredenzialiBean credenziali;
        try {
            credenziali = new CredenzialiBean(campoEmail.getText(), campoPassword.getText());
        } catch (IllegalArgumentException e) {
            messaggio.setText(e.getMessage());
            return; // non conta come tentativo, come nella CLI
        }

        // controllo semantico: lo fa il controller applicativo
        try {
            UtenteBean utente = loginController.accedi(credenziali);
            navigatore.dopoAccesso(utente);
        } catch (CredenzialiNonValideException e) {
            falliti++;
            campoPassword.clear();
            if (falliti < TENTATIVI_MASSIMI) {
                messaggio.setText(e.getMessage() + " (tentativi rimasti: " + (TENTATIVI_MASSIMI - falliti) + ")");
            } else {
                messaggio.setText("Troppi tentativi falliti.");
                campoEmail.setDisable(true);
                campoPassword.setDisable(true);
                pulsanteAccedi.setDisable(true);
            }
        }
    }
}