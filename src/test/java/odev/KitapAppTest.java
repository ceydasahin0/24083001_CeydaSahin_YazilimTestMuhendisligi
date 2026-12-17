//	Yazdığımız servisin doğru çalışıp çalışmadığını test eder.
package odev;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class KitapAppTest {
    // Daha hızlı ve daha güvenilir test için yanıt süresi sınırı (1saniye) koyuyoruz.
    private static final long SINIR_MS = 1000L;
    private KitapServisi servis;

    @BeforeEach
    void baslat() throws Exception {
        servis = new KitapServisi();
    }

    @AfterEach
    void kapat() {
        if (servis != null) servis.close();
    }

    private RequestSpecification istek() {
        // given() ile her çağrı için bağımsız bir istek hazırlanır.
        return given().baseUri(servis.adres()).accept(ContentType.JSON);
    }

    private ValidatableResponse kontrol(Response cevap, int kod, String adim) {
        System.out.printf("%s | HTTP %d | %d ms | %s%n",
                adim, cevap.statusCode(), cevap.time(), cevap.asString());
        return cevap.then().log().ifValidationFails()
                .statusCode(kod)
                .contentType(ContentType.JSON)
                .time(lessThan(SINIR_MS)); // Tam 1000 ms bile kabul edilmez.
    }

    private Response ekle(String ad, int sayfa) {
        Kitap kitap = new Kitap();
        kitap.setAd(ad);      // Set ile giriş verisini belirliyoruz.
        kitap.setSayfa(sayfa);
        return istek().contentType(ContentType.JSON).body(kitap)
                .when().post("/kitaplar");
    }

    @Test
    void mevcutKitabiGetir() {
        // GET ile yalnızca okuma yapılır. Doğru kaydı üç alandan doğrularız.
        Response cevap = istek().when().get("/kitaplar/1");
        kontrol(cevap, 200, "TC01 GET")
                .body("id", equalTo(1), "ad", equalTo("Çalıkuşu"), "sayfa", equalTo(400));
    }

    @Test
    void ekleVeGeriOku() {
        // post ve get aynı senaryoda. Önce geçerli en küçük sayfa sayısını deneriz.
        Response cevap = ekle("Kısa Öykü", 1);
        int id = kontrol(cevap, 201, "TC02 POST")
                .body("id", greaterThan(1), "ad", equalTo("Kısa Öykü"), "sayfa", equalTo(1))
                .extract().path("id");

        // POST yanıtı tek başına kaydın saklandığını kanıtlamaz.
        // Dönen kimliği URL içine koyup kaydı servisten yeniden isteriz.
        Response okunan = istek().when().get("/kitaplar/{id}", id);
        kontrol(okunan, 200, "TC02 GET")
                .body("id", equalTo(id), "ad", equalTo("Kısa Öykü"), "sayfa", equalTo(1));
    }

    @Test
    void bulunamayanKitap() {
        // Olumsuz testte doğru sonuç 404 ve beklenen hata mesajıdır.
        kontrol(istek().when().get("/kitaplar/999"), 404, "TC03 GET")
                .body("hata", equalTo("Kayıt bulunamadı"));
    }

    @Test
    void bosAdReddedilir() {
        // Sayfa geçerli kaldığı için yalnızca ad kuralını sınarız.
        kontrol(ekle("   ", 12), 400, "TC04 POST")
                .body("hata", equalTo("Kitap adı zorunlu"));
    }

    @Test
    void sifirSayfaReddedilir() {
        // TC02 ile birlikte sınırın iki tarafını (0 ve 1) kontrol eder.
        kontrol(ekle("Kısa Öykü", 0), 400, "TC05 POST")
                .body("hata", equalTo("En az 1 sayfa gerekli"));
    }

    @Test
    void bozukJsonReddedilir() {
        Response cevap = istek().contentType(ContentType.JSON).body("{")
                .when().post("/kitaplar");
        kontrol(cevap, 400, "TC06 POST").body("hata", equalTo("Geçersiz JSON"));
    }
}

