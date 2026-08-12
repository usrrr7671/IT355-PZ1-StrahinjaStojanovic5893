package com.it355.festival.dto;

import java.math.BigDecimal;

/**
 * Zbirni brojevi o festivalu, pripremljeni za prikaz.
 *
 * <p>Ovo nije model — ne čuva se i ne menja. Reč je o podacima koje servisni sloj
 * sračuna i preda pogledu, pa je zato izdvojen u poseban paket.</p>
 *
 * @param bendova ukupan broj prijavljenih bendova
 * @param bina ukupan broj bina
 * @param nastupa ukupan broj zakazanih nastupa
 * @param prodatihKarata ukupan broj prodatih karata
 * @param prihodOdKarata zbir cena svih prodatih karata
 * @param sponzora ukupan broj sponzora
 * @param podrskaSponzora zbir iznosa svih sponzorskih paketa
 */
public record StatistikaFestivala(
        long bendova,
        long bina,
        long nastupa,
        long prodatihKarata,
        BigDecimal prihodOdKarata,
        long sponzora,
        BigDecimal podrskaSponzora) {
}
