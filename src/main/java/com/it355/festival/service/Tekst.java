package com.it355.festival.service;

/**
 * Sitna pomoć servisima pri sređivanju teksta unetog kroz formu.
 */
final class Tekst {

    private Tekst() {
    }

    /**
     * Uklanja suvišne razmake sa krajeva unosa, a prazan unos svodi na {@code null}
     * kako se u skladištu ne bi našle vrednosti koje izgledaju popunjeno, a nisu.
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
