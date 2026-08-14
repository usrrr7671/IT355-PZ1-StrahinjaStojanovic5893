package com.it355.festival.service;

/**
 * Greška koju servisni sloj prijavljuje kada uneti podaci prekrše poslovno pravilo.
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
