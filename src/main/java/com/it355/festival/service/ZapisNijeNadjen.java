package com.it355.festival.service;

/**
 * Greška koja se prijavljuje kada traženi zapis ne postoji u skladištu.
 */
public class ZapisNijeNadjen extends RuntimeException {

    public ZapisNijeNadjen(String poruka) {
        super(poruka);
    }
}
