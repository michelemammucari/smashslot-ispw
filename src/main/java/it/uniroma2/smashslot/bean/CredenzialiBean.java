package it.uniroma2.smashslot.bean;

public final class CredenzialiBean {
    private final String email;
    private final String password;

    public CredenzialiBean(String email, String password) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email non valida");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password mancante");
        }
        this.email = email.trim();
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}
