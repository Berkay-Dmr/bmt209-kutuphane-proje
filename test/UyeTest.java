import exception.GecersizVeriException;

import model.AkademisyenUye;

import model.OgrenciUye;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UyeTest {

@Test
void gecersizEpostaExceptionFirlatir(){
    assertThrows(GecersizVeriException.class, () ->new OgrenciUye("Berkay", "Demir", "berkay.mail.com", 5551234567L, "Bilgisayar", 2));

}
@Test
    void borcIslemleriVeHatalariCailsmali(){
    OgrenciUye u = new OgrenciUye("Berkay", "Demir", "berkay@gazi.edu.tr", 5551234567L, "Bilgisayar", 2);
    u.borcEkle(20.0);
    assertEquals(20.0,u.getBorc(), 0.001);
    u.borcode(5.00);
    assertEquals(15.0,u.getBorc(),0.001);
    assertThrows(GecersizVeriException.class, () -> u.borcEkle(-5.0));
    assertThrows(GecersizVeriException.class , ()-> u.borcode(50.0));

}

@Test
void uyeEsitlikVeTurFarklariDogruOlmali() {

    OgrenciUye u1 = new OgrenciUye(10, "Ali", "Yilmaz", "ali@gazi.edu.tr", 5551112233L, 0.0, "Bilgisayar", 1);
    OgrenciUye u2 = new OgrenciUye(10, "Veli", "Kaya", "veli@gazi.edu.tr", 5554445566L, 0.0, "Elektrik", 3);

    assertEquals(u1,u2);
    assertEquals(u1.hashCode(), u2.hashCode());
    AkademisyenUye a1 = new AkademisyenUye(20, "Ayse", "Demir", "ayse@gazi.edu.tr", 5557778899L, 0.0, "Doc. Dr.", "Teknoloji Fak.");
    assertNotEquals(u1.maxOduncAdedi(), a1.maxOduncAdedi());
}

}
