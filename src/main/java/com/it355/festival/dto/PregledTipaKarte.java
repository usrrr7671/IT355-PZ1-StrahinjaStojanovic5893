package com.it355.festival.dto;

import com.it355.festival.model.TipKarte;

import java.math.BigDecimal;

/**
 * Zbir prodaje za jedan tip karte, pripremljen za prikaz iznad tabele karata.
 *
 * @param tip tip karte
 * @param brojProdatih koliko je karata tog tipa prodato
 * @param prihod ukupan prihod od tog tipa karte
 */
public record PregledTipaKarte(TipKarte tip, long brojProdatih, BigDecimal prihod) {
}
