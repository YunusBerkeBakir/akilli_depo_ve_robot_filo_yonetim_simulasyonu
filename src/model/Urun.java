package tr.edu.nyp.depo.model;

import tr.edu.nyp.depo.exception.StokYetersizException;

import java.util.Objects;

/**
 * Depodaki tüm ürünlerin ortak niteliklerini tanımlayan soyut (abstract) sınıftır.
 * Comparable arayüzünü uygulayarak ürün koduna göre doğal sıralama sağlar.
 */
public abstract class Urun implements Comparable<Urun> {
    private static int toplamUrunCesidi = 0;

    private final String urunKodu;
    private String ad;
    private double fiyat;
    private int stokMiktari;
    private float agirlikKg;
    private char rafBlokHarfi;
    private byte rafKatNo;
    private int rafX;
    private int rafY;

    /**
     * Tam parametreli Ürün yapıcısı.
     *
     * @param urunKodu     Benzersiz ürün kodu (ör: GDA-101)
     * @param ad           Ürün adı
     * @param fiyat        Birim fiyat (TL)
     * @param stokMiktari  Mevcut stok adedi
     * @param agirlikKg    Birim ağırlık (kg)
     * @param rafBlokHarfi Raf blok harfi ('A'-'Z')
     * @param rafKatNo     Raf kat numarası (1-5)
     * @param rafX         2B haritada raf X koordinatı
     * @param rafY         2B haritada raf Y koordinatı
     * @throws StokYetersizException Stok miktarı negatif girilirse fırlatılır
     */
    public Urun(String urunKodu, String ad, double fiyat, int stokMiktari,
                float agirlikKg, char rafBlokHarfi, byte rafKatNo, int rafX, int rafY) throws StokYetersizException {
        if (urunKodu == null || urunKodu.trim().isEmpty()) {
            throw new IllegalArgumentException("Ürün kodu boş veya null olamaz.");
        }
        this.urunKodu = urunKodu.trim().toUpperCase();
        setAd(ad);
        setFiyat(fiyat);
        setStokMiktari(stokMiktari);
        setAgirlikKg(agirlikKg);
        setRafBlokHarfi(rafBlokHarfi);
        setRafKatNo(rafKatNo);
        setRafX(rafX);
        setRafY(rafY);
        toplamUrunCesidi++;
    }


    /** Varsayılan raf konumu ('A' blok, 1. kat, koordinat 1,1) ile ürün oluşturan yapıcı.*/

    public Urun(String urunKodu, String ad, double fiyat, int stokMiktari, float agirlikKg) throws StokYetersizException {
        this(urunKodu, ad, fiyat, stokMiktari, agirlikKg, 'A', (byte) 1, 1, 1);
    }

    /**
     * Ürünün ait olduğu kategoriyi döndüren soyut metot.
     * @return Kategori adı
     * */
    public abstract String kategoriGetir();

    /**
     * Ürünün soğuk zincir veya kırılganlık gibi özel taşıma koşulu gerektirip gerektirmediğini belirten soyut metot.
     * @return Özel koşul gerekiyorsa true
     * */
    public abstract boolean ozelKosulGerekliMi();

    /**
     * Ürünün depodaki toplam parasal stok değerini hesaplar (implicit int -> double dönüşümü).
     * @return Toplam stok değeri (TL)
     * */
    public double toplamStokDegeri() {
        return this.stokMiktari * this.fiyat;
    }

    /**
     * Ürünün raf konum kodunu biçimlendirerek döndürür (String metotları kullanımı).
     * @return Raf konum kodu (ör: A-02 [3,4])
     */
    public String rafKonumKodu() {
        String blok = String.valueOf(rafBlokHarfi).toUpperCase();
        return blok + "-0" + rafKatNo + " (" + rafX + "," + rafY + ")";
    }

    public static int getToplamUrunCesidi() {
        return toplamUrunCesidi;
    }

    public String getUrunKodu() {
        return urunKodu;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        if (ad == null || ad.trim().isEmpty()) {
            throw new IllegalArgumentException("Ürün adı boş veya null olamaz.");
        }
        this.ad = ad.trim();
    }

    public double getFiyat() {
        return fiyat;
    }

    public void setFiyat(double fiyat) {
        if (fiyat <= 0) {
            throw new IllegalArgumentException("Ürün fiyatı 0'dan büyük olmalıdır: " + fiyat);
        }
        this.fiyat = fiyat;
    }

    public int getStokMiktari() {
        return stokMiktari;
    }

    public void setStokMiktari(int stokMiktari) throws StokYetersizException {
        if (stokMiktari < 0) {
            throw new StokYetersizException(this.urunKodu, this.stokMiktari, Math.abs(stokMiktari));
        }
        this.stokMiktari = stokMiktari;
    }

    public float getAgirlikKg() {
        return agirlikKg;
    }

    public void setAgirlikKg(float agirlikKg) {
        if (agirlikKg <= 0) {
            throw new IllegalArgumentException("Ürün ağırlığı 0'dan büyük olmalıdır: " + agirlikKg);
        }
        this.agirlikKg = agirlikKg;
    }

    public char getRafBlokHarfi() {
        return rafBlokHarfi;
    }

    public void setRafBlokHarfi(char rafBlokHarfi) {
        char buyukHarf = Character.toUpperCase(rafBlokHarfi);
        if (buyukHarf < 'A' || buyukHarf > 'Z') {
            throw new IllegalArgumentException("Raf blok harfi A-Z arasında olmalıdır.");
        }
        this.rafBlokHarfi = buyukHarf;
    }

    public byte getRafKatNo() {
        return rafKatNo;
    }

    public void setRafKatNo(byte rafKatNo) {
        if (rafKatNo < 1 || rafKatNo > 10) {
            throw new IllegalArgumentException("Raf kat numarası 1-10 arasında olmalıdır.");
        }
        this.rafKatNo = rafKatNo;
    }

    public int getRafX() {
        return rafX;
    }

    public void setRafX(int rafX) {
        if (rafX < 0 || rafX >= 10) {
            throw new IllegalArgumentException("Raf X koordinatı 0-9 arasında olmalıdır.");
        }
        this.rafX = rafX;
    }

    public int getRafY() {
        return rafY;
    }

    public void setRafY(int rafY) {
        if (rafY < 0 || rafY >= 10) {
            throw new IllegalArgumentException("Raf Y koordinatı 0-9 arasında olmalıdır.");
        }
        this.rafY = rafY;
    }

    @Override
    public int compareTo(Urun diger) {
        return this.urunKodu.compareTo(diger.urunKodu);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Urun)) return false;
        Urun urun = (Urun) o;
        return Objects.equals(urunKodu, urun.urunKodu);
    }

    @Override
    public int hashCode() {
        return Objects.hash(urunKodu);
    }

    @Override
    public String toString() {
        return String.format("[%s] %-18s | Kat: %-10s | Fiyat: %8.2f TL | Stok: %4d | Ağırlık: %5.2f kg | Raf: %s",
                urunKodu, ad, kategoriGetir(), fiyat, stokMiktari, agirlikKg, rafKonumKodu());
    }
}
