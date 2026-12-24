package it.uniroma2.smashslot.view.gui;

import it.uniroma2.smashslot.bean.ProdottoBean;
import it.uniroma2.smashslot.bean.SceltaProdottoBean;
import it.uniroma2.smashslot.controller.OrdinaController;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;

import java.util.ArrayList;
import java.util.List;

import static it.uniroma2.smashslot.view.Formattatore.euro;

// Prima schermata dell'ordine: il cliente compone i panini e vede il carrello.
public final class CarrelloGuiController {
    // valore che JavaFX restituisce quando nella lista non è selezionato niente
    private static final int NESSUNA_RIGA = -1;

    private final Navigatore navigatore;
    private final OrdinaController ordinaController;
    private final String emailCliente;

    private List<ProdottoBean> panini;
    private List<ProdottoBean> aggiunte;
    private final List<CheckBox> caselle = new ArrayList<>();

    @FXML
    private ListView<String> listaPanini;
    @FXML
    private VBox riquadroAggiunte;
    @FXML
    private ListView<String> listaCarrello;
    @FXML
    private Label messaggio;

    public CarrelloGuiController(Navigatore navigatore, OrdinaController ordinaController, String emailCliente) {
        if (navigatore == null) {
            throw new IllegalArgumentException("Navigatore mancante");
        }
        if (ordinaController == null) {
            throw new IllegalArgumentException("Ordine mancante");
        }
        if (emailCliente == null) {
            throw new IllegalArgumentException("Email cliente mancante");
        }
        this.navigatore = navigatore;
        this.ordinaController = ordinaController;
        this.emailCliente = emailCliente;
    }

    // Apertura della schermata
    @FXML
    public void initialize() {
        ordinaController.avviaOrdine(emailCliente);
        mostraPanini();
        mostraAggiunte();
    }

    private void mostraPanini() {
        panini = ordinaController.getProdottiBase();
        for (ProdottoBean panino : panini) {
            String riga = descrivi(panino);
            listaPanini.getItems().add(riga);
        }
    }

    private void mostraAggiunte() {
        aggiunte = ordinaController.getAggiunte();
        for (ProdottoBean aggiunta : aggiunte) {
            String testo = descrivi(aggiunta);
            CheckBox casella = new CheckBox(testo);
            caselle.add(casella);                         // per rileggerla dopo
            riquadroAggiunte.getChildren().add(casella);  // per vederla a schermo
        }
    }

    // I due pulsanti
    // parte quando si preme "Aggiungi al carrello"
    @FXML
    private void aggiungi() {
        // Panino scelto
        int riga = listaPanini.getSelectionModel().getSelectedIndex();
        if (riga == NESSUNA_RIGA) {
            messaggio.setText("Scegli un panino dalla lista");
            return;
        }
        ProdottoBean paninoScelto = panini.get(riga);
        String nomePanino = paninoScelto.getNome();

        // Aggiunte scelte
        List<String> nomiAggiunte = leggiAggiunte();

        // Passaggio al controller applicativo
        SceltaProdottoBean scelta = new SceltaProdottoBean(nomePanino, nomiAggiunte);
        ProdottoBean paninoComposto = ordinaController.componiProdotto(scelta);

        // Aggiornamento della schermata
        messaggio.setText("Aggiunto: " + paninoComposto.getNome());
        aggiornaCarrello();
        pulisciScelta();
    }

    // parte quando si preme "Annulla ordine": il navigatore ne apre uno nuovo
    @FXML
    private void annulla() {
        navigatore.mostraOrdine(emailCliente);
    }

    //Metodi di supporto
    // i nomi delle aggiunte con la casella spuntata
    private List<String> leggiAggiunte() {
        List<String> nomi = new ArrayList<>();
        for (int i = 0; i < caselle.size(); i++) {
            CheckBox casella = caselle.get(i);
            if (casella.isSelected()) {
                ProdottoBean aggiunta = aggiunte.get(i);
                nomi.add(aggiunta.getNome());
            }
        }
        return nomi;
    }

    // il carrello vero sta in OrdinaController: qui lo rileggo e lo ridisegno
    private void aggiornaCarrello() {
        listaCarrello.getItems().clear();
        List<ProdottoBean> carrello = ordinaController.getCarrello();
        for (ProdottoBean panino : carrello) {
            String riga = descrivi(panino);
            listaCarrello.getItems().add(riga);
        }
    }

    // toglie la selezione e le spunte, così si può comporre un altro panino
    private void pulisciScelta() {
        listaPanini.getSelectionModel().clearSelection();
        for (CheckBox casella : caselle) {
            casella.setSelected(false);
        }
    }

    // esempio: "Smash Classic - 5,00 € (10 min)"
    private static String descrivi(ProdottoBean prodotto) {
        String nome = prodotto.getNome();
        String prezzo = euro(prodotto.getPrezzoCentesimi());
        int minuti = prodotto.getTempoMinuti();
        return nome + " - " + prezzo + " (" + minuti + " min)";
    }

    // parte quando si preme "Vai al riepilogo"
    @FXML
    private void vaiAlRiepilogo() {
        List<ProdottoBean> carrello = ordinaController.getCarrello();
        if (carrello.isEmpty()) {
            messaggio.setText("Il carrello è vuoto: aggiungi almeno un panino");
            return;
        }
        navigatore.mostraRiepilogo(ordinaController, emailCliente);
    }
}