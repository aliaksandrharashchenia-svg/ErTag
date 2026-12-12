package com.ertag;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.logging.*;

/**
 * Настраивает вывод логов (консоль или файл) на основе application.properties.
 * Отключает шумные логи сторонних библиотек (RMI, JMX, PostgreSQL, Spring).
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-12
 */
@Component
public class LogConfig {

    @Value("${ertag.logging.mode:console}")
    private String mode;

    @PostConstruct
    public void init() {
        Logger rootLogger = Logger.getLogger("");
        // Удаляем старые обработчики
        for (Handler handler : rootLogger.getHandlers()) {
            rootLogger.removeHandler(handler);
        }

        Handler handler;
        try {
            if ("file".equalsIgnoreCase(mode)) {
                handler = new FileHandler("ertag.log", 0, 1, true);
            } else {
                handler = new ConsoleHandler();
            }
        } catch (IOException e) {
            System.err.println("Ошибка инициализации FileHandler: " + e.getMessage());
            handler = new ConsoleHandler();
        }

        handler.setFormatter(new LogFormatter());
        rootLogger.addHandler(handler);

        // Корневой уровень — INFO (чтобы не было спама)
        rootLogger.setLevel(Level.INFO);
        handler.setLevel(Level.INFO);

        // Включаем ALL только для нашего пакета (чтобы LogService мог писать debug)
        Logger.getLogger("com.ertag").setLevel(Level.ALL);

        // Отключаем шумные логи сторонних библиотек
        Logger.getLogger("sun.rmi").setLevel(Level.OFF);
        Logger.getLogger("javax.management").setLevel(Level.OFF);
        Logger.getLogger("com.sun.jmx").setLevel(Level.OFF);
        Logger.getLogger("org.postgresql").setLevel(Level.OFF);
        Logger.getLogger("com.zaxxer.hikari").setLevel(Level.OFF);
        Logger.getLogger("org.springframework").setLevel(Level.OFF);
        Logger.getLogger("org.jaudiotagger").setLevel(Level.OFF);
    }
}