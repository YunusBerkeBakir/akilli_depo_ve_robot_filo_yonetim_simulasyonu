package model;

import exception.StokYetersizException;

import java.util.Objects;

public abstract class Urun implements Comparable<Urun>{
    private static int toplam_urun_cesidi = 0;

    private final String urun_kodu;
    private String ad;
    private double fiyat;
    private int stok_miktari;
    private float agirlik_kg;
    private char raf_blok_harfi;
    private byte raf_kat_no;
    private int raf_yatay;
    private int raf_dikey;

    public Urun(String urun_kodu, String ad, double fiyat, int stok_miktari,
    float agirlik_kg, char raf_blok_harfi, byte raf_kat_no, int raf_yatay, int raf_dikey)throws StokYetersizException{
        if(urun_kodu == null || urun_kodu.trim().isEmpty()){
            throw new IllegalArgumentException("Ürün kodu boş veya null olamaz");
        }
        this.urun_kodu = urun_kodu.trim().toUpperCase();
        setAd(ad);
        setFiyat(fiyat);
        setStok_miktari(stok_miktari);
        setAgirlikKg(agirlik_kg);
        setRaf_blok_harfi(raf_blok_harfi);
        setRaf_kat_no(raf_kat_no);
        setRaf_yatay(raf_yatay);
        setRaf_dikey(raf_dikey);
        toplam_urun_cesidi++;
    }

    public Urun(String urun_kodu, String ad, double fiyat, int stok_miktari, float agirlik_kg)throws StokYetersizException{
        this(urun_kodu,ad,fiyat,stok_miktari,agirlik_kg,'A',(byte)1, 1, 1);
    }

    public abstract String kategori_getir();

    public abstract boolean ozel_kosul_gerekli_mi();

    public double toplam_stok_degeri(){
        return this.stok_miktari * this.fiyat;
    }

    public String raf_konum_kodu(){
        String blok = String.valueOf(raf_blok_harfi).toUpperCase();
        return blok + "-0" + raf_kat_no + " (" + raf_yatay + "," + raf_dikey + ")";
    }

    public static int getToplam_urun_cesidi(){
        return toplam_urun_cesidi;
    }

    public String getUrun_kodu(){
        return urun_kodu;
    }

    public String getAd(){
        return ad;
    }

    public void setAd(String ad){
        if(ad == null || ad.trim().isEmpty()){
            throw new IllegalArgumentException("Ürün adı boş veya null olamaz.");
        }
        this.ad = ad.trim();
    }

    public double getFiyat(){
        return fiyat;
    }

    public void setFiyat(double fiyat){
        if(fiyat <= 0){
            throw new IllegalArgumentException("Ürün fiyatı 0'dan bütük olmalıdır: "+fiyat);
        }
        this.fiyat = fiyat;
    }

    public int getStok_miktari(){
        return stok_miktari;
    }

    public void setStok_miktari(int stok_miktari)throws StokYetersizException{
        if(stok_miktari < 0){
            throw new StokYetersizException(this.urun_kodu, this.stok_miktari, Math.abs(stok_miktari));
        }
        this.stok_miktari = stok_miktari;
    }

    public float getAgirlik_kg(){
        return agirlik_kg;
    }

    public void setAgirlikKg(float agirlik_kg){
        if (agirlik_kg <= 0){
            throw new IllegalArgumentException("Ürün ağırlığı 0'dan büyük olmalıdır.");
        }
        this.agirlik_kg = agirlik_kg;
    }

    public char getRaf_blok_harfi() {
        return raf_blok_harfi;
    }

    public void setRaf_blok_harfi(char raf_blok_harfi) {
        char buyuk_harf = Character.toUpperCase(raf_blok_harfi);
        if(buyuk_harf < 'A' || buyuk_harf > 'Z'){
            throw  new IllegalArgumentException("Raf blok harfi A-Z arasında olmalıdır.");
        }
        this.raf_blok_harfi = buyuk_harf;
    }

    public byte getRaf_kat_no() {
        return raf_kat_no;
    }

    public void setRaf_kat_no(byte raf_kat_no) {
        if(raf_kat_no <1 || raf_kat_no > 10){
            throw new IllegalArgumentException("Raf kat numarası 1-10 arasında olmalıdır. ");
        }
        this.raf_kat_no = raf_kat_no;
    }

    public int getRaf_yatay() {
        return raf_yatay;
    }

    public void setRaf_yatay(int raf_yatay){
        if(raf_yatay < 0 || raf_yatay >= 10){
            throw new IllegalArgumentException("Raf yatay konumu 0-9 arasında olmalıdır.");
        }
        this.raf_yatay = raf_yatay;
    }

    public int getRaf_dikey() {
        return raf_dikey;
    }

    public void setRaf_dikey(int raf_dikey){
        if(raf_dikey < 0 || raf_dikey >= 10){
            throw new IllegalArgumentException("Raf dikey konumu 0-9 arasında olmalıdır.");
        }
        this.raf_dikey = raf_dikey;
    }

    @Override
    public int compareTo(Urun diger){
        return this.urun_kodu.compareTo(diger.urun_kodu);
    }

    @Override
    public boolean equals(Object o){
        if(this == o) return true;
        if(!(o instanceof Urun)) return false;
        Urun urun = (Urun) o;
        return Objects.equals(urun_kodu,urun.urun_kodu);
    }

    @Override
    public int hashCode(){
        return Objects.hash(urun_kodu);
    }

    @Override
    public String toString(){
        return String.format("[%s] %-18s | Kat: %-10s | Fiyat: %8.2f TL | Stok: %4d | Ağırlık: %5.2f kg | Raf: %s",
                urun_kodu, ad, kategori_getir(), fiyat, stok_miktari, agirlik_kg, raf_konum_kodu());
    }
}

