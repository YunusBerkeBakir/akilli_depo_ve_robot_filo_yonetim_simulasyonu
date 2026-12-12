package service;

import model.Urun;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Depo <T extends Urun>{
    private final List<T> envanter_listesi;

    public Depo(){
        this.envanter_listesi = new ArrayList<>();
    }

    public void urun_ekle(T urun){
        if(urun != null){
            envanter_listesi.add(urun);
        }
    }

    public boolean urun_cikar(T urun){
        return envanter_listesi.remove(urun);
    }

    public T urun_getir(int indeks){
        if(indeks < 0 || indeks >= envanter_listesi.size()){
            throw new IndexOutOfBoundsException("Geçersiz depo indeksi: "+ indeks);
        }
        return envanter_listesi.get(indeks);
    }

    public void urun_guncelle(int indeks, T yeni_urun){
        if (indeks >= 0 && indeks < envanter_listesi.size() && yeni_urun != null){
            envanter_listesi.set(indeks, yeni_urun);
        }
    }

    public List<T> tum_urunleri_getir(){
        return envanter_listesi;
    }

    public int kayit_sayisi(){
        return envanter_listesi.size();
    }

    public void dogal_sirala(){
        Collections.sort(envanter_listesi);
    }

    public <E> void islem_logla(E veri){
        System.out.println("DEPO-LOG " + String.valueOf(veri));
    }

    public <K extends Comparable<K>> K maksimum_degeri_bul(K ilk, K ikinci){
        return ilk.compareTo(ikinci) >= 0 ? ilk : ikinci;
    }

    public double toplam_envanter_degeri(List<? extends Urun> urun_listesi){
        double toplam = 0.0;
        for (Urun u : urun_listesi){
            toplam += u.toplam_stok_degeri();
        }
        return toplam;
    }



}
