package it.uniroma2.smashslot.dao.db;

import it.uniroma2.smashslot.dao.memoria.CatalogoDaoMemoria;
import it.uniroma2.smashslot.exception.PersistenzaException;
import it.uniroma2.smashslot.model.Aggiunta;
import it.uniroma2.smashslot.model.ProdottoBase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Legge il menù dalle tabelle prodotto_base e aggiunta
public final class CatalogoDaoDb extends CatalogoDaoMemoria {
    // senza ORDER BY l'ordine delle righe non è garantito
    private static final String PRODOTTI_BASE =
            "SELECT nome, prezzo_centesimi, tempo_minuti FROM prodotto_base ORDER BY nome";
    private static final String AGGIUNTE =
            "SELECT nome, prezzo_centesimi, tempo_minuti FROM aggiunta ORDER BY nome";

    @Override
    protected List<ProdottoBase> caricaProdottiBase() {
        List<ProdottoBase> prodotti = new ArrayList<>();
        try {
            Connection connessione = ConnessioneDb.getInstance().getConnessione();
            try (PreparedStatement comando = connessione.prepareStatement(PRODOTTI_BASE);
                 ResultSet righe = comando.executeQuery()) {
                while (righe.next()) {
                    String nome = righe.getString("nome");
                    int prezzo = righe.getInt("prezzo_centesimi");
                    int tempo = righe.getInt("tempo_minuti");
                    prodotti.add(new ProdottoBase(nome, prezzo, tempo));
                }
            }
        } catch (SQLException e) {
            throw new PersistenzaException("Lettura dei prodotti non riuscita", e);
        }
        return prodotti;
    }

    @Override
    protected List<Aggiunta> caricaAggiunte() {
        List<Aggiunta> aggiunte = new ArrayList<>();
        try {
            Connection connessione = ConnessioneDb.getInstance().getConnessione();
            try (PreparedStatement comando = connessione.prepareStatement(AGGIUNTE);
                 ResultSet righe = comando.executeQuery()) {
                while (righe.next()) {
                    String nome = righe.getString("nome");
                    int prezzo = righe.getInt("prezzo_centesimi");
                    int tempo = righe.getInt("tempo_minuti");
                    aggiunte.add(new Aggiunta(nome, prezzo, tempo));
                }
            }
        } catch (SQLException e) {
            throw new PersistenzaException("Lettura delle aggiunte non riuscita", e);
        }
        return aggiunte;
    }
}
