package org.example.server_project_fx_bisello_sassaro;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

public class HelloController {

    @FXML private ListView<Ordine> listaOrdini;

    @FXML
    public void initialize() {
        System.out.println("initialize avviato, lista = " + listaOrdini);

        new ServerCucina(5000, ordine -> {
            System.out.println("Arrivato al controller: " + ordine.testo());
            Platform.runLater(() -> {
                listaOrdini.getItems().add(ordine);
                System.out.println("Elementi in lista: " + listaOrdini.getItems().size());
                System.out.println("Scena: " + listaOrdini.getScene());
                System.out.println("Dimensioni: " + listaOrdini.getWidth() + " x " + listaOrdini.getHeight());
                System.out.println("Visibile: " + listaOrdini.isVisible());
                listaOrdini.setStyle("-fx-border-color: red; -fx-border-width: 4;");
            });
        }).avvia();

        Annuncio.avvia();
    }

    @FXML
    private void accetta() { rispondi(true); }

    @FXML
    private void rifiuta() { rispondi(false); }

    private void rispondi(boolean accettato) {
        Ordine o = listaOrdini.getSelectionModel().getSelectedItem();
        if (o == null) return;

        if (o.testo().startsWith("PAIR_REQ|")) {
            // richiesta di accoppiamento
            o.out().println(accettato ? "PAIR_OK" : "PAIR_NO");
        } else {
            // ordine normale
            String esito = accettato ? "ACCETTATO" : "RIFIUTATO";
            o.out().println(esito + ";" + o.testo());
        }
        listaOrdini.getItems().remove(o);
    }
}
