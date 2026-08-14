package com.it355.festival.service;

/**
 * Sređivanje teksta unetog kroz formu.
 */
final class Tekst {

    private Tekst() {
    }

    /**
     * Uklanja razmake sa krajeva unosa, a prazan unos svodi na {@code null}.
     *
     * @param tekst uneta vrednost
     * @return sređena vrednost ili {@code null}
     */
    static String sredi(String tekst) {
        if (tekst == null) {
            return null;
        }
        String sredjen = tekst.trim();
        return sredjen.isEmpty() ? null : sredjen;
    }
}
