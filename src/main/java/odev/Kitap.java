package odev;

/** Jackson bu sınıfı Java nesnesi ile JSON arasında dönüşüm için kullanır. */
public class Kitap {
    private String ad;
    private int sayfa;

    // Jackson boş nesneyi oluşturur, sonra JSON alanlarını setter ile doldurur.
    public Kitap() {}

    // Aynı alana ait get ve set yan yana. Getter değeri okur, setter değiştirir.
    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    // this.sayfa nesnenin alanıdır. Sağdaki sayfa ise metoda verilen değerdir.
    public int getSayfa() { return sayfa; }
    public void setSayfa(int sayfa) { this.sayfa = sayfa; }
}
