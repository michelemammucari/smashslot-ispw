package it.uniroma2.smashslot.view.gui;

import it.uniroma2.smashslot.bean.CredenzialiBean;
import it.uniroma2.smashslot.bean.UtenteBean;
import it.uniroma2.smashslot.controller.LoginController;
import it.uniroma2.smashslot.exception.CredenzialiNonValideException;
import it.uniroma2.smashslot.exception.PersistenzaException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

// Controller grafico del login in JavaFX: stessi passi di LoginCliController, ma legge dai campi della finestra
public final class LoginGuiController {
    private final LoginController loginController;
    private final Navigatore navigatore;

    @FXML
    private TextField campoEmail;
    @FXML
    private PasswordField campoPassword;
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
        // controllo sintattico: bean
        CredenzialiBean credenziali;
        try {
            credenziali = new CredenzialiBean(campoEmail.getText(), campoPassword.getText());
        } catch (IllegalArgumentException e) {
            messaggio.setText(e.getMessage());
            return;
        }

        // controllo semantico: controller applicativo
        try {
            UtenteBean utente = loginController.accedi(credenziali);
            navigatore.dopoAccesso(utente);
        } catch (CredenzialiNonValideException e) {
            campoPassword.clear();
            messaggio.setText(e.getMessage());
        } catch (PersistenzaException e) {
            messaggio.setText(e.getMessage() + ": riprova tra poco");
        }
    }

    @FXML
    private void apriAltraFinestra() {
        navigatore.apriAltraFinestra();
    }
}