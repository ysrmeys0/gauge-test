package org.example.helper;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class DataHelper {

    // Map
    private static final ConcurrentHashMap<String, String> dataMap = new ConcurrentHashMap<>();

    static {
        try {
            File folder = new File("src/test/resources/datas");
            File[] files = folder.listFiles(pathname -> pathname.getName().endsWith(".json"));

            if (files != null) {
                Gson gson = new Gson();
                Type listType = new TypeToken<List<DataInfo>>() {}.getType();
                for (File file : files) {
                    List<DataInfo> list = gson.fromJson(new FileReader(file), listType);
                    for (DataInfo info : list) {
                        // Key -> Value
                        dataMap.put(info.key, info.value);
                    }
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException("Data JSON dosyası okunamadı!");
        }
    }

    public static String find(String key) {
        if (dataMap.containsKey(key)) {
            return dataMap.get(key);
        }
        return key;
    }

    private static class DataInfo {
        String key;
        String value;
    }
}