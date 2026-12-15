package org.example.server_project_fx_bisello_sassaro;

import ReteServer.GestoreCucina;
import ReteServer.RichiestaPairing;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloController {  //serve per collegare gli elementi grafici al codice

    @FXML private ListView<RichiestaPairing> listaRichieste;
    @FXML private Label lblStato;

    private Stage finestraOrdini;

    @FXML
    public void initialize() {  //viene chiamato appena carica l'fxml
        GestoreCucina gestore = GestoreCucina.getInstance();
        gestore.avvia();
        listaRichieste.setItems(gestore.getRichieste());
    }

    @FXML
    private void accetta() { rispondi(true); }

    @FXML
    private void rifiuta() { rispondi(false); }

    private void rispondi(boolean ok) {
        RichiestaPairing r = listaRichieste.getSelectionModel().getSelectedItem();//prende la richeista
        if (r == null) {
            lblStato.setText("Seleziona prima una richiesta.");
            return;
        }

        r.getSessione().setAccoppiato(ok);
        r.getSessione().inviaRiga(ok ? "PAIR_OK" : "PAIR_NO");

        if (ok) {
            lblStato.setText("Accoppiato: " + r.getSessione().getNomeTablet());
        } else {
            r.getSessione().chiudi();
            lblStato.setText("Richiesta rifiutata.");
        }
        GestoreCucina.getInstance().getRichieste().remove(r);
    }

    @FXML
    private void apriOrdini() {  //apre la finestra degli ordini
        if (finestraOrdini != null && finestraOrdini.isShowing()) {
            finestraOrdini.toFront();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ordini.fxml"));
            finestraOrdini = new Stage();
            finestraOrdini.setTitle("Ordini");
            finestraOrdini.setScene(new Scene(loader.load()));
            finestraOrdini.show();
        } catch (IOException e) {
            lblStato.setText("Impossibile aprire gli ordini: " + e.getMessage());
        }
    }
}