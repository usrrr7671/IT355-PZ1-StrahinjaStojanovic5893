package com.it355.festival.service;

/**
 * Greška koja se prijavljuje kada traženi zapis ne postoji u skladištu.
 *
 * <p>Do nje dolazi kada se u adresi navede oznaka koja ne postoji, na primer kada
 * korisnik otvori izmenu zapisa koji je u međuvremenu obrisan. Obrađuje je
 * {@code ObradaGresaka} i prikazuje posebnu stranicu sa statusom 404.</p>
 */
public class ZapisNijeNadjen extends RuntimeException {

    public ZapisNijeNadjen(String poruka) {
        super(poruka);
    }
}
