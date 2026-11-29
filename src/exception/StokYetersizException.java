package exception;

public class StokYetersizException extends Exception{
    private final String urun_kodu;
    private final int mevcut_stok;
    private final int istenen_miktar;

    public StokYetersizException(String mesaj){
        super(mesaj);
        this.urun_kodu = "BILINMIYOR";
        this.mevcut_stok = 0;
        this.istenen_miktar = 0;
    }

    public StokYetersizException(String urun_kodu, int mevcut_stok, int istenen_miktar){
        super("Stok yetersiz! Ürün: " + urun_kodu + " | Mevcut: " + mevcut_stok + " | İstenen: "+ istenen_miktar);
        this.urun_kodu = urun_kodu;
        this.mevcut_stok = mevcut_stok;
        this.istenen_miktar = istenen_miktar;
    }

    public String getUrun_kodu(){
        return urun_kodu;
    }
    public int getMevcut_stok(){
        return mevcut_stok;
    }
    public int getIstenen_miktar(){
        return istenen_miktar;
    }
}
