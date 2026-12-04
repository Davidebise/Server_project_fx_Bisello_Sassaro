package org.example.server_project_fx_bisello_sassaro;

import java.io.PrintWriter;

public class Ordine {
    private final String testo;
    private final PrintWriter out;

    public Ordine(String testo, PrintWriter out) {
        this.testo = testo;
        this.out = out;
    }

    public String testo() { return testo; }
    public PrintWriter out() { return out; }

    @Override
    public String toString() {
        return testo;
    }
}
