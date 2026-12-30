package it.uniroma2.smashslot.view.gui;

import it.uniroma2.smashslot.bean.OrdineBean;
import it.uniroma2.smashslot.bean.ProdottoBean;
import it.uniroma2.smashslot.bean.RiepilogoBean;
import it.uniroma2.smashslot.controller.OrdinaController;
import it.uniroma2.smashslot.exception.OrarioRitiroNonValidoException;
import it.uniroma2.smashslot.exception.PagamentoRifiutatoException;
import it.uniroma2.smashslot.exception.PersistenzaException;
import it.uniroma2.smashslot.exception.VoucherNonValidoException;
import javafx.animation.PauseTransition;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.util.Duration;

import java.time.LocalTime;
import java.util.List;

import static it.uniroma2.smashslot.view.Formattatore.euro;

public final class RiepilogoGuiController implements SchermataChiudibile {
    private final Navigatore navigatore;
    private final OrdinaController ordinaController;
    private final String emailCliente;

    private final PauseTransition timer;   // scade dopo 5 minuti senza una scelta

    @FXML
    private ListView<String> listaProdotti;
    @FXML
    private Label sconto;
    @FXML
    private Label totale;
    @FXML
    private TextField campoVoucher;
    @FXML
    private ComboBox<LocalTime> sceltaOrario;
    @FXML
    private Button pulsanteConferma;
    @FXML
    private Label messaggio;

    public RiepilogoGuiController(Navigatore navigatore, OrdinaController ordinaController, String emailCliente) {
        if (navigatore == null) throw new NullPointerException("Navigatore mancante");
        if (ordinaController == null) throw new NullPointerException("Ordine mancante");
        if (emailCliente == null) throw new NullPointerException("Email cliente mancante");
        this.navigatore = navigatore;
        this.ordinaController = ordinaController;
        this.emailCliente = emailCliente;
        int minuti = ordinaController.getMinutiValiditaRiepilogo();
        this.timer = new PauseTransition(Duration.minutes(minuti));
        this.timer.setOnFinished(evento -> aggiornaOrari());
    }

    @FXML
    public void initialize() {
        mostraProdotti();
        RiepilogoBean riepilogo = ordinaController.preparaRiepilogo();   // il controller crea l'ordine e calcola gli orari
        mostraRiepilogo(riepilogo);
    }

    private void mostraProdotti() {
        List<ProdottoBean> carrello = ordinaController.getCarrello();
        ObservableList<String> righe = listaProdotti.getItems();
        for (ProdottoBean panino : carrello) {
            String nome = panino.getNome();
            int centesimi = panino.getPrezzoCentesimi();
            String prezzo = euro(centesimi);
            String riga = nome + " - " + prezzo;
            righe.add(riga);
        }
    }

    private void mostraRiepilogo(RiepilogoBean riepilogo) {
        mostraSconto(riepilogo);
        mostraTotale(riepilogo);
        mostraOrari(riepilogo);
        timer.playFromStart();   // orari nuovi: i 5 minuti ripartono
    }

    private void mostraSconto(RiepilogoBean riepilogo) {
        int centesimi = riepilogo.getScontoCentesimi();
        if (centesimi > 0) {
            String importo = euro(centesimi);
            sconto.setText("Sconto: -" + importo);
        } else {
            sconto.setText("Sconto: nessuno");
        }
    }

    private void mostraTotale(RiepilogoBean riepilogo) {
        int centesimi = riepilogo.getTotaleCentesimi();
        String importo = euro(centesimi);
        totale.setText("Totale: " + importo);
    }

    private void mostraOrari(RiepilogoBean riepilogo) {
        List<LocalTime> orari = riepilogo.getOrariSelezionabili();
        LocalTime orarioProposto = riepilogo.getOrarioProposto();
        LocalTime sceltaPrecedente = sceltaOrario.getValue();   // null la prima volta
        ObservableList<LocalTime> vociMenu = sceltaOrario.getItems();
        vociMenu.setAll(orari);
        if (sceltaPrecedente != null && orari.contains(sceltaPrecedente)) {
            sceltaOrario.setValue(sceltaPrecedente);   // vale ancora: non la cambio di nascosto
        } else {
            sceltaOrario.setValue(orarioProposto);
        }
    }

    //il cliente non ha scelto in tempo
    private void aggiornaOrari() {
        RiepilogoBean aggiornato = ordinaController.preparaRiepilogo();
        mostraRiepilogo(aggiornato);
        int minuti = ordinaController.getMinutiValiditaRiepilogo();
        messaggio.setText("Sono passati " + minuti + " minuti: ecco gli orari aggiornati");
    }

    // parte quando si preme "Applica" (o Invio nel campo del voucher)
    @FXML
    private void applicaVoucher() {
        // Codice scritto dal cliente
        String codice = campoVoucher.getText();
        OrdineBean dati = new OrdineBean();
        dati.setCodiceVoucher(codice);

        // Passaggio al controller applicativo
        try {
            RiepilogoBean aggiornato = ordinaController.applicaVoucher(dati);
            mostraRiepilogo(aggiornato);
            messaggio.setText("Voucher applicato");
        } catch (VoucherNonValidoException e) {
            String motivo = e.getMessage();
            messaggio.setText(motivo);
        } catch (PersistenzaException e) {
            String motivo = e.getMessage();
            messaggio.setText(motivo + ": riprova tra poco");
        }
    }

    // chiamato dal navigatore quando si cambia schermata o si chiude la finestra
    @Override
    public void chiudi() {
        timer.stop();
    }

    // parte quando si preme "Conferma e paga"
    @FXML
    private void conferma() {
        // Orario scelto dal cliente
        LocalTime orario = sceltaOrario.getValue();
        OrdineBean dati = new OrdineBean();
        dati.setOrarioScelto(orario);

        // Passaggio al controller applicativo
        try {
            ordinaController.confermaOrdine(dati);
            navigatore.mostraStatoOrdine(ordinaController, emailCliente);
        } catch (OrarioRitiroNonValidoException e) {
            // estensione 11a: propongo gli orari nuovi
            RiepilogoBean aggiornato = ordinaController.preparaRiepilogo();
            mostraRiepilogo(aggiornato);
            String motivo = e.getMessage();
            messaggio.setText(motivo + ": ecco gli orari aggiornati");
        } catch (PagamentoRifiutatoException e) {
            // estensione 13a: l'ordine è ancora da confermare, quindi può riprovare
            String motivo = e.getMessage();
            messaggio.setText(motivo + ": puoi riprovare o annullare l'ordine");
        } catch (VoucherNonValidoException e) {
            // questo ordine non può più andare avanti
            pulsanteConferma.setDisable(true);
            timer.stop();
            String motivo = e.getMessage();
            messaggio.setText(motivo + ": annulla l'ordine e ricomincia");
        } catch (PersistenzaException e) {
            // non so se il pagamento era già partito: meglio fermarsi che farlo pagare due volte
            pulsanteConferma.setDisable(true);
            timer.stop();
            String motivo = e.getMessage();
            messaggio.setText(motivo + ": avvisa il personale del chiosco");
        }
    }

    //il cliente rinuncia
    @FXML
    private void annulla() {
        navigatore.mostraOrdine(emailCliente);
    }
}
