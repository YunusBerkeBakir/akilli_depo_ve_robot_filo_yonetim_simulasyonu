package service;

import exception.StokYetersizException;
import model.PaketlemeRobotu;
import model.Siparis;
import model.SiparisDurumu;
import model.TasimaRobotu;
import model.Urun;
import util.KonsolRenk;

public class SimulasyonThread extends Thread {
    private final DepoYonetici yonetici;
    private final TasimaRobotu tasima_robotu;
    private final PaketlemeRobotu paketleme_robotu;
    private final Siparis siparis;
    private final Urun hedef_urun;

    public SimulasyonThread(String thread_adi, DepoYonetici yonetici,TasimaRobotu tasima_robotu,
                            PaketlemeRobotu paketleme_robotu, Siparis siparis, Urun hedef_urun){
        super(thread_adi);
        this.yonetici = yonetici;
        this.tasima_robotu = tasima_robotu;
        this.paketleme_robotu = paketleme_robotu;
        this.siparis = siparis;
        this.hedef_urun = hedef_urun;
    }

    @Override
    public void run(){
        try{
            System.out.println(KonsolRenk.bilgi("[" + getName() + "] Başlatıldı -> Sipariş: "
                    + siparis.getSiparisNo() + " | Robot: " + tasima_robotu.getRobotId()));

            yonetici.stok_dus(hedef_urun.getUrunKodu(),siparis.getAdet());

            siparis.setDurum(SiparisDurumu.TASINIYOR);
            tasima_robotu.setAktifSiparisNno(siparis.getSiparisNo());
            tasima_robotu.hedefeGit(hedef_urun.getRafX(),hedef_urun.getRafY());
            Thread.sleep(400);

            tasima_robotu.hedefeGit(9,9);
            tasima_robotu.gorevYap();
            Thread.sleep(400);

            siparis.setDurum(SiparisDurumu.PAKETLENIYOR);
            if(paketleme_robotu != null){
                paketleme_robotu.gorevYap();
            }
            siparis.setDurum(SiparisDurumu.TAMAMLANDI);
            tasima_robotu.setAktifSiparisNno("YOK");
            System.out.println(KonsolRenk.basari("[" + getName() + "] " + siparis.getSiparisNo()
                    + " başarıyla tamamlandı! Kalan stok (" + hedef_urun.getUrunKodu() + "): "
                    + hedef_urun.getStokMiktari()));



        }catch (StokYetersizException e){
            siparis.setDurum(SiparisDurumu.IPTAL);
            System.out.println(KonsolRenk.hata("[" + getName() + "] Eş zamanlı stok çakışması önlendi -> " + e.getMessage()));
        }catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(KonsolRenk.uyari("[" + getName() + "] Simülasyon kesintiye uğradı."));
        }

    }


}
