package com.it355.festival.repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Osnovna implementacija repozitorijuma koja podatke drži u memoriji.
 *
 * <p>Klase koje je nasleđuju označene su sa {@code @ApplicationScope}, što znači da
 * postoji tačno jedan primerak svake od njih za ceo životni vek aplikacije i da je
 * deljen između svih korisnika i svih sesija. Zbog toga se za skladište koristi
 * {@link ConcurrentHashMap}, a za generisanje identifikatora {@link AtomicLong} —
 * oba su bezbedna za istovremeni pristup iz više niti, što je u web aplikaciji
 * uobičajena situacija.</p>
 *
 * @param <T> tip modela kojim repozitorijum upravlja
 */
public abstract class ApstraktniMemorijskiRepozitorijum<T> implements Repozitorijum<T> {

    private final Map<Long, T> skladiste = new ConcurrentHashMap<>();
    private final AtomicLong brojac = new AtomicLong(0);

    /**
     * @param entitet zapis čiji se identifikator čita
     * @return identifikator zapisa, ili {@code null} za nov zapis
     */
    protected abstract Long procitajId(T entitet);

    /**
     * @param entitet zapis kome se dodeljuje identifikator
     * @param id novi identifikator
     */
    protected abstract void postaviId(T entitet, Long id);

    @Override
    public List<T> nadjiSve() {
        List<T> sviZapisi = new ArrayList<>(skladiste.values());
        sviZapisi.sort(Comparator.comparing(this::procitajId));
        return sviZapisi;
    }

    @Override
    public Optional<T> nadjiPoId(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(skladiste.get(id));
    }

    @Override
    public T sacuvaj(T entitet) {
        if (procitajId(entitet) == null) {
            postaviId(entitet, brojac.incrementAndGet());
        }
        skladiste.put(procitajId(entitet), entitet);
        return entitet;
    }

    @Override
    public boolean obrisi(Long id) {
        return id != null && skladiste.remove(id) != null;
    }

    @Override
    public boolean postoji(Long id) {
        return id != null && skladiste.containsKey(id);
    }

    @Override
    public long prebroj() {
        return skladiste.size();
    }

    /**
     * Pomoćni pristup skladištu za naslednike kojima trebaju dodatne pretrage.
     *
     * @return zapisi u skladištu, bez garantovanog redosleda
     */
    protected List<T> sviZapisi() {
        return new ArrayList<>(skladiste.values());
    }
}
