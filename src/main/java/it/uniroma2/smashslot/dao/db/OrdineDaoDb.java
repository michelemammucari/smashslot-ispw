package it.uniroma2.smashslot.dao.db;

import it.uniroma2.smashslot.dao.CatalogoDao;
import it.uniroma2.smashslot.dao.UtenteDao;
import it.uniroma2.smashslot.dao.VoucherDao;
import it.uniroma2.smashslot.dao.memoria.OrdineDaoMemoria;
import it.uniroma2.smashslot.exception.PersistenzaException;
import it.uniroma2.smashslot.model.Aggiunta;
import it.uniroma2.smashslot.model.Ordine;
import it.uniroma2.smashslot.model.Prodotto;
import it.uniroma2.smashslot.model.ProdottoBase;
import it.uniroma2.smashslot.model.ProdottoConAggiunta;
import it.uniroma2.smashslot.model.StatoOrdine;
import it.uniroma2.smashslot.model.Utente;
import it.uniroma2.smashslot.model.Voucher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Un ordine occupa tre tabelle: ordine, prodotto_ordine e aggiunta_prodotto.
// Cliente, menù e voucher li chiede ai loro DAO
public final class OrdineDaoDb extends OrdineDaoMemoria {
    // lettura
    private static final String ULTIMO_NUMERO = "SELECT MAX(numero) AS ultimo FROM ordine";
    private static final String NON_PRONTI = "SELECT numero FROM ordine WHERE stato <> ? ORDER BY numero";
    private static final String CERCA =
            "SELECT email_cliente, orario_ritiro, stato, codice_voucher FROM ordine WHERE numero = ?";
    private static final String CERCA_PRODOTTI =
            "SELECT posizione, nome_base FROM prodotto_ordine WHERE numero_ordine = ? ORDER BY posizione";
    private static final String CERCA_AGGIUNTE =
            "SELECT nome_aggiunta FROM aggiunta_prodotto"
                    + " WHERE numero_ordine = ? AND posizione_prodotto = ? ORDER BY posizione";

    // scrittura
    private static final String INSERISCI_ORDINE =
            "INSERT INTO ordine (numero, email_cliente, orario_ritiro, stato, codice_voucher)"
                    + " VALUES (?, ?, ?, ?, ?)";
    private static final String INSERISCI_PRODOTTO =
            "INSERT INTO prodotto_ordine (numero_ordine, posizione, nome_base) VALUES (?, ?, ?)";
    private static final String INSERISCI_AGGIUNTA =
            "INSERT INTO aggiunta_prodotto (numero_ordine, posizione_prodotto, posizione, nome_aggiunta)"
                    + " VALUES (?, ?, ?, ?)";
    // solo lo stato: è l'unica cosa che cambia dopo la conferma
    private static final String MODIFICA = "UPDATE ordine SET stato = ? WHERE numero = ?";

    private final UtenteDao utenteDao;
    private final CatalogoDao catalogoDao;
    private final VoucherDao voucherDao;

    public OrdineDaoDb(UtenteDao utenteDao, CatalogoDao catalogoDao, VoucherDao voucherDao) {
        if (utenteDao == null) {
            throw new IllegalArgumentException("UtenteDao mancante");
        }
        if (catalogoDao == null) {
            throw new IllegalArgumentException("CatalogoDao mancante");
        }
        if (voucherDao == null) {
            throw new IllegalArgumentException("VoucherDao mancante");
        }
        this.utenteDao = utenteDao;
        this.catalogoDao = catalogoDao;
        this.voucherDao = voucherDao;
    }

    // ---- scrittura ----

    @Override
    protected void inserisci(Ordine ordine) {
        try {
            Connection connessione = ConnessioneDb.getInstance().getConnessione();
            if (connessione.getAutoCommit()) {
                scriviInTransazione(connessione, ordine);
            } else { // c'è già una transazione aperta nei test
                scriviTutto(connessione, ordine); 
            }
        } catch (SQLException e) {
            throw new PersistenzaException("Salvataggio dell'ordine non riuscito", e);
        }
    }

    // o si salva tutto, o non si salva niente
    private void scriviInTransazione(Connection connessione, Ordine ordine) throws SQLException {
        connessione.setAutoCommit(false);
        try {
            scriviTutto(connessione, ordine);
            connessione.commit();
        } catch (SQLException | RuntimeException e) {
            connessione.rollback();
            throw e;
        } finally {
            connessione.setAutoCommit(true);
        }
    }

    private void scriviTutto(Connection connessione, Ordine ordine) throws SQLException {
        Voucher voucher = ordine.getVoucher();
        if (voucher != null) {
            voucherDao.aggiorna(voucher);
        }
        scriviOrdine(connessione, ordine);
        int numero = ordine.getNumero();
        int posizione = 1;
        for (Prodotto prodotto : ordine.getProdotti()) {
            scriviProdotto(connessione, numero, posizione, prodotto);
            posizione++;
        }
    }

    private static void scriviOrdine(Connection connessione, Ordine ordine) throws SQLException {
        Utente cliente = ordine.getCliente();
        StatoOrdine stato = ordine.getStato();
        Voucher voucher = ordine.getVoucher();
        String codiceVoucher = null;
        if (voucher != null) {
            codiceVoucher = voucher.getCodice();
        }
        try (PreparedStatement comando = connessione.prepareStatement(INSERISCI_ORDINE)) {
            comando.setInt(1, ordine.getNumero());
            comando.setString(2, cliente.getEmail());
            comando.setObject(3, ordine.getOrarioRitiro());
            comando.setString(4, stato.name());
            comando.setString(5, codiceVoucher);   // null diventa NULL
            comando.executeUpdate();
        }
    }

    // scrive il panino, poi le sue aggiunte
    private static void scriviProdotto(Connection connessione, int numero, int posizione, Prodotto prodotto)
            throws SQLException {
        try (PreparedStatement comando = connessione.prepareStatement(INSERISCI_PRODOTTO)) {
            comando.setInt(1, numero);
            comando.setInt(2, posizione);
            comando.setString(3, prodotto.getNomeBase());
            comando.executeUpdate();
        }
        int posizioneAggiunta = 1;
        for (String nome : prodotto.getNomiAggiunte()) {
            scriviAggiunta(connessione, numero, posizione, posizioneAggiunta, nome);
            posizioneAggiunta++;
        }
    }

    private static void scriviAggiunta(Connection connessione, int numero, int posizioneProdotto,
                                       int posizione, String nome) throws SQLException {
        try (PreparedStatement comando = connessione.prepareStatement(INSERISCI_AGGIUNTA)) {
            comando.setInt(1, numero);
            comando.setInt(2, posizioneProdotto);
            comando.setInt(3, posizione);
            comando.setString(4, nome);
            comando.executeUpdate();
        }
    }

    @Override
    protected void modifica(Ordine ordine) {
        StatoOrdine stato = ordine.getStato();
        try {
            Connection connessione = ConnessioneDb.getInstance().getConnessione();
            try (PreparedStatement comando = connessione.prepareStatement(MODIFICA)) {
                comando.setString(1, stato.name());
                comando.setInt(2, ordine.getNumero());
                comando.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersistenzaException("Aggiornamento dell'ordine non riuscito", e);
        }
    }

    // ---- lettura ----

    @Override
    protected int ultimoNumeroSalvato() {
        try {
            Connection connessione = ConnessioneDb.getInstance().getConnessione();
            try (PreparedStatement comando = connessione.prepareStatement(ULTIMO_NUMERO);
                 ResultSet righe = comando.executeQuery()) {
                righe.next();                    // MAX restituisce sempre una riga
                return righe.getInt("ultimo");   // tabella vuota: NULL, che getInt legge come 0
            }
        } catch (SQLException e) {
            throw new PersistenzaException("Lettura dell'ultimo ordine non riuscita", e);
        }
    }

    @Override
    protected List<Integer> caricaNumeriNonPronti() {
        List<Integer> numeri = new ArrayList<>();
        try {
            Connection connessione = ConnessioneDb.getInstance().getConnessione();
            try (PreparedStatement comando = connessione.prepareStatement(NON_PRONTI)) {
                comando.setString(1, StatoOrdine.PRONTO.name());
                try (ResultSet righe = comando.executeQuery()) {
                    while (righe.next()) {
                        int numero = righe.getInt("numero");
                        numeri.add(numero);
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenzaException("Lettura degli ordini in coda non riuscita", e);
        }
        return numeri;
    }

    @Override
    protected Optional<Ordine> carica(int numero) {
        try {
            Connection connessione = ConnessioneDb.getInstance().getConnessione();
            try (PreparedStatement comando = connessione.prepareStatement(CERCA)) {
                comando.setInt(1, numero);
                try (ResultSet righe = comando.executeQuery()) {
                    if (!righe.next()) {
                        return Optional.empty();
                    }
                    String email = righe.getString("email_cliente");
                    LocalTime orario = righe.getObject("orario_ritiro", LocalTime.class);
                    String nomeStato = righe.getString("stato");
                    String codiceVoucher = righe.getString("codice_voucher");   // null se non c'è

                    Utente cliente = trovaCliente(email);
                    StatoOrdine stato = StatoOrdine.valueOf(nomeStato);
                    Voucher voucher = trovaVoucher(codiceVoucher);
                    List<Prodotto> prodotti = leggiProdotti(connessione, numero);
                    Ordine ordine = new Ordine(numero, orario, stato, prodotti, voucher, cliente);
                    return Optional.of(ordine);
                }
            }
        } catch (SQLException e) {
            throw new PersistenzaException("Lettura dell'ordine non riuscita", e);
        }
    }

    private List<Prodotto> leggiProdotti(Connection connessione, int numero) throws SQLException {
        List<Prodotto> prodotti = new ArrayList<>();
        try (PreparedStatement comando = connessione.prepareStatement(CERCA_PRODOTTI)) {
            comando.setInt(1, numero);
            try (ResultSet righe = comando.executeQuery()) {
                while (righe.next()) {
                    int posizione = righe.getInt("posizione");
                    String nomeBase = righe.getString("nome_base");
                    List<String> nomiAggiunte = leggiAggiunte(connessione, numero, posizione);
                    Prodotto prodotto = ricomponi(nomeBase, nomiAggiunte);
                    prodotti.add(prodotto);
                }
            }
        }
        return prodotti;
    }

    private static List<String> leggiAggiunte(Connection connessione, int numero, int posizioneProdotto)
            throws SQLException {
        List<String> nomi = new ArrayList<>();
        try (PreparedStatement comando = connessione.prepareStatement(CERCA_AGGIUNTE)) {
            comando.setInt(1, numero);
            comando.setInt(2, posizioneProdotto);
            try (ResultSet righe = comando.executeQuery()) {
                while (righe.next()) {
                    String nome = righe.getString("nome_aggiunta");
                    nomi.add(nome);
                }
            }
        }
        return nomi;
    }

    // dai nomi torno al panino: base, poi un'aggiunta alla volta
    private Prodotto ricomponi(String nomeBase, List<String> nomiAggiunte) {
        Prodotto prodotto = trovaBase(nomeBase);
        for (String nome : nomiAggiunte) {
            Aggiunta aggiunta = trovaAggiunta(nome);
            prodotto = new ProdottoConAggiunta(prodotto, aggiunta);
        }
        return prodotto;
    }

    private ProdottoBase trovaBase(String nome) {
        for (ProdottoBase base : catalogoDao.trovaProdottiBase()) {
            if (base.getNome().equals(nome)) {
                return base;
            }
        }
        throw new IllegalStateException("Prodotto dell'ordine non in catalogo: " + nome);
    }

    private Aggiunta trovaAggiunta(String nome) {
        for (Aggiunta aggiunta : catalogoDao.trovaAggiunte()) {
            if (aggiunta.getNome().equals(nome)) {
                return aggiunta;
            }
        }
        throw new IllegalStateException("Aggiunta dell'ordine non in catalogo: " + nome);
    }

    private Utente trovaCliente(String email) {
        Optional<Utente> cliente = utenteDao.trovaPerEmail(email);
        if (cliente.isEmpty()) {
            throw new IllegalStateException("Cliente dell'ordine inesistente: " + email);
        }
        return cliente.get();
    }

    // null = ordine senza voucher
    private Voucher trovaVoucher(String codice) {
        if (codice == null) {
            return null;
        }
        Optional<Voucher> voucher = voucherDao.trovaPerCodice(codice);
        if (voucher.isEmpty()) {
            throw new IllegalStateException("Voucher dell'ordine inesistente: " + codice);
        }
        return voucher.get();
    }
}
