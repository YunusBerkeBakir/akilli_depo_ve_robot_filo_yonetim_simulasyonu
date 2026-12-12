package util;

public final class MesafeHesaplayici {
    private MesafeHesaplayici(){}

    public static int manhattan_mesafesi_hesapla(int x1, int y1, int x2, int y2){
        return Math.abs(x1 - x2) + Math.abs(y1-y2);
    }

    public static double uygunluk_skoru_hesapla(int batarya_yuzde,int mesafe,double kapasite, double gereken_agirlik){
        if(kapasite < gereken_agirlik){
            return -1.0;
        }
        double kapasite_orani = (gereken_agirlik/kapasite)*100.0;
        int mesafe_cezasi_mod = mesafe % 2;
        double ham_skor = (batarya_yuzde*0.45) - (mesafe * 2.5)+ (kapasite_orani *0.25)-mesafe_cezasi_mod;
        int yuvarlanmis = (int)Math.round(ham_skor*100);
        return yuvarlanmis / 100.0;
    }
}
