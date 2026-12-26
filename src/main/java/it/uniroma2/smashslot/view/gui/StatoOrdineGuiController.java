package it.uniroma2.smashslot.view.gui;

import it.uniroma2.smashslot.bean.RicevutaBean;
import it.uniroma2.smashslot.controller.OrdinaController;
import it.uniroma2.smashslot.observer.Osservatore;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.time.LocalTime;
import java.util.Objects;

import static it.uniroma2.smashslot.view.Formattatore.euro;

public final class StatoOrdineGuiController implements Osservatore, SchermataChiudibile {
    // Mostra la ricevuta e avvisa il cliente quando l'ordine è pronto
    private static final String STATO_PRONTO = "PRONTO";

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
    @FXML
    private Label avviso;

    public StatoOrdineGuiController(Navigatore navigatore, OrdinaController ordinaController, String emailCliente) {
        this.navigatore = Objects.requireNonNull(navigatore, "Navigatore mancante");
        this.ordinaController = Objects.requireNonNull(ordinaController, "Ordine mancante");
        this.emailCliente = Objects.requireNonNull(emailCliente, "Email cliente mancante");
    }

    @FXML
    public void initialize() {
        mostraRicevuta();
        ordinaController.aggiungiOsservatore(this);
    }

    @Override
    public void aggiorna() {
        mostraRicevuta();
    }

    // chiamato dal navigatore quando si cambia schermata o si chiude la finestra
    @Override
    public void chiudi() {
        ordinaController.rimuoviOsservatore(this);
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
        if (STATO_PRONTO.equals(statoOrdine)) {
            avviso.setText("L'ordine n. " + numeroOrdine + " è pronto: puoi ritirarlo!");   // FR-5
        }
    }

    // un ordine nuovo per lo stesso cliente
    @FXML
    private void nuovoOrdine() {
        navigatore.apriAltroOrdine(emailCliente);
    }
}
