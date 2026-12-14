package model;

/**
 * İki boyutlu (2B / 2D) depo matrisi üzerinde hareket edebilen
 * otonom robotların uygulaması gereken arayüzdür (Interface).
 */
public interface HareketEdebilir {

    /**
     * Robotu 2B depo haritasında belirtilen (hedefX, hedefY) koordinatına yönlendirir.
     *
     * @param hedefX Hedef satır koordinatı
     * @param hedefY Hedef sütun koordinatı
     */
    void hedefeGit(int hedefX, int hedefY);

    /**
     * Robotun anlık konum koordinatlarını günceller.
     *
     * @param yeniX Yeni satır koordinatı
     * @param yeniY Yeni sütun koordinatı
     */
    void konumuGuncelle(int yeniX, int yeniY);

    /**
     * Robotun hareketini durdurur ve durumunu günceller.
     */
    void dur();
}
