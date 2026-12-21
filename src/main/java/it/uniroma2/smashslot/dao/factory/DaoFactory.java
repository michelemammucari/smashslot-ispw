package it.uniroma2.smashslot.dao.factory;

import it.uniroma2.smashslot.dao.CatalogoDao;
import it.uniroma2.smashslot.dao.OrdineDao;
import it.uniroma2.smashslot.dao.UtenteDao;
import it.uniroma2.smashslot.dao.VoucherDao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.Properties;

public abstract class DaoFactory {
    private static final String PERCORSO_CONFIGURAZIONE = "config/smashslot.properties";
    private static final String CHIAVE_PERSISTENZA = "persistenza";
    private static DaoFactory instance;

    protected DaoFactory() {
        // solo per le sottoclassi: l'istanza si ottiene con getInstance()
    }

    public static synchronized DaoFactory getInstance() {
        if (instance == null) {
            TipoPersistenza tipo = leggiTipoPersistenza();
            instance = switch (tipo) {
                case DEMO -> new DemoDaoFactory();
                case FS, DB -> throw new IllegalStateException("Persistenza non ancora disponibile: " + tipo);
            };
        }
        return instance;
    }

    private static TipoPersistenza leggiTipoPersistenza() {
        // Lettura del file
        Properties configurazione = new Properties();
        Path percorso = Path.of(PERCORSO_CONFIGURAZIONE);
        try (InputStream in = Files.newInputStream(percorso)) {
            configurazione.load(in);
        } catch (IOException e) {
            // percorso assoluto, così si vede in quale cartella l'ha cercato
            throw new IllegalStateException("Configurazione non leggibile: " + percorso.toAbsolutePath(), e);
        }

        // Estrazione del valore per la configurazione
        String valore = configurazione.getProperty(CHIAVE_PERSISTENZA);
        if (valore == null || valore.isBlank()) {
            throw new IllegalStateException("Chiave mancante o vuota nella configurazione: " + CHIAVE_PERSISTENZA);
        }

        // Conversione nell'enum
        try {
            return TipoPersistenza.valueOf(valore.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Valore di persistenza non valido: " + valore
                    + " (valori ammessi: " + Arrays.toString(TipoPersistenza.values()) + ")", e);        }
    }

    public abstract UtenteDao creaUtenteDao();

    public abstract CatalogoDao creaCatalogoDao();

    public abstract VoucherDao creaVoucherDao();

    public abstract OrdineDao creaOrdineDao();
}
