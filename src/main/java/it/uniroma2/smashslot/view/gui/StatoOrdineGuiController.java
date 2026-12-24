package it.uniroma2.smashslot.view.gui;

import it.uniroma2.smashslot.bean.RicevutaBean;
import it.uniroma2.smashslot.controller.OrdinaController;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.time.LocalTime;
import java.util.Objects;

import static it.uniroma2.smashslot.view.Formattatore.euro;

public final class StatoOrdineGuiController {
    private final Navigatore navigatore;
    private final OrdinaController ordinaController;
    private final String emailCliente;

    @FXML
    private Label numero;
    @FXML
    private Label orarioRitiro;
    @FXML
    private Label totale;
    @FXML
    private Label stato;

    public StatoOrdineGuiController(Navigatore navigatore, OrdinaController ordinaController, String emailCliente) {
        this.navigatore = Objects.requireNonNull(navigatore, "Navigatore mancante");
        this.ordinaController = Objects.requireNonNull(ordinaController, "Ordine mancante");
        this.emailCliente = Objects.requireNonNull(emailCliente, "Email cliente mancante");
    }

    @FXML
    public void initialize() {
        mostraRicevuta();
    }

    private void mostraRicevuta() {
        RicevutaBean ricevuta = ordinaController.leggiRicevuta();
        int numeroOrdine = ricevuta.getNumero();
        LocalTime orario = ricevuta.getOrarioRitiro();
        int centesimiTotale = ricevuta.getTotaleCentesimi();
        String prezzo = euro(centesimiTotale);
        String statoOrdine = ricevuta.getStato();

        numero.setText("Ordine n. " + numeroOrdine + " confermato!");
        orarioRitiro.setText("Ritiro alle " + orario);
        totale.setText("Totale pagato: " + prezzo);
        stato.setText("Stato: " + statoOrdine);
    }

    // un ordine nuovo per lo stesso cliente
    @FXML
    private void nuovoOrdine() {
        navigatore.mostraOrdine(emailCliente);
    }
}
