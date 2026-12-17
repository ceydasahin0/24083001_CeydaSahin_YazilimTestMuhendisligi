//kitap sınıfı (özellikleri tanımlar)
package odev;
public class Kitap {
    private String ad;
    private int sayfa;

    public Kitap() {}


    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    // this.sayfa nesnenin alanıdır. Sağdaki sayfa ise metoda verilen değerdir.
    public int getSayfa() { return sayfa; }
    public void setSayfa(int sayfa) { this.sayfa = sayfa; }
}
