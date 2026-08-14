package com.it355.festival.dto;

import java.math.BigDecimal;

/**
 * Zbirni brojevi o festivalu, pripremljeni za prikaz.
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
