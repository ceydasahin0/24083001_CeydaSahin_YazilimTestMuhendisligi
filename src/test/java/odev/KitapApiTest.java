package odev;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class KitapApiTest {
    // Eşik her HTTP çağrısı için geçerlidir. 1000 ms tam olarak 1 saniyedir.
    private static final long SINIR_MS = 1000L;
    private KitapServisi servis;

    @BeforeEach
    void baslat() throws Exception {
        // Her senaryo temiz veriyle başlar, testlerin sırası sonucu değiştirmez.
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
        // REST Assured süreyi milisaniye cinsinden ölçer. Başarısız olursa
        // durum kodunu ve gövdeyi görmek için yanıtın tamamını yazdırırız.
        System.out.printf("%s | HTTP %d | %d ms | %s%n",
                adim, cevap.statusCode(), cevap.time(), cevap.asString());
        return cevap.then().log().ifValidationFails()
                .statusCode(kod)
                .contentType(ContentType.JSON)
                .time(lessThan(SINIR_MS)); // Tam 1000 ms bile kabul edilmez.
    }

    private Response ekle(String ad, int sayfa) {
        Kitap kitap = new Kitap();
        // Setter ile giriş verisini belirliyoruz. Jackson getter metotlarını
        // okuyarak örneğin {"ad":"Kısa Öykü","sayfa":1} gövdesini üretir.
        kitap.setAd(ad);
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
        // POST ve GET aynı senaryoda. Önce geçerli en küçük sayfa sayısını deneriz.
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
        // Nesne dönüştürücü geçerli JSON üreteceği için eksik gövdeyi elle yazıyoruz.
        Response cevap = istek().contentType(ContentType.JSON).body("{")
                .when().post("/kitaplar");
        kontrol(cevap, 400, "TC06 POST").body("hata", equalTo("Geçersiz JSON"));
    }
}

