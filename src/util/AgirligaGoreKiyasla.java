package util;

import model.Urun;

import java.util.Comparator;

public class AgirligaGoreKiyasla implements Comparator<Urun> {
    @Override
    public int compare(Urun u1, Urun u2) {
        return Float.compare(u1.getAgirlikKg(), u2.getAgirlikKg());
    }
}

