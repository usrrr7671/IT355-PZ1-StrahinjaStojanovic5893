package com.it355.festival.dto;

import java.time.LocalDateTime;

/**
 * Jedan red rasporeda, spreman za prikaz.
 *
 * @param nastupId identifikator nastupa
 * @param bend naziv benda koji nastupa
 * @param bina naziv bine na kojoj se nastup održava
 * @param pocetak vreme početka nastupa
 * @param kraj vreme završetka nastupa
 * @param trajanjeMinuta trajanje nastupa u minutima
 * @param napomena dodatna napomena, može biti {@code null}
 */
public record NastupNaRasporedu(
        Long nastupId,
        String bend,
        String bina,
        LocalDateTime pocetak,
        LocalDateTime kraj,
        int trajanjeMinuta,
        String napomena) {
}
