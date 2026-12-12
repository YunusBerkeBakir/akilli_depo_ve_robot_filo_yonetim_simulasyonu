package service;

import model.Robot;
import model.SarjEdilebilir;
import model.TasimaRobotu;
import util.KonsolRenk;

import java.util.List;

public class RobotSarjThread implements Runnable{
    private final List<Robot> filo;
    private final int esik_seviye;

    public RobotSarjThread(List<Robot> filo,int esik_seviye){
        this.filo = filo;
        this.esik_seviye = esik_seviye;
    }

    @Override
    public void run(){
        System.out.println(KonsolRenk.bilgi("[ŞARJ SERVİSİ] Filo batarya taraması başlatıldı (Eşik: %" + esik_seviye + ")..."));
        int sarj_edilen_sayisi = 0;

        try{
            for(Robot robot : filo){
                if(robot instanceof  SarjEdilebilir){
                    SarjEdilebilir sarj_cihazi = (SarjEdilebilir) robot;
                    if(sarj_cihazi.bataryaOlcu()<=esik_seviye){
                        if(robot instanceof TasimaRobotu){
                            TasimaRobotu tr = (TasimaRobotu) robot;
                            tr.hedefeGit(0,9);
                        }
                        System.out.println(KonsolRenk.uyari("-> " + robot.getRobotId()
                                + " düşük batarya (%" + sarj_cihazi.bataryaOlcu() + "), şarja alındı..."));
                        Thread.sleep(350);
                        sarj_cihazi.sarjEt(Robot.MAKS_BATARYA - sarj_cihazi.bataryaOlcu());
                        sarj_edilen_sayisi++;
                        System.out.println(KonsolRenk.basari("-> " + sarj_cihazi.sarjDurumuGetir() + " (%100 Tamamlandı)"));
                    }
                }
            }
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
            System.out.println(KonsolRenk.hata("[ŞARJ SERVİSİ] Şarj işlemi kesintiye uğradı."));
        }
        if(sarj_edilen_sayisi == 0){
            System.out.println(KonsolRenk.basari("[ŞARJ SERVİSİ] Şarj ihtiyacı olan robot bulunamadı."));
        }
    }
}
