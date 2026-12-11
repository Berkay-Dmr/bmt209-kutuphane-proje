import exception.GecersizVeriException;

import exception.KaynakMevcutDegilException;

import model.Dergi;

import model.Katalog;

import model.Kaynak;

import model.Kitap;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

public class KaynakTest {

    @Test
    void bosBaslikExceptionFirlatir(){
        assertThrows(GecersizVeriException.class, () -> new Kitap(" ", "Yazar", 2020, 1, 100, "978"));
    }
    @Test
    void gecersizYilExceptionFirlatir(){
        assertThrows(GecersizVeriException.class, () -> new Kitap("Deneme", "Yazar", 1400, 1, 100, "978"));
    }
    @Test
    void stokBitinceExceptionFirlatir () throws KaynakMevcutDegilException{

        Dergi d = new Dergi("Bilim", "TUBITAK", 2025, 1, 50, "Ocak");
        d.oduncVer();
        assertEquals(0,d.getMevcutAdet());

        assertThrows(KaynakMevcutDegilException.class, () -> d.oduncVer());

    }
    @Test
    void cezaHesaplaDogruCalismali(){
        Kitap k = new Kitap("Temiz Kod", "Robert Martin", 2008, 3, 464, "978");
        LocalDate teslim = LocalDate.of(2026, 12, 1);
        assertEquals(0.0, k.cezaHesapla(teslim, teslim), 0.001);
        assertEquals(7.5, k.cezaHesapla(teslim, LocalDate.of(2026, 12, 4)), 0.001);

    }
    @Test
    void katalogYilaGoreSiralamali(){
        Katalog<Kaynak> katalog = new Katalog<>();
        katalog.ekle(new Kitap("Modern Java", "Yazar A", 2022, 2, 300, "111"));
        katalog.ekle(new Dergi("Bilim Teknik", "TUBITAK", 2015, 3, 120, "Mart"));
        katalog.sirala(Kaynak.YIL_SIRALI);
        assertEquals(2015, katalog.getKayitlar().get(0).getYayinYili());
    }

}
