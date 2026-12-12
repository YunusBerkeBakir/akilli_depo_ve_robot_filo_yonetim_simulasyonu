package util;

import model.Urun;

import java.util.Comparator;

public class FiyataGoreKiyasla implements Comparator<Urun> {
    @Override
    public int compare(Urun u1, Urun u2){
        return Double.compare(u2.getFiyat(),u1.getFiyat());
    }
}
