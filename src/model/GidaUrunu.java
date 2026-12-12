package tr.edu.nyp.depo.model;

import tr.edu.nyp.depo.exception.StokYetersizException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Son kullanma tarihi ve soğuk zincir gereksinimi bulunan gıda ürünlerini temsil eder.
 */
public class GidaUrunu extends Urun {
    private LocalDate sonKullanmaTarihi;
    private boolean sogukZincirGerekli;
    private double depolamaSicakligi;

    /**
     * Tam parametreli GidaUrunu yapıcısı.
     */
    public GidaUrunu(String urunKodu, String ad, double fiyat, int stokMiktari,
                      float agirlikKg, char rafBlokHarfi, byte rafKatNo, int rafX, int rafY,
                      LocalDate sonKullanmaTarihi, boolean sogukZincirGerekli, double depolamaSicakligi)
            throws StokYetersizException {
        super(urunKodu, ad, fiyat, stokMiktari, agirlikKg, rafBlokHarfi, rafKatNo, rafX, rafY);
        setSonKullanmaTarihi(sonKullanmaTarihi);
        this.sogukZincirGerekli = sogukZincirGerekli;
        this.depolamaSicakligi = depolamaSicakligi;
    }

    /**
     * Varsayılan depolama sıcaklığı ile GidaUrunu oluşturan aşırı yüklenmiş yapıcı.
     */
    public GidaUrunu(String urunKodu, String ad, double fiyat, int stokMiktari,
                      float agirlikKg, LocalDate sonKullanmaTarihi, boolean sogukZincirGerekli)
            throws StokYetersizException {
        this(urunKodu, ad, fiyat, stokMiktari, agirlikKg, 'G', (byte) 1, 2, 3,
                sonKullanmaTarihi, sogukZincirGerekli, sogukZincirGerekli ? 4.0 : 18.0);
    }

    /**
     * Ürünün son kullanma tarihinin bugüne göre geçip geçmediğini denetler.
     * @return Tarihi geçmişse true
     */
    public boolean sonKullanmaTarihiGectiMi() {
        return sonKullanmaTarihi.isBefore(LocalDate.now());
    }

    @Override
    public String kategoriGetir() {
        return "GIDA";
    }

    @Override
    public boolean ozelKosulGerekliMi() {
        return sogukZincirGerekli;
    }

    public LocalDate getSonKullanmaTarihi() {
        return sonKullanmaTarihi;
    }

    public void setSonKullanmaTarihi(LocalDate sonKullanmaTarihi) {
        if (sonKullanmaTarihi == null) {
            throw new IllegalArgumentException("Son kullanma tarihi null olamaz.");
        }
        this.sonKullanmaTarihi = sonKullanmaTarihi;
    }

    public boolean isSogukZincirGerekli() {
        return sogukZincirGerekli;
    }

    public void setSogukZincirGerekli(boolean sogukZincirGerekli) {
        this.sogukZincirGerekli = sogukZincirGerekli;
    }

    public double getDepolamaSicakligi() {
        return depolamaSicakligi;
    }

    public void setDepolamaSicakligi(double depolamaSicakligi) {
        this.depolamaSicakligi = depolamaSicakligi;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        String sktDurum = sonKullanmaTarihiGectiMi() ? " [TARİHİ GEÇMİŞ!]" : "";
        return super.toString() + String.format(" | SKT: %s%s | Soğuk Zincir: %s (%.1f°C)",
                sonKullanmaTarihi.format(fmt), sktDurum, sogukZincirGerekli ? "EVET" : "HAYIR", depolamaSicakligi);
    }
}
