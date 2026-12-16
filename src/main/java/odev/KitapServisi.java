package odev;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;

/** Küçük bir yerel HTTP servisi. Sunucu kapanınca geçici kayıtlar silinir. */
public final class KitapServisi implements AutoCloseable {
    private final ObjectMapper json = new ObjectMapper();
    private final HttpServer sunucu;
    // Bu örnekte tek sunucu iş parçacığı istekleri sırayla işler.
    private final Map<Integer, Kitap> kitaplar = new HashMap<>();
    private int sonrakiId = 2;

    public KitapServisi() throws IOException {
        // Sabit örnek veri sayesinde GET testi POST testine bağlı kalmaz.
        Kitap ornek = new Kitap();
        ornek.setAd("Çalıkuşu");
        ornek.setSayfa(400);
        kitaplar.put(1, ornek);

        // 127.0.0.1 yalnızca bu bilgisayardan erişime izin verir.
        // Port 0, işletim sisteminden boş bir port seçmesini ister.
        sunucu = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        sunucu.createContext("/", this::isle);
        sunucu.start();
    }

    public String adres() {
        return "http://127.0.0.1:" + sunucu.getAddress().getPort();
    }

    private void isle(HttpExchange istek) throws IOException {
        // try bloğu bittiğinde bağlantıya ait kaynaklar serbest bırakılır.
        try (istek) {
            String yol = istek.getRequestURI().getPath();
            String metot = istek.getRequestMethod();
            if ("POST".equals(metot) && "/kitaplar".equals(yol)) {
                ekle(istek);
                return;
            }
            if ("GET".equals(metot) && yol.matches("/kitaplar/[0-9]{1,9}")) {
                int id = Integer.parseInt(yol.substring("/kitaplar/".length()));
                Kitap kitap = kitaplar.get(id);
                if (kitap != null) {
                    yanit(istek, 200, kayit(id, kitap));
                    return;
                }
            }
            yanit(istek, 404, Map.of("hata", "Kayıt bulunamadı"));
        }
    }

    private void ekle(HttpExchange istek) throws IOException {
        Kitap kitap;
        try {
            // İstek gövdesindeki JSON verisini Kitap nesnesine çeviriyoruz.
            kitap = json.readValue(istek.getRequestBody(), Kitap.class);
        } catch (JsonProcessingException hata) {
            yanit(istek, 400, Map.of("hata", "Geçersiz JSON"));
            return;
        }
        // Kontrolleri kayıttan önce yapmak, hatalı verinin saklanmasını önler.
        if (kitap == null || kitap.getAd() == null || kitap.getAd().isBlank()) {
            yanit(istek, 400, Map.of("hata", "Kitap adı zorunlu"));
            return;
        }
        if (kitap.getSayfa() < 1) {
            yanit(istek, 400, Map.of("hata", "En az 1 sayfa gerekli"));
            return;
        }
        // Kimliği sunucu üretir. İstemci daha sonra bu kimlikle GET yapar.
        int id = sonrakiId++;
        kitaplar.put(id, kitap);
        yanit(istek, 201, kayit(id, kitap));
    }

    private Map<String, Object> kayit(int id, Kitap kitap) {
        return Map.of("id", id, "ad", kitap.getAd(), "sayfa", kitap.getSayfa());
    }

    private void yanit(HttpExchange istek, int kod, Object veri) throws IOException {
        // Türkçe harfler birden fazla bayt tutabilir. Uzunluğu bayt olarak bildiririz.
        byte[] govde = json.writeValueAsBytes(veri);
        istek.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        istek.sendResponseHeaders(kod, govde.length);
        istek.getResponseBody().write(govde);
    }

    @Override public void close() { sunucu.stop(0); }
}
