package it.uniroma2.smashslot.view.cli;

import it.uniroma2.smashslot.bean.CredenzialiBean;
import it.uniroma2.smashslot.bean.UtenteBean;
import it.uniroma2.smashslot.controller.LoginController;
import it.uniroma2.smashslot.exception.CredenzialiNonValideException;

import java.io.PrintStream;
import java.util.Optional;
import java.util.Scanner;

// Controller grafico del login a riga di comando: legge, crea il bean, chiama LoginController
public final class LoginCliController { // final come le altre classi: nessuno deve estendere il controller grafico
    private static final int TENTATIVI_MASSIMI = 3;

    private final LoginController loginController;
    private final Scanner in;
    private final PrintStream out;

    public LoginCliController(Scanner in, PrintStream out) {
        if (in == null) {
            throw new IllegalArgumentException("Input mancante");
        }
        if (out == null) {
            throw new IllegalArgumentException("Output mancante");
        }
        this.loginController = new LoginController();
        this.in = in;
        this.out = out;
    }

    // Restituisce l'utente che ha fatto l'accesso, oppure vuoto se ha sbagliato troppe volte
    public Optional<UtenteBean> avvia() {
        out.println("=== SmashSlot: accesso ===");
        int falliti = 0;
        while (falliti < TENTATIVI_MASSIMI) {
            String email = chiedi("Email: ");
            String password = chiedi("Password: ");

            if (email == null || password == null) {
                out.println("Input terminato.");
                return Optional.empty();
            }

            // controllo sintattico: lo fa il bean
            CredenzialiBean credenziali;
            try {
                credenziali = new CredenzialiBean(email, password);
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
                continue; // si richiede subito, senza contarlo come tentativo
            }

            // controllo semantico: lo fa il controller applicativo
            try {
                UtenteBean utente = loginController.accedi(credenziali);
                out.println("Benvenuto, " + utente.getNome() + "!");
                return Optional.of(utente);
            } catch (CredenzialiNonValideException e) {
                falliti++;
                out.println(e.getMessage() + " (tentativi rimasti: " + (TENTATIVI_MASSIMI - falliti) + ")");
            }
        }
        out.println("Troppi tentativi falliti.");
        return Optional.empty();
    }

    // legge la riga intera: una password può contenere spazi
    private String chiedi(String domanda) {
        out.print(domanda);
        return in.hasNextLine() ? in.nextLine() : null;   // null = l'input è finito
    }
}
