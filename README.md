# Kitap servisi için otomatik regresyon testleri

Java 17, Maven, JUnit 5 ve REST Assured ile yazılmış bu proje, yerel bir HTTP servisinde kitap ekleme ve okuma davranışını kontrol eder. Ders için üretilen kayıtlar örnek veridir.

## Çalıştırma

1. JDK 17 ve Maven 3.9 kurulu olmalıdır. Terminalde 'java -version' ve 'mvn -v' ile kontrol edin.
2. ZIP dosyasını çıkarın. VS Code içinde Dosya → Klasör Aç ile pom.xml dosyasının bulunduğu kitap-api klasörünü seçin.
3. Terminal → Yeni Terminal menüsünü açın. Aşağıdaki komutu çalıştırın. İlk çalıştırmada Maven bağımlılıkları internetten indirir.

~~~sh
mvn clean test
~~~

Yalnızca POST ve GET zincirini göstermek için aşağıdaki komutu kullanın.

~~~sh
mvn "-Dtest=KitapAppTest#ekleVeGeriOku" test
~~~

Sunucu otomatik açılıp kapanır. Ek bir veritabanı gerekmez. Her testin kendi kayıtları vardır. GET ile POST arasında veri yalnızca aynı test içinde korunur.

## Windows üzerinde tablo ve HTML raporu

JDK 17, Maven ve PowerShell kurulu olmalıdır. VS Code terminalinde proje klasöründen çalıştırın.

~~~powershell
.\mvn.cmd clean test
~~~

Başarılı çalıştırmada terminalde sıralı tablo görünür. Güncel sonuçları görmek için target/Test-Raporu.html dosyasını tarayıcıda açın. Senaryo adına tıklayarak JSON yanıtını inceleyin. [Örnek rapor](Test-Raporu.html) önceki bir çalıştırmaya aittir. Ayrıntılı Maven çıktısı TestDetay.log dosyasındadır. PowerShell betikleri engellenirse standart Maven çıktısı için mvn clean test komutunu proje dışından -f ile pom.xml yolunu belirterek çalıştırabilirsiniz.

## Test planı

| Kimlik | İstek ve veri | Beklenen durum ve gövde |
|---|---|---|
| TC01 | GET /kitaplar/1 | 200, id 1, Çalıkuşu, 400 sayfa |
| TC02 | POST /kitaplar ve GET /kitaplar/{id} | 201 ve 200, aynı yeni kimlik, Kısa Öykü, 1 sayfa |
| TC03 | GET /kitaplar/999 | 404, Kayıt bulunamadı |
| TC04 | POST, yalnızca boşluk içeren ad | 400, Kitap adı zorunlu |
| TC05 | POST, 0 sayfa | 400, En az 1 sayfa gerekli |
| TC06 | POST, eksik JSON | 400, Geçersiz JSON |

Yedi yanıtın her biri JSON olmalı ve REST Assured ölçümüne göre 1000 ms'den kısa sürmelidir. Bu eşik derleme, Java başlangıcı ve tüm test paketinin toplam süresini kapsamaz. Tek çalıştırma yük testi değildir.

## Canlı gösterim

1. Sunum.html dosyasını tarayıcıda açın. Ok tuşlarıyla ilerleyin. F11 ile tam ekrana geçebilirsiniz.
2. [Kitap.java](src/main/java/odev/Kitap.java) içinde getAd ve setAd çiftini gösterin. HTTP GET bir sunucu çağrısıdır. Java getAd ise nesnedeki alanı okur.
3. [KitapServisi.java](src/main/java/odev/KitapServisi.java) içinde kayıt ve doğrulama adımlarını gösterin.
4. [KitapAppTest.java](src/test/java/odev/KitapAppTest.java) içinde ekleVeGeriOku metodunu açın. Önce bu testi, sonra tüm paketi çalıştırın.
5. Terminalde TC02 POST ve TC02 GET satırlarında kimlikleri karşılaştırın. Her sürenin 1000 ms altında olduğunu gösterin. Maven özetinde başarısızlık ve hata sayılarının sıfır olduğunu kontrol edin.
6. İsteğe bağlı hata gösterimi için yerel bir kopyada sayfa kontrolünü '< 1' yerine '< 0' yapın. TC05 artık 400 beklerken 201 alır. Değişikliği geri alın, önce TC05'i sonra tüm paketi çalıştırın.

Ayrıntılı raporlar target/surefire-reports altında oluşur. GitHub Actions iş akışı her gönderimde paketi çalıştırır.

## Proje bağlantısı

[GitHub deposu](https://github.com/ceydasahin0/24083001_CeydaSahin_YazilimTestMuhendisligi) · [Sunum dosyası](Sunum.html) · [Yerel test sonuçları](TestSonuclari.txt)

Sunum dosyasını indirip tarayıcıda açın. Windows üzerinde JDK ve Maven kuruluysa TestleriCalistir.cmd dosyasına çift tıklayabilirsiniz.

[Yazılım test mühendisliği ve kitap servisi sunumu (PDF, 16 slayt)](Testten-Uygulamaya.pdf)


