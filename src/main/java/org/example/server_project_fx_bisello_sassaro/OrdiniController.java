package org.example.server_project_fx_bisello_sassaro;

import Persistenza.Database;
import ReteServer.GestoreCucina;
import ReteServer.OrdineRicevuto;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import modello.Ordine;
import modello.RigaOrdine;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class OrdiniController {

    @FXML private TreeTableView<VoceTabella> tabellaOrdini;
    @FXML private TreeTableColumn<VoceTabella, String> colVoce;
    @FXML private TreeTableColumn<VoceTabella, String> colQuantita;
    @FXML private TreeTableColumn<VoceTabella, String> colPrezzo;
    @FXML private TreeTableColumn<VoceTabella, String> colSubtotale;
    @FXML private TreeTableColumn<VoceTabella, String> colTablet;
    @FXML private TreeTableColumn<VoceTabella, String> colNote;
    @FXML private Label lblEsito;

    @FXML
    public void initialize() {
        colVoce.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getValue().getVoce()));
        colQuantita.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getValue().getQuantita()));
        colPrezzo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getValue().getPrezzo()));
        colSubtotale.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getValue().getSubtotale()));
        colTablet.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getValue().getTablet()));
        colNote.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getValue().getNote()));

        tabellaOrdini.setShowRoot(false);

        GestoreCucina.getInstance().getOrdini().addListener(  //riprende la observable list e ricostruisce la table view
                (ListChangeListener<OrdineRicevuto>) c -> ricostruisci());
        ricostruisci();
    }

    private void ricostruisci() {
        // raggruppa per tavolo, ordinando i tavoli per numero
        Map<Integer, List<OrdineRicevuto>> perTavolo = new TreeMap<>();
        for (OrdineRicevuto o : GestoreCucina.getInstance().getOrdini()) {
            perTavolo.computeIfAbsent(o.getOrdine().getIdTavolo(), k -> new ArrayList<>()).add(o);
        }

        TreeItem<VoceTabella> radice = new TreeItem<>(new VoceTabella("", "", "", "", "", "", null));
        radice.setExpanded(true);

        for (Map.Entry<Integer, List<OrdineRicevuto>> e : perTavolo.entrySet()) {
            double totaleTavolo = 0;
            int pezziTavolo = 0;
            List<TreeItem<VoceTabella>> nodiOrdine = new ArrayList<>();

            for (OrdineRicevuto or : e.getValue()) {  //calcolo totale pezzi ordinati
                Ordine ordine = or.getOrdine();
                double totaleOrdine = 0;
                int pezziOrdine = 0;
                List<TreeItem<VoceTabella>> nodiRiga = new ArrayList<>();

                for (RigaOrdine r : ordine.getRigheOrdine()) {  //calcolo totale prezzo ordine
                    double prezzo = prezzoDi(r);
                    double sub = prezzo * r.getQuantita();
                    totaleOrdine += sub;
                    pezziOrdine += r.getQuantita();

                    nodiRiga.add(new TreeItem<>(new VoceTabella(
                            r.getPiatto().getNome(),
                            String.valueOf(r.getQuantita()),
                            euro(prezzo),
                            euro(sub),
                            "", "", or)));
                }

                String note = ordine.getNoteAggiuntive() == null ? "" : ordine.getNoteAggiuntive();  //aggiunge le note
                TreeItem<VoceTabella> nodoOrdine = new TreeItem<>(new VoceTabella(
                        "Ordine #" + ordine.getIdOrdine(),
                        String.valueOf(pezziOrdine),
                        "",
                        euro(totaleOrdine),
                        or.getSessione().getNomeTablet(),
                        note,
                        or));
                nodoOrdine.getChildren().addAll(nodiRiga);
                nodoOrdine.setExpanded(true);
                nodiOrdine.add(nodoOrdine);

                totaleTavolo += totaleOrdine;
                pezziTavolo += pezziOrdine;
            }

            TreeItem<VoceTabella> nodoTavolo = new TreeItem<>(new VoceTabella(  //crea l'oggetto
                    "Tavolo " + e.getKey(),
                    String.valueOf(pezziTavolo),
                    "",
                    euro(totaleTavolo),
                    "", "", null));
            nodoTavolo.getChildren().addAll(nodiOrdine);
            nodoTavolo.setExpanded(true);
            radice.getChildren().add(nodoTavolo);
        }

        tabellaOrdini.setRoot(radice);
    }

    private double prezzoDi(RigaOrdine r) {
        Double p = r.getPiatto().getPrezzoUnitario();
        return p == null ? 0.0 : p;
    }

    private String euro(double valore) {
        return String.format("%.2f €", valore);
    }

    @FXML
    private void accetta() { rispondi(true); }

    @FXML
    private void rifiuta() { rispondi(false); }

    private void rispondi(boolean ok) {
        TreeItem<VoceTabella> sel = tabellaOrdini.getSelectionModel().getSelectedItem();
        if (sel == null || sel.getValue().getOrdine() == null) {
            lblEsito.setText("Seleziona un ordine (o uno dei suoi piatti), non un tavolo.");
            return;
        }

        OrdineRicevuto o = sel.getValue().getOrdine();

        if (ok) {
            try {
                Database.getInstance().salvaOrdine(o.getOrdine());   // assegna l'ID
            } catch (SQLException e) {
                lblEsito.setText("Errore nel salvataggio: " + e.getMessage());
                return;   // l'ordine resta in lista
            }
        }

        boolean inviato = o.getSessione().inviaRisposta(ok ? "ACCETTATO" : "RIFIUTATO", o.getOrdine());
        lblEsito.setText(inviato
                ? (ok ? "Ordine accettato e salvato." : "Ordine rifiutato.")
                : "Il tablet non è più connesso: risposta non consegnata.");

        GestoreCucina.getInstance().getOrdini().remove(o);
    }
}