package it.uniroma2.smashslot.view.gui;

import it.uniroma2.smashslot.bean.OrdineCucinaBean;
import it.uniroma2.smashslot.controller.EvadiOrdineController;
import it.uniroma2.smashslot.exception.PersistenzaException;
import it.uniroma2.smashslot.observer.Osservatore;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

public class CodaCuocoGuiController implements Osservatore, SchermataChiudibile {
    // Schermata del cuoco: mostra la coda e si aggiorna da sola quando la cucina avvisa

    private static final String STATO_IN_CODA = "IN_CODA";

    private final Navigatore navigatore;
    private final EvadiOrdineController evadiOrdineController;
    private List<OrdineCucinaBean> coda = List.of();

    @FXML
    private ListView<String> listaCoda;
    @FXML
    private Button pulsanteAvanza;
    @FXML
    private Label messaggio;

    public CodaCuocoGuiController(Navigatore navigatore, EvadiOrdineController evadiOrdineController) {
        this.navigatore = Objects.requireNonNull(navigatore, "Navigatore mancante");
        this.evadiOrdineController = Objects.requireNonNull(evadiOrdineController, "Controller della coda mancante");
    }

    @FXML
    public void initialize() {
        coda = evadiOrdineController.getCoda();
        mostraCoda();
        evadiOrdineController.aggiungiOsservatore(this);
    }

    // chiamato dalla cucina quando arriva un ordine o ne avanza uno
    @Override
    public void aggiorna() {
        int ordiniPrima = coda.size();
        coda = evadiOrdineController.getCoda();
        int ordiniAdesso = coda.size();
        if (ordiniAdesso > ordiniPrima) {
            avvisaNuovoOrdine();
        }
        mostraCoda();
    }

    // numero, prodotti e orario di ritiro del nuovo ordine, che è l'ultimo della coda
    private void avvisaNuovoOrdine() {
        int ultimaPosizione = coda.size() - 1;
        OrdineCucinaBean nuovo = coda.get(ultimaPosizione);
        String riga = descrivi(nuovo);
        messaggio.setText("Nuovo ordine! " + riga);
    }

    private void mostraCoda() {
        ObservableList<String> righe = listaCoda.getItems();
        righe.clear();
        for (OrdineCucinaBean ordine : coda) {
            String riga = descrivi(ordine);
            String stato = ordine.getStato();
            righe.add(riga + " (" + stato + ")");
        }
        aggiornaPulsante();
    }

    // il pulsante riguarda sempre il primo ordine, l'unico che può avanzare
    private void aggiornaPulsante() {
        if (coda.isEmpty()) {
            pulsanteAvanza.setText("Nessun ordine");
            pulsanteAvanza.setDisable(true);
            return;
        }
        pulsanteAvanza.setDisable(false);
        OrdineCucinaBean primo = coda.get(0);
        String stato = primo.getStato();
        if (STATO_IN_CODA.equals(stato)) {
            pulsanteAvanza.setText("Avvia preparazione");
        } else {
            pulsanteAvanza.setText("Segna pronto");
        }
    }
    @FXML
    private void esci() {
        navigatore.mostraLogin();
    }

    //avanza() fa partire l'avviso della cucina, che chiama aggiorna()
    @FXML
    private void avanza() {
        OrdineCucinaBean primo = coda.get(0);
        int numero = primo.getNumero();
        messaggio.setText("");
        try {
            evadiOrdineController.avanza(numero);
        } catch (PersistenzaException e) {
            // l'ordine è avanzato solo in memoria: nel database resta com'era
            String motivo = e.getMessage();
            messaggio.setText(motivo);
        }
    }

    // chiamato dal navigatore quando si cambia schermata o si chiude la finestra
    @Override
    public void chiudi() {
        evadiOrdineController.rimuoviOsservatore(this);
    }

    private static String descrivi(OrdineCucinaBean ordine) {
        int numero = ordine.getNumero();
        LocalTime orario = ordine.getOrarioRitiro();
        List<String> nomi = ordine.getProdotti();
        String prodotti = String.join(", ", nomi);
        return "n. " + numero + " - ritiro " + orario + " - " + prodotti;
    }
}
