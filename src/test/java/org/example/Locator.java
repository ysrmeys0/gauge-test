package org.example;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.lang.reflect.Type;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class Locator {

    private static final ConcurrentHashMap<String, ElementInfo> elementMap = new ConcurrentHashMap<>();

    static {
        try {
            File folder = new File("src/test/resources/value_info");

            File[] files = folder.listFiles(pathname -> pathname.getName().endsWith(".json"));

            if (files != null) {
                Gson gson = new Gson();
                Type listType = new TypeToken<List<ElementInfo>>() {}.getType();
                for (File file : files) {
                    List<ElementInfo> list = gson.fromJson(new FileReader(file), listType);
                    for (ElementInfo info : list) {
                        elementMap.put(info.key, info);
                    }
                }
            } else {
                System.out.println("UYARI: 'src/test/resources/value_info' klasöründe .json dosyası bulunamadı!");
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException("JSON dosyaları okunamadı! Yol doğru mu?");
        }
    }

    // Helper Görevi
    public static WebElement getElement(WebDriver driver, String key) {
        ElementInfo info = elementMap.get(key);
        if (info == null) {
            throw new RuntimeException("Locator Hatası: '" + key + "' json dosyasında bulunamadı!");
        }

        By by = getBy(info);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.presenceOfElementLocated(by));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    // Mapper Görevi
    private static By getBy(ElementInfo info) {
        switch (info.type) {
            case "id": return By.id(info.value);
            case "css": return By.cssSelector(info.value);
            case "xpath": return By.xpath(info.value);
            case "name": return By.name(info.value);
            case "class": return By.className(info.value);
            default: return By.id(info.value);
        }
    }

    private static class ElementInfo {
        String key;
        String value;
        String type;
    }
}