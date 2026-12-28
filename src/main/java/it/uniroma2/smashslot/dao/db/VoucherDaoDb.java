package it.uniroma2.smashslot.dao.db;

import it.uniroma2.smashslot.dao.memoria.VoucherDaoMemoria;
import it.uniroma2.smashslot.exception.PersistenzaException;
import it.uniroma2.smashslot.model.Voucher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

// Legge e scrive i voucher nella tabella voucher
public final class VoucherDaoDb extends VoucherDaoMemoria {
    private static final String CERCA = "SELECT codice, sconto_centesimi, usato FROM voucher WHERE codice = ?";
    private static final String INSERISCI = "INSERT INTO voucher (codice, sconto_centesimi, usato) VALUES (?, ?, ?)";

    // solo "usato": l'utente dell'app non ha il permesso di cambiare lo sconto
    private static final String MODIFICA = "UPDATE voucher SET usato = ? WHERE codice = ?";

    @Override
    protected Optional<Voucher> carica(String codice) {
        try {
            Connection connessione = ConnessioneDb.getInstance().getConnessione();
            try (PreparedStatement comando = connessione.prepareStatement(CERCA)) {
                comando.setString(1, codice);
                return leggiVoucher(comando);
            }
        } catch (SQLException e) {
            throw new PersistenzaException("Lettura del voucher non riuscita", e);
        }
    }

    @Override
    protected void inserisci(Voucher voucher) {
        try {
            Connection connessione = ConnessioneDb.getInstance().getConnessione();
            try (PreparedStatement comando = connessione.prepareStatement(INSERISCI)) {
                comando.setString(1, voucher.getCodice());
                comando.setInt(2, voucher.getScontoCentesimi());
                comando.setBoolean(3, voucher.isUsato());
                comando.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersistenzaException("Salvataggio del voucher non riuscito", e);
        }
    }

    @Override
    protected void modifica(Voucher voucher) {
        try {
            Connection connessione = ConnessioneDb.getInstance().getConnessione();
            try (PreparedStatement comando = connessione.prepareStatement(MODIFICA)) {
                comando.setBoolean(1, voucher.isUsato());
                comando.setString(2, voucher.getCodice());
                comando.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersistenzaException("Aggiornamento del voucher non riuscito", e);
        }
    }

    private static Optional<Voucher> leggiVoucher(PreparedStatement comando) throws SQLException {
        try (ResultSet righe = comando.executeQuery()) {
            if (!righe.next()) {
                return Optional.empty();
            }
            String codice = righe.getString("codice");
            int sconto = righe.getInt("sconto_centesimi");
            boolean usato = righe.getBoolean("usato");
            return Optional.of(new Voucher(codice, sconto, usato));
        }
    }
}
