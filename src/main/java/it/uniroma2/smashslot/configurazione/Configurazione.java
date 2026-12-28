package it.uniroma2.smashslot.configurazione;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.Properties;

// Legge i file nella cartella config: per cambiare un valore si modifica il file e si riavvia
public final class Configurazione {
    private static final String PERCORSO = "config/smashslot.properties";
    private static final String PERCORSO_DB = "config/db.properties";   // contiene la password

    private Configurazione() {
        // solo metodi statici
    }

    // Legge la chiave e la converte nel valore dell'enum (maiuscole/minuscole e spazi non contano)
    public static <E extends Enum<E>> E leggiScelta(String chiave, Class<E> tipo) {
        String valore = carica(PERCORSO).getProperty(chiave);
        if (valore == null || valore.isBlank()) {
            throw new IllegalStateException("Chiave mancante o vuota nella configurazione: " + chiave);
        }
        try {
            return Enum.valueOf(tipo, valore.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Valore non valido per " + chiave + ": " + valore
                    + " (valori ammessi: " + Arrays.toString(tipo.getEnumConstants()) + ")", e);
        }
    }

    // Legge un dato di connessione al database.
    // Se manca, l'errore nomina solo la chiave: il valore potrebbe essere la password
    public static String leggiDatoDb(String chiave) {
        Properties configurazione = carica(PERCORSO_DB);
        String valore = configurazione.getProperty(chiave);
        if (valore == null || valore.isBlank()) {
            throw new IllegalStateException("Chiave mancante o vuota in " + PERCORSO_DB + ": " + chiave);
        }
        return valore;
    }

    // Apre il file e ne carica le coppie chiave=valore
    private static Properties carica(String file) {
        Properties configurazione = new Properties();
        Path percorso = Path.of(file);
        try (InputStream in = Files.newInputStream(percorso)) {
            configurazione.load(in);
        } catch (IOException e) {
            // percorso assoluto, così si vede in quale cartella l'ha cercato
            throw new IllegalStateException("Configurazione non leggibile: " + percorso.toAbsolutePath(), e);
        }
        return configurazione;
    }
}
