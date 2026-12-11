package model;
import exception.GecersizVeriException;
import util.Dogrulayici;
/** Kutuphane uyelerini temsil eden soyut temel siniftir. @author Berkay Demir */
public abstract class Uye{

    private static int sonNo = 0 ;
    public static final int MAKS_AD_UZUNLUGU = 40;


    /**ekrandaki bilgileri yazdırmak için metdou yazdık*/
    public void bilgiYazdir(){
        System.out.println(toString());
    }

    /**override ile equalsı ezdik ve istediğimiz şekilde kullanmaya çalıştık */
    @Override
    public boolean equals (Object o){
        if(this == o){
            return true;
        }
        else if (o == null || getClass() != o.getClass()){
            return false;
        }
        Uye diger = (Uye) o;
        return this.uyeNo == diger.uyeNo;
    }

    /**eauals override edilidi için hashcode de mecburen override edildi*/
    @Override
    public int hashCode(){
        return Integer.hashCode(uyeNo);
    }

    /**sayac ayarlamak için yazıldı ve gerekli koşullar kontrol edildi*/
    public static void sayaciAyarla(int enBuyukNo){
        if(enBuyukNo > sonNo){
            sonNo = enBuyukNo;
        }
    }
    private final int uyeNo;

    private final char uyeTuruKodu ;
    private String ad;
    private String soyad ;
    private String eposta;
    private long telefon;
    private double borc;
    private float gecikmeCarpani ;
    private boolean aktifMi; // gerekli olan alanları verdik ve mümkün olanlara ilk değerleri verildi

    /**
     * Uyenin tur kodunu ('O' veya 'A') dondurur.
     * @return uye turu kodu
     */
    public char getUyeTuruKodu() {
        return uyeTuruKodu;
    }

    /**
     * Uyenin mevcut gecikme borcunu dondurur.
     * @return borc tutari
     */
    public double getBorc() {
        return borc;
    }

    /**
     * Uye turune ait gecikme cezasi carpanini dondurur.
     * @return gecikme carpani
     */
    public float getGecikmeCarpani() {
        return gecikmeCarpani;
    }

    /**
     * Uyenin benzersiz numarasini dondurur.
     * @return uye numarasi
     */
    public int getUyeNo() {
        return uyeNo;
    }

    /**
     * Uyenin telefon numarasini dondurur.
     * @return telefon numarasi
     */
    public long getTelefon() {
        return telefon;
    }

    /**
     * Uyenin adini dondurur.
     * @return uye adi
     */
    public String getAd() {
        return ad;
    }

    /**
     * Uyenin e-posta adresini dondurur.
     * @return e-posta adresi
     */
    public String getEposta() {
        return eposta;
    }

    /**
     * Uyenin soyadini dondurur.
     * @return uye soyadi
     */
    public String getSoyad() {
        return soyad;
    }

    /**
     * Uyenin sistemde aktif olup olmadigini dondurur.
     * @return aktiflik durumu
     */
    public boolean isAktifMi(){
        return aktifMi;
    }

    /**
     * Uyenin adini dogrulayarak gunceller.
     * @param ad yeni uye adi
     * @throws GecersizVeriException ad bos veya 40 karakterden uzunsa firlatilir
     */
    public void setAd(String ad) {

        if (Dogrulayici.bosMu(ad) || ad.trim().length() > MAKS_AD_UZUNLUGU){
            throw new GecersizVeriException("İsim boş veya 40 karakterden uzun olamaz");
        }
        else{
            this.ad = ad;
        }
    }

    /**
     * Uyenin telefon numarasini gunceller.
     * @param telefon yeni telefon numarasi
     */
    public void setTelefon(long telefon) {
        this.telefon = telefon;
    }

    /**
     * Uyenin borc tutarini dogrulayarak gunceller.
     * @param borc yeni borc tutari
     * @throws GecersizVeriException borc negatifse firlatilir
     */
    public void setBorc(double borc) {
        if(borc<0){
            throw new GecersizVeriException("Borç eksi olamaz...");
        }
        else{
            this.borc = borc;
        }
    }

    /**
     * Uyenin gecikme cezasi carpanini gunceller.
     * @param gecikmeCarpani yeni gecikme carpani
     */
    public void setGecikmeCarpani(float gecikmeCarpani) {
        this.gecikmeCarpani = gecikmeCarpani;
    }

    /**
     * Uyenin soyadini dogrulayarak gunceller.
     * @param soyad yeni uye soyadi
     * @throws GecersizVeriException soyad bossa firlatilir
     */
    public void setSoyad(String soyad) {
        if(Dogrulayici.bosMu(soyad)){
            throw new GecersizVeriException("Soyad Boş olamaz");
        }
        else{
            this.soyad = soyad;
        }
    }

    /**
     * Uyenin aktiflik durumunu gunceller.
     * @param aktifMi yeni aktiflik durumu
     */
    public void setAktifMi(boolean aktifMi) {
        this.aktifMi = aktifMi;
    }

    /**
     * Uyenin e-posta adresini bicim kontrolunden gecirerek gunceller.
     * @param eposta yeni e-posta adresi
     * @throws GecersizVeriException e-posta gecersizse firlatilir
     */
    public void setEposta(String eposta) {
        if(!Dogrulayici.epostaGecerliMi(eposta)){
            throw new GecersizVeriException("Geçersiz e-posta adresi");
        }
        else{
            this.eposta =eposta;
        }
    }

    /**8 parametreli yapıcıyı yazdık ve içindeki gerekli atamaları yaptık*/
    protected Uye (int uyeNo, String ad, String soyad, String eposta, long telefon, double borc, char uyeTuruKodu, float gecikmeCarpani) {
        this.uyeNo = uyeNo;
        setAd(ad);
        setSoyad(soyad);
        setEposta(eposta);
        this.telefon = telefon;
        this.uyeTuruKodu = uyeTuruKodu;
        this.gecikmeCarpani = gecikmeCarpani;

        setBorc(borc);
        this.aktifMi = true;
        sayaciAyarla(uyeNo);
    }

    /**burada da 7 parametreli yapıcıyı yaptık*/
    protected Uye(String ad, String soyad, String eposta, long telefon, double borc, char uyeTuruKodu, float gecikmeCarpani){
        this( ++sonNo,  ad , soyad,  eposta , telefon , borc ,  uyeTuruKodu , gecikmeCarpani);
    }

    /**yeni borç ekleme için metod yazıldı*/
    public void borcEkle(double tutar){
        if(tutar<= 0){
            throw new GecersizVeriException("tutar sıfırdan küçük ya da eşit olamaz");
        }
        else {
            this.borc+=tutar; // sırası ile metotları ekledik ve konrol koyduk
        }
    }

    /**borc odeme için metodu yazdık */
    public void borcode(double tutar){
        if(tutar <= 0 || tutar > this.borc){
            throw new GecersizVeriException("tutar sıfırdan küçük ya da eşit olamaz");
        }
        else{
            this.borc -= tutar;
        }
    }

    /** Üyenin aynı anda ödünç alabileceği maksimum kaynak sayısını döndürür. */
    public abstract int maxOduncAdedi();

    /** Üyenin bir kaynağı ödünç alabileceği maksimum gün sayısını döndürmesi sağlandı.. */
    public abstract int oduncSuresiGun();

    /** to string override ettik ve kullanılacak şekilde ayarladnı*/
    @Override
    public String toString(){
        return "üye no : " + uyeNo + " Ad : " + ad + " Soyad " + soyad + " Borç : " + borc ; // sırası ile toString metodu Override edildi
    }

}