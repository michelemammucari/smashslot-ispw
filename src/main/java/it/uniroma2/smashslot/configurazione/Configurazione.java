package it.uniroma2.smashslot.configurazione;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.Properties;

// Legge le scelte di avvio da config/smashslot.properties: per cambiarle si modifica il file e si riavvia
public final class Configurazione {
    private static final String PERCORSO = "config/smashslot.properties";

    private Configurazione() {
        // solo metodi statici
    }

    // Legge la chiave e la converte nel valore dell'enum (maiuscole/minuscole e spazi non contano)
    public static <E extends Enum<E>> E leggiScelta(String chiave, Class<E> tipo) {
        String valore = carica().getProperty(chiave);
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

    // Apre il file e ne carica le coppie chiave=valore
    private static Properties carica() {
        Properties configurazione = new Properties();
        Path percorso = Path.of(PERCORSO);
        try (InputStream in = Files.newInputStream(percorso)) {
            configurazione.load(in);
        } catch (IOException e) {
            // percorso assoluto, così si vede in quale cartella l'ha cercato
            throw new IllegalStateException("Configurazione non leggibile: " + percorso.toAbsolutePath(), e);
        }
        return configurazione;
    }
}
