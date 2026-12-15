package modello;

import java.util.ArrayList;

public class Ordine {
    private int idOrdine;
    private int idTavolo;
    private String noteAggiuntive;
    private ArrayList<RigaOrdine> righeOrdine;

    public Ordine(int ido, int idt, String n, ArrayList<RigaOrdine> a){
        idOrdine = ido;
        idTavolo=idt;
        noteAggiuntive = n;
        righeOrdine = a;
    }

    public ArrayList<RigaOrdine> getRigheOrdine() {
        return righeOrdine;
    }

    public int getIdOrdine() {
        return idOrdine;
    }

    public int getIdTavolo() {
        return idTavolo;
    }

    public String getNoteAggiuntive() {
        return noteAggiuntive;
    }

    public void setIdOrdine(int idOrdine) {
        this.idOrdine = idOrdine;
    }

    public void setIdTavolo(int idTavolo) {
        this.idTavolo = idTavolo;
    }

    public void setNoteAggiuntive(String noteAggiuntive) {
        this.noteAggiuntive = noteAggiuntive;
    }

    public void setRigheOrdine(ArrayList<RigaOrdine> righeOrdine) {
        this.righeOrdine = righeOrdine;
    }

    public double getTotale() {
        double tot = 0.0;
        for (RigaOrdine r : righeOrdine) {
            tot += r.getSubtotale();
        }
        return tot;
    }
}
