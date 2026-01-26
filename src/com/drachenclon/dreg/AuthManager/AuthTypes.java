package com.drachenclon.dreg.AuthManager;

public enum AuthTypes {
    PASSWORD(0),
    TOTP(1);

    private final int id;

    AuthTypes(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public static AuthTypes fromId(int id) {
        for (AuthTypes t : values()) {
            if (t.id == id) return t;
        }
        return PASSWORD;
    }
}
