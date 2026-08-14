package com.it355.festival.service;

/**
 * Greška koju servisni sloj prijavljuje kada uneti podaci prekrše poslovno pravilo.
 *
 * <p>Za razliku od anotacija u modelu, koje proveravaju samo pojedinačno polje,
 * ova pravila zavise od ostalih zapisa u skladištu — na primer da naziv benda
 * mora biti jedinstven ili da bina u datom terminu već ima nastup. Takve provere
 * ne mogu se izraziti anotacijom, pa ih servis izvodi sam.</p>
 *
 * <p>Ako je greška vezana za konkretno polje forme, njegovo ime se prosleđuje kroz
 * {@code polje}, pa kontroler poruku može da ispiše tačno ispod tog polja.</p>
 */
public class PoslovnaGreska extends RuntimeException {

    private final String polje;

    /**
     * @param poruka objašnjenje koje se prikazuje korisniku
     */
    public PoslovnaGreska(String poruka) {
        this(null, poruka);
    }

    /**
     * @param polje ime polja u formi na koje se greška odnosi
     * @param poruka objašnjenje koje se prikazuje korisniku
     */
    public PoslovnaGreska(String polje, String poruka) {
        super(poruka);
        this.polje = polje;
    }

    public String getPolje() {
        return polje;
    }

    /**
     * @return {@code true} ako je greška vezana za određeno polje forme
     */
    public boolean imaPolje() {
        return polje != null;
    }
}
