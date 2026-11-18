package com.ertag.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Конфигурация подключения к базе данных PostgreSQL.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-18
 */
public class DatabaseConfig {
    private static final Logger logger = Logger.getLogger(DatabaseConfig.class.getName());
    private static HikariDataSource dataSource;

    /**
     * Инициализирует пул соединений HikariCP.
     */
    public static void init() {
        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                logger.severe("Файл db.properties не найден в resources!");
                return;
            }

            Properties props = new Properties();
            props.load(input);

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(props.getProperty("db.url"));
            config.setUsername(props.getProperty("db.user"));
            config.setPassword(props.getProperty("db.password"));

            // Настройки пула
            config.setMaximumPoolSize(5);
            config.setMinimumIdle(1);
            config.setConnectionTimeout(30000); // 30 секунд

            dataSource = new HikariDataSource(config);
            logger.info("Пул соединений с БД успешно инициализирован.");

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Ошибка при чтении настроек БД", e);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Ошибка при инициализации пула соединений", e);
        }
    }

    /**
     * Возвращает пул соединений.
     */
    public static HikariDataSource getDataSource() {
        if (dataSource == null) {
            throw new IllegalStateException("База данных не инициализирована. Вызовите DatabaseConfig.init()");
        }
        return dataSource;
    }

    /**
     * Закрывает пул соединений при завершении работы приложения.
     */
    public static void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("Пул соединений с БД закрыт.");
        }
    }
}