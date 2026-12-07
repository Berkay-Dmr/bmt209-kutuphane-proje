package service;

import model.*;
import exception.*;
import util.GirdiOkuyucu;
import thread.IadeHatirlatici;
import thread.OduncSimulasyonGorevi;
import java.io.IOException;
import java.time.format.DateTimeParseException;
import java.util.*;
import util.TarihYardimcisi;

/**
 * Kütüphane otomasyon sisteminin konsol tabanlı kullanıcı arayüzü katmanıdır.
 * Kullanıcıdan GirdiOkuyucu aracılığıyla aldığı girdileri ilgili servis sınıflarına yönlendirir.
 * Çok biçimlilik ve iş parçacığı (thread) gösterimlerini çalıştırır ve oluşan excepitonları yakalar.
 */
public class MenuYoneticisi{
    //Merkezi verilere ve dosya kayıt metotlarına erişmek için Singleton KutuphaneDeposu instance'ı.
    private final KutuphaneDeposu depo = KutuphaneDeposu.getInstance();
    //KaynakServisi işlemlerini yürüten servis nesnesi
    private final KaynakServisi kaynakServisi = new KaynakServisi();
    //UyeServisi işlemlerini yürüten servis nesnesi
    private final UyeServisi uyeServisi = new UyeServisi();
    //OduncServisi işlemlerini yürüten servis nesnesi
    private final OduncServisi oduncServisi = new OduncServisi();
    //Arka planda geciken ödünçleri tarayan IadeHatirlatici thread referansı
    private IadeHatirlatici hatirlatici;

    //Ana menüdeki 12 işlem seçeneğini tutan sabit (constant) 1 boyutlu sabit dizi
    private static final String[] MENU_SECENEKLERI = {"Kaynak Ekle", "Kaynakları Listele", "Kaynak Ara", "Kaynak Sil", "Uye Ekle", "Uyeleri Listele", "Odunc Ver", "Iade Al", "Geciken Oduncler ve Ceza Raporu", "Uye Odunc Gecmisi", "Es Zamanli Odunc Simulasyonu", "Iade Hatirlatici Baslat / Durdur"};

    /**
     * do-while döngüsü içinde MENU_SECENEKLERI dizisini for ile ekrana basar ve switch yapısıyla 12 menü seçeneğini ilgili yardımcı metotlara yönlendirir.
     * try bloğunun ardından istisnaları özelden genele doğru sıralanan çoklu catch bloklarıyla yakalar ve finally bloğunda işlem sonu bitişi yazar.
     * 0 ile çıkışta aktif hatirlatici thread'ini durdurur ve verileri kalıcı hale getirir.
     */
    public void baslat(){
        int secim=0;
        do{
            System.out.println("KUTUPHANE SISTEMI YONETIM MENUSU");
            for(int i=0; i<MENU_SECENEKLERI.length; i++){
                System.out.println(i+1+")"+ MENU_SECENEKLERI[i]);
            }
            System.out.println("0) Cikis");
            secim = GirdiOkuyucu.okuInt("Seciminiz: ");
            try{
                switch(secim){
                    case 1:
                        kaynakEkle();
                        break;
                    case 2:
                        kaynaklariListele();
                        break;
                    case 3:
                        kaynakAra();
                        break;
                    case 4:
                        kaynakSil();
                        break;
                    case 5:
                        uyeEkle();
                        break;
                    case 6:
                        uyeListele();
                        break;
                    case 7:
                        oduncVer();
                        break;
                    case 8:
                        iadeAl();
                        break;
                    case 9:
                        gecikenlerRaporu();
                        break;
                    case 10:
                        uyeOduncGecmisi();
                        break;
                    case 11:
                        esZamanliSimulasyon();
                        break;
                    case 12:
                        hatirlaticiKontrol();
                        break;
                    case 0:
                        if(hatirlatici != null){
                            hatirlatici.durdur();
                        }
                        depo.verileriKaydet();
                        System.out.println("Veriler kaydedildi. Cikis yapiliyor...");
                        break;
                    default:
                        System.out.println("Gecersiz Secim!");
                }
            }
            catch (KaynakMevcutDegilException | KayitBulunamadiException e){
                System.out.println("HATA!: " +e.getMessage());
            }
            catch(OduncLimitiAsildiException | GecersizVeriException e){
                System.out.println("UYARI!: " +e.getMessage());
            }
            catch(DateTimeParseException e){
                System.out.println("Tarih bicimi gecersiz! (gg.aa.yyyy)");
            }
            catch (IOException e){
                System.out.println("Dosya Hatasi!: " +e.getMessage());
            }
            catch (Exception e){
                System.out.println("Beklenmeyen Hata!: " +e.getMessage());
            }
            finally {
                if (secim != 0){
                    System.out.println("ISLEM TAMAMLANDI...");
                }
            }
        }
        while(secim != 0);
    }

    /**
     *Kullanıcıdan tür seçimi ve ortak alanları alır.
     * .txt dosya formatındaki ; ayırıcısının bozulmaması için metinlerdeki ; işareti , ile değiştirilir.
     * Upcasting ile üst sınıf referansı altında switch ile Kitap, DersKitabi (dönem bilgisi için byte explicit tip dönüşümüyle), Dergi nesnesi üretir.
     * Kaynağı servise ekler, dosyaya kaydeder ve yeni.kaynakTuru() ile onay mesajı yazdırır.
     * @throws IOException (kaydedilirken oluşan input/output hatalarında fırlatılır)
     */
    private void kaynakEkle() throws IOException{
        int tur = GirdiOkuyucu.okuInt("Kaynak Türü Seçiniz (1: Kitap, 2: Ders Kitabi, 3: Dergi): ");
        String baslik = GirdiOkuyucu.okuSatir("Baslik: ").replace(";", ",");
        String yazar = GirdiOkuyucu.okuSatir("Yazar: ").replace(";", ",");
        int yil = GirdiOkuyucu.okuInt("Yayin Yili: ");
        int adet = GirdiOkuyucu.okuInt("Adet: ");

        int id = depo.yeniKaynakId();
        Kaynak yeni = null;

        switch (tur){
            case 1:
                int sayfa = GirdiOkuyucu.okuInt("Sayfa Sayisi: ");
                String isbn = GirdiOkuyucu.okuSatir("ISBN: ").replace(";", ",");
                yeni = new Kitap(id, baslik, yazar, yil, adet, adet, sayfa, isbn);
                break;
            case 2:
                int dkSayfa = GirdiOkuyucu.okuInt("Sayfa Sayisi: ");
                String dkIsbn = GirdiOkuyucu.okuSatir("ISBN: ").replace(";", ",");
                String dersKodu = GirdiOkuyucu.okuSatir("Ders Kodu: ").replace(";", ",");
                byte donem = (byte) GirdiOkuyucu.okuInt("Donem (1-8): ");
                yeni = new DersKitabi(id, baslik, yazar, yil, adet, adet, dkSayfa, dkIsbn, dersKodu, donem);
                break;
            case 3:
                int sayiNo = GirdiOkuyucu.okuInt("Sayi No: ");
                String yayinAyi = GirdiOkuyucu.okuSatir("Yayin Ayi: ").replace(";", ",");
                yeni = new Dergi(id, baslik, yazar, yil, adet, adet, sayiNo, yayinAyi);
                break;
            default:
                throw new GecersizVeriException("Gecersiz kaynak turu secildi!");
        }
        kaynakServisi.kaynakEkle(yeni);
        depo.verileriKaydet();
        System.out.println(yeni.kaynakTuru() + " basariyla eklendi. (ID: " + id + ")");
    }

    /**
     * Kullanıcı seçimine göre KaynakServisi içindeki overloaded listele ve listele(Comparator) metotlarını çağırır.
     * Liste üzerinde dönerken çok biçimlilik kullanılarak aynı çağrının alt sınıflarda farklı sonuçlar verdiğini ekrana basar.
     */
    private void kaynaklariListele(){
        int secim = GirdiOkuyucu.okuInt("Siralama (1: Baslik, 2: Yayin Yili, 3: Yazar): ");
        List<Kaynak> liste;

        if (secim == 2){
            liste = kaynakServisi.listele(Kaynak.YIL_SIRALI);
        }
        else if (secim == 3){
            liste = kaynakServisi.listele(Kaynak.YAZAR_SIRALI);
        }
        else{
            liste = kaynakServisi.listele(); // Başlığa göre doğal sıralama
        }

        if (liste.isEmpty()) {
            System.out.println("Sistemde kayitli kaynak bulunmuyor.");
            return;
        }

        for(Kaynak k: liste){
            k.bilgiYazdir();
            System.out.println(" TUR: " + k.kaynakTuru() + ", MAX ODUNC: " + k.maxOduncSuresi() + " gun, GUNLUK CEZA: " + k.getGunlukCeza() + " TL");
        }
    }

    /**
     *Kullanıcının seçtiği aramaya göre 3 overload edilmiş ara() metodunu switch ile çağırır ve eşleşen kaynakları listeler.
     */
    private void kaynakAra(){
        int secim = GirdiOkuyucu.okuInt("Arama Tipi (1: Baslik/Yazar, 2: Yayin Yili, 3: Yazar ve Yil): ");
        List<Kaynak> sonuc;

        switch (secim) {
            case 1:
                String anahtar = GirdiOkuyucu.okuSatir("Aranacak kelime: ");
                sonuc = kaynakServisi.ara(anahtar);
                break;
            case 2:
                int yil = GirdiOkuyucu.okuInt("Yayin yili: ");
                sonuc = kaynakServisi.ara(yil);
                break;
            case 3:
                String yazar = GirdiOkuyucu.okuSatir("Yazar adi: ");
                int yil2 = GirdiOkuyucu.okuInt("Yayin yili: ");
                sonuc = kaynakServisi.ara(yazar, yil2);
                break;
            default:
                throw new GecersizVeriException("Gecersiz arama secimi!");
        }

        if (sonuc.isEmpty()) {
            System.out.println("Arama kriterine uygun kaynak bulunamadi.");
        } else {
            for (Kaynak k : sonuc) {
                k.bilgiYazdir();
            }
        }
    }

    /**
     *Girilen ID'ye sahip kaynağı bulup bilgilerini gösterir.
     * Kullanıcıdan onay alır (e/E) ve onaylanırsa kaynağı katalogdan silip güncel durumu dosyaya kaydeder.
     * @throws KayitBulunamadiException (girilen ID'ye ait kaynak bulunamazsa fırlatılır.)
     * @throws IOException (güncel veriler dosyaya yazılırken hata oluşursa fırlatılır.)
     */
    private void kaynakSil() throws KayitBulunamadiException, IOException{
        int id = GirdiOkuyucu.okuInt("Silinecek kaynak ID: ");
        Kaynak k = kaynakServisi.idIleGetir(id);
        k.bilgiYazdir();

        String onay = GirdiOkuyucu.okuSatir("Bu kaynagi silmek istediginize emin misiniz? (E/H): ");
        if (onay.equalsIgnoreCase("E")) {
            kaynakServisi.kaynakSil(id);
            depo.verileriKaydet();
            System.out.println("Kaynak silindi.");
        } else {
            System.out.println("Silme islemi iptal edildi.");
        }
    }

    /**
     *Üye türünü ve temel kimlik/iletişim bilgilerini alır.
     * if-else ile üst sınıf referansı altında alt sınıf nesneleri oluşturulur.
     * uyeServisi üzerinden kaydeder ve verileri dosyaya yazar.
     * @throws IOException (veriler dosyaya yazılırken giriş/çıkış hatası olursa fırlatılır.)
     */
    private void uyeEkle() throws IOException {
        int tur = GirdiOkuyucu.okuInt("Uye Turu (1: Ogrenci, 2: Akademisyen): ");
        String ad = GirdiOkuyucu.okuSatir("Ad: ").replace(";", ",");
        String soyad = GirdiOkuyucu.okuSatir("Soyad: ").replace(";", ",");
        String eposta = GirdiOkuyucu.okuSatir("E-posta: ").replace(";", ",");
        long telefon = Long.parseLong(GirdiOkuyucu.okuSatir("Telefon (rakam): "));

        int uyeNo = depo.yeniUyeId();
        Uye yeniUye;

        if (tur == 1) {
            String bolum = GirdiOkuyucu.okuSatir("Bolum: ").replace(";", ",");
            int sinif = GirdiOkuyucu.okuInt("Sinif: ");
            yeniUye = new OgrenciUye(uyeNo, ad, soyad, eposta, telefon, 0.0, bolum, sinif);
        } else if (tur == 2) {
            String unvan = GirdiOkuyucu.okuSatir("Unvan (Dr., Prof. vb.): ").replace(";", ",");
            String birim = GirdiOkuyucu.okuSatir("Birim/Fakulte: ").replace(";", ",");
            yeniUye = new AkademisyenUye(uyeNo, ad, soyad, eposta, telefon, 0.0, unvan, birim);
        } else {
            throw new GecersizVeriException("Gecersiz uye turu secildi!");
        }

        uyeServisi.uyeEkle(yeniUye);
        depo.verileriKaydet();
        System.out.println("Uye basariyla kaydedildi. (Uye No: " + uyeNo + ")");
    }

    /**
     * Kayıtlı üyeleri listelerken çok biçimlilik gereği maxOduncAdedi ve oduncSuresiGun metotlarının öğrenci ve akademisyen üyelerde farklı çalıştığını gösterir.
     * instanceof ve downcasting kullanarak OgrenciUye için bölüm/sınıf , AkademisyenUye için unvan/birim bilgilerini yazdırır.
     */
    private void uyeListele(){
        List<Uye> liste = uyeServisi.listele();
        if (liste.isEmpty()) {
            System.out.println("Sistemde kayitli uye bulunmuyor.");
            return;
        }

        for (Uye u : liste) {
            u.bilgiYazdir();
            System.out.print(" ODUNC LIMITI: " + u.maxOduncAdedi()
                    + " kitap, SURE: " + u.oduncSuresiGun() + " gun");
            if (u instanceof OgrenciUye ogr) {
                System.out.println(" | Bolum: " + ogr.getBolum() + ", " + ogr.getSinif() + ". Sinif");
            } else if (u instanceof AkademisyenUye aka) {
                System.out.println(" | Unvan: " + aka.getUnvan() + " - " + aka.getBirim());
            } else {
                System.out.println();
            }
        }
    }

    /**
     *Kullanıcıdan üye ve kaynak numaralarını alarak ödünç kaydı oluşturur. Güncel durumu dosyaya kaydeder.
     * TarihYardimcisi ile son teslim tarihini ekrana yazdırır.
     * @throws KayitBulunamadiException (üye veya kaynak sistemde bulunmazsa fırlatılır)
     * @throws KaynakMevcutDegilException (kaynağın stoğu kalmamışsa fırlatılır)
     * @throws IOException (dosyaya kaydetme sırasında hata oluşursa fırlatılır)
     */
    private void oduncVer() throws KayitBulunamadiException, KaynakMevcutDegilException, IOException{
        int uyeNo = GirdiOkuyucu.okuInt("Uye No: ");
        int kaynakId = GirdiOkuyucu.okuInt("Kaynak ID: ");

        Odunc o = oduncServisi.oduncVer(uyeNo, kaynakId);
        depo.verileriKaydet();

        System.out.println("Odunc islemi basarili! Son Teslim Tarihi: " + TarihYardimcisi.yazi(o.getSonTeslimTarihi()));
    }

    /**
     *İade edilecek üye ve kaynak numaralarını alarak oduncServisi içindeki iadeAl metodunu çalıştırır ve değişiklikleri dosyaya kaydeder.
     * Gecikme cezası varsa ondalıklı ceza tutarını açık (explicit) tür dönüşümü ile tam sayıya yuvarlayarak ekrana yazdırır.
     * @throws KayitBulunamadiException (üyeye ait aktif ödünç kaydı bulunmazsa fırlatılır)
     * @throws IOException (dosyaya yazma sırasında hata oluşursa fırlatılır)
     */
    private void iadeAl() throws KayitBulunamadiException, IOException{
        int uyeNo = GirdiOkuyucu.okuInt("Uye No: ");
        int kaynakId = GirdiOkuyucu.okuInt("Iade Edilecek Kaynak ID: ");

        double ceza = oduncServisi.iadeEt(uyeNo, kaynakId);
        depo.verileriKaydet();

        if (ceza > 0) {
            int yuvarlanmisCeza = (int) ceza;
            System.out.println("Iade alindi. Gecikme Cezasi: " + ceza + " TL (Tam sayi: " + yuvarlanmisCeza + " TL)");
        } else {
            System.out.println("Iade zamaninda alindi. Gecikme cezasi yok.");
        }
    }

    /**
     *OduncServisi içindeki gecikenler metodu ile teslim tarihi geçmiş aktif kayıtları String.format kullanarak hizalı biçimde listeler.
     * 2 boyutlu CEZA_TARIFESI dizisini iç içe iki for döngüsü ile gezerek günlük ceza tarifesi tablosunu ekrana yazar.
     */
    private void gecikenlerRaporu() {
        List<Odunc> liste = oduncServisi.gecikenler();
        if (liste.isEmpty()) {
            System.out.println("Geciken odunc kaydi bulunmuyor.");
        } else {
            System.out.println("GECIKEN ODUNCLER");
            for (Odunc o : liste) {
                System.out.println(String.format("Uye: %-15s | Kaynak: %-20s | Son Teslim: %s",
                        o.getUye().getAd() + " " + o.getUye().getSoyad(),
                        o.getKaynak().getBaslik(),
                        TarihYardimcisi.yazi(o.getSonTeslimTarihi())));
            }
        }
        System.out.println("GUNLUK CEZA TARIFESI (TL)");
        String[] uyeTurleri = {"Ogrenci", "Akademisyen"};
        System.out.println("Uye Turu     | Kitap | Ders Kitabi | Dergi");
        for (int i = 0; i < KutuphaneDeposu.CEZA_TARIFESI.length; i++) {
            System.out.print(String.format("%-12s |", uyeTurleri[i]));
            for (int j = 0; j < KutuphaneDeposu.CEZA_TARIFESI[i].length; j++) {
                System.out.print(String.format(" %6.2f |", KutuphaneDeposu.CEZA_TARIFESI[i][j] ));
            }
            System.out.println();
        }
    }

    /**
     *iç içe Map ve List yapısından ilgili üyenin ödünç geçmişini sorgular.
     * Her kayıt için ternary operatörü kullanarak iade edilip edilmediğini tarih bilgisi ile yazdırır.
     */
    private void uyeOduncGecmisi() {
        int uyeNo = GirdiOkuyucu.okuInt("Gecmisi goruntulenecek Uye No: ");
        List<Odunc> gecmis = oduncServisi.uyeOduncleri(uyeNo);

        if (gecmis.isEmpty()) {
            System.out.println("Bu uyeye ait odunc gecmisi bulunamadi.");
            return;
        }

        for (Odunc o : gecmis) {
            String durum = o.iadeEdildiMi() ? "Iade Edildi (" + TarihYardimcisi.yazi(o.getIadeTarihi()) + ")" : "Aktif (Son Teslim: " + TarihYardimcisi.yazi(o.getSonTeslimTarihi()) + ")";
            System.out.println("- " + o.getKaynak().getBaslik() + " | Alis: " + TarihYardimcisi.yazi(o.getAlisTarihi()) + " | Durum: " + durum);
        }
    }

    /**
     *threadDemosu metodunu önce false (korumasız/race condition) ardından true (korumalı/synchronized) olarak çalıştırır.
     * Bu sayede çoklu iş parçacığı ortamında eş zamanlı stok erişiminin farkını gösterir.
     * @throws InterruptedException (İş parçacıkları beklenirken kesinti oluşursa fırlatılır)
     */
    private void esZamanliSimulasyon() throws InterruptedException {
        System.out.println("1) KORUMASIZ Simulasyon Basliyor...");
        threadDemosu(false);

        System.out.println("2) KORUMALI (synchronized) Simulasyon Basliyor...");
        threadDemosu(true);
    }

    /**
     *Ana depoya eklemeden stoğu olan geçici bir demo kaynağı oluşturur ve OduncSimulasyonGorevi kullanan 5 ayrı Thread başlatır.
     * Tüm iş parçacıkları tamamlanmadan sonuç yazdırılmaması için join() ile bekler ve başarılı ödünç sayısı ile kalan stoğu ekrana yazdırır.
     * @param guvenli (true ise synchronized korumalı blok, false ise korumasız blok çalıştırılır)
     * @throws InterruptedException (join() beklemesi sırasında thread kesintiye uğrarsa)
     */
    private void threadDemosu(boolean guvenli) throws InterruptedException {
        Kaynak demo = new Kitap(9999, "Demo Kitap", "Demo Yazar", 2024, 1, 1, 100, "0000");
        OduncSimulasyonGorevi.sifirla();

        List<Thread> threadler = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Thread t = new Thread(new OduncSimulasyonGorevi(demo, "Uye-" + i, guvenli));
            threadler.add(t);
            t.start();
        }

        for (Thread t : threadler) {
            t.join();
        }

        System.out.println("Basarili odunc sayisi: " + OduncSimulasyonGorevi.getBasarili() + " | Kalan stok: " + demo.getMevcutAdet());
    }

    /**
     *Arka planda çalışan daemon thread olan IadeHatirlatici aktif değilse kullanıcıdan alınan tarama aralığı ile başlatır (start()).
     * Zaten çalışıyorsa durdur() metodunu çağırarak güvenli biçimde sonlandırır
     */
    private void hatirlaticiKontrol() {
        if (hatirlatici == null || !hatirlatici.isAlive()) {
            int saniye = GirdiOkuyucu.okuInt("Kontrol araligi (saniye, orn: 15): ");
            hatirlatici = new IadeHatirlatici(saniye);
            hatirlatici.start();
            System.out.println("Iade hatirlatici arka planda baslatildi.");
        } else {
            hatirlatici.durdur();
            hatirlatici = null;
            System.out.println("Iade hatirlatici durduruldu.");
        }
    }
}