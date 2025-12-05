package org.example;

import com.thoughtworks.gauge.AfterScenario;
import com.thoughtworks.gauge.BeforeScenario;
import com.thoughtworks.gauge.Step;
import org.junit.Assert;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.example.helper.DataHelper;

public class StepImplementation {

    public static WebDriver driver;
    public static String tempTitle;

    @BeforeScenario
    public void setUp() {
        System.out.println("Test Senaryosu Başlıyor...");

        // Chrome Ayarları (Tam ekran, bildirim kapalı vb.)
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");


        // --- 1. GİZLİ SEKME (Çerez sorununu çözer) ---
        options.addArguments("--incognito");

        // --- 2. ROBOT GİZLEME ---
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);
        options.addArguments("user-agent=Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");

        driver = new ChromeDriver(options);

    }

    @AfterScenario
    public void tearDown() {
        try {
            System.out.println("Test bitti, 10 saniye bekleniyor...");
            Thread.sleep(10000); // 10000 ms = 10 saniye
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        if (driver != null) {
            driver.quit();
            System.out.println("Test Senaryosu Bitti, Tarayıcı Kapatıldı.");
        }
    }

    @Step("<url> adresine git")
    public void goToUrl(String url) {
        String Url = DataHelper.find(url);
        driver.get(Url);
        System.out.println(url + " adresine gidiliyor.");
    }

    @Step("<key> elementi varsa tıkla")
    public void clickIfExist(String key) {
        try {
            WebElement element = Locator.getElement(driver, key);
            if (element.isDisplayed()) {
                element.click();
                System.out.println("Popup bulundu ve kapatıldı: " + key);
            }
        } catch (Exception e) {
            System.out.println(key + " bulunamadı (Popup yok), senaryoya devam ediliyor.");
        }
    }

    @Step("<key> elementine tıkla")
    public void clickElement(String key) {
        WebElement element = Locator.getElement(driver, key);
        element.click();
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        System.out.println(key + " elementine tıklandı.");
    }

    @Step("<key> elementine <text> yaz ve enter'a bas")
    public void sendKeysAndEnter(String key, String text) {
        WebElement element = Locator.getElement(driver, key);
        String search = DataHelper.find(text);
        // Klavye simülasyonu için Actions sınıfı
        Actions actions = new Actions(driver);
        actions.moveToElement(element)
                .click()
                .sendKeys(search)
                .sendKeys(Keys.ENTER)
                .build()
                .perform();
    }

    @Step("Yeni sekmeye geç")
    public void switchTab() {
        for (String winHandle : driver.getWindowHandles()) {
            driver.switchTo().window(winHandle);
        }
        System.out.println("Yeni sekmeye geçildi.");
    }

    @Step("URL <text> değerini içeriyor mu doğrula")
    public void checkUrlContains(String text) {
        String TextSite = DataHelper.find(text);
        String currentUrl = driver.getCurrentUrl();

        System.out.println("Şu anki URL: " + currentUrl);
        System.out.println("Aranan Kelime (Key: " + text + "): " + TextSite);

        // 2. Artık gerçek kelimeyi ("hepsiburada") kontrol ediyoruz
        Assert.assertTrue("HATA: URL beklenen '" + TextSite + "' ifadesini içermiyor!",
                currentUrl.contains(TextSite));

        System.out.println("Doğrulama Başarılı: Doğru adresteyiz.");
    }

    @Step("<key> elementinin içeriği <text> değerini içeriyor mu kontrol et")
    public void checkElementContainsText(String key, String text) {
        WebElement element = Locator.getElement(driver, key);

        String beklenenYazi = DataHelper.find(text);
        String ekrandakiYazi = element.getText();

        System.out.println("Ekranda Okunan: " + ekrandakiYazi);
        System.out.println("Data Key: " + text + " -> Beklenen: " + beklenenYazi);

        Assert.assertTrue("HATA! Beklenen '" + beklenenYazi + "' kelimesi başlıkta yok. Okunan: " + ekrandakiYazi,
                ekrandakiYazi.toLowerCase().contains(beklenenYazi.toLowerCase()));

        System.out.println("Doğrulama Başarılı: Başlık doğru.");
    }

    @Step("<key> elementinin ismini kaydet")
    public void saveText(String key) {
        WebElement element = Locator.getElement(driver, key);
        tempTitle = element.getText();
        System.out.println("Hafızaya Alınan Ürün: " + tempTitle);
    }

    @Step("<key> elementinin ismi tempTitle ile aynı mı doğrulanır")
    public void verifyTextMatchesSaved(String key) {
        WebElement element = Locator.getElement(driver, key);
        String PageTitle = element.getText();

        System.out.println("Karşılaştırılan İsim: " + PageTitle);
        System.out.println("Beklenen İsim: " + tempTitle);

        Assert.assertTrue("HATA! Ürün isimleri uyuşmuyor.",
                PageTitle.toLowerCase().contains(tempTitle.toLowerCase()) ||
                        tempTitle.toLowerCase().contains(PageTitle.toLowerCase())
        );
        System.out.println("Doğrulama Başarılı!");
    }

    @Step("<key> elementine <text> yaz")
    public void sendKeys(String key, String text) {
        WebElement element = Locator.getElement(driver, key);

        String gercekYazi = DataHelper.find(text);
        element.sendKeys(gercekYazi);

        System.out.println("Element: " + key);
        System.out.println("Gönderilen Anahtar: " + text + " -> Yazılan Değer: " + gercekYazi);
    }
}
