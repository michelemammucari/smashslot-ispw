package it.uniroma2.smashslot.dao.fs;

import it.uniroma2.smashslot.dao.memoria.VoucherDaoMemoria;
import it.uniroma2.smashslot.exception.PersistenzaException;
import it.uniroma2.smashslot.model.Voucher;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Legge e scrive i voucher in un file di testo, uno per riga: codice;sconto;usato
public class VoucherDaoFs extends VoucherDaoMemoria {
    private static final String SEPARATORE = ";";
    private static final int NUMERO_CAMPI = 3;

    private final Path file;

    public VoucherDaoFs(Path file) {
        if (file == null) {
            throw new IllegalArgumentException("File dei voucher mancante");
        }
        this.file = file.toAbsolutePath();
        if (Files.exists(this.file)) {
            leggiTutti();   // se il file è rovinato lo scopro all'avvio, non a metà di un ordine
        } else {
            creaFile();
        }
    }

    @Override
    protected Optional<Voucher> carica(String codice) {
        for (Voucher voucher : leggiTutti()) {
            if (voucher.getCodice().equals(codice)) {
                return Optional.of(voucher);
            }
        }
        return Optional.empty();
    }

    @Override
    protected void inserisci(Voucher voucher) {
        String codice = voucher.getCodice();
        if (codice.contains(SEPARATORE)) {
            throw new IllegalArgumentException("Codice con un carattere non ammesso: " + codice);
        }
        List<Voucher> tutti = leggiTutti();
        tutti.add(voucher);
        scriviTutti(tutti);
    }

    @Override
    protected void modifica(Voucher voucher) {
        List<Voucher> aggiornati = new ArrayList<>();
        for (Voucher salvato : leggiTutti()) {
            if (salvato.getCodice().equals(voucher.getCodice())) {
                aggiornati.add(voucher);
            } else {
                aggiornati.add(salvato);
            }
        }
        scriviTutti(aggiornati);
    }

    private List<Voucher> leggiTutti() {
        List<Voucher> voucher = new ArrayList<>();
        try (BufferedReader lettore = Files.newBufferedReader(file)) {
            String riga = lettore.readLine();
            while (riga != null) {
                Voucher letto = daRiga(riga);
                voucher.add(letto);
                riga = lettore.readLine();
            }
        } catch (IOException e) {
            throw new PersistenzaException("Lettura dei voucher non riuscita", e);
        }
        return voucher;
    }

    // da una riga del file ricavo il voucher; se la riga è rovinata mi fermo e dico qual è
    private static Voucher daRiga(String riga) {
        String[] campi = riga.split(SEPARATORE);
        if (campi.length != NUMERO_CAMPI) {
            throw new PersistenzaException("Riga non valida nel file dei voucher: " + riga, null);
        }
        try {
            String codice = campi[0];
            int sconto = Integer.parseInt(campi[1]);
            boolean usato = leggiUsato(campi[2]);
            return new Voucher(codice, sconto, usato);
        } catch (IllegalArgumentException e) {   // comprende NumberFormatException
            throw new PersistenzaException("Riga non valida nel file dei voucher: " + riga, e);
        }
    }

    // Boolean.parseBoolean trasforma in false qualunque errore: un voucher usato tornerebbe valido
    private static boolean leggiUsato(String testo) {
        if ("true".equals(testo)) {
            return true;
        }
        if ("false".equals(testo)) {
            return false;
        }
        throw new IllegalArgumentException("Valore non valido: " + testo);
    }

    // scrivo su un file provvisorio e poi lo metto al posto di quello vero:
    // se qualcosa va storto a metà, quello vero resta com'era
    private void scriviTutti(List<Voucher> voucher) {
        Path provvisorio = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            try (BufferedWriter scrittore = Files.newBufferedWriter(provvisorio)) {
                for (Voucher daScrivere : voucher) {
                    String riga = aRiga(daScrivere);
                    scrittore.write(riga);
                    scrittore.newLine();
                }
            }
            // qui il file provvisorio è chiuso, lo metto al posto di quello vero
            Files.move(provvisorio, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenzaException("Salvataggio dei voucher non riuscito", e);
        }
    }

    // il contrario di daRiga: dal voucher alla riga da scrivere nel file
    private static String aRiga(Voucher voucher) {
        String codice = voucher.getCodice();
        int sconto = voucher.getScontoCentesimi();
        boolean usato = voucher.isUsato();
        return codice + SEPARATORE + sconto + SEPARATORE + usato;
    }

    // preparo la cartella e i voucher di partenza, gli stessi della demo
    private void creaFile() {
        try {
            Files.createDirectories(file.getParent());
        } catch (IOException e) {
            throw new PersistenzaException("Cartella dei dati non creata", e);
        }
        List<Voucher> iniziali = List.of(
                new Voucher("BENVENUTO5", 500, false),
                new Voucher("USATO7", 700, true)
        );
        scriviTutti(iniziali);
    }
}
