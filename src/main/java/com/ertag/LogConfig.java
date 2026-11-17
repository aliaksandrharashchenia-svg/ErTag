package com.ertag;

import java.io.InputStream;
import java.util.logging.LogManager;

public class LogConfig {
    public static void init() {
        try (InputStream config = LogConfig.class.getClassLoader().getResourceAsStream("logging.properties")) {
            if (config != null) {
                LogManager.getLogManager().readConfiguration(config);
            } else {
                System.err.println("Не найден logging.properties");
            }
        } catch (Exception e) {
            System.err.println("Ошибка настройки логирования: " + e.getMessage());
        }
    }
}