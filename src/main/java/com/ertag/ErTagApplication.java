package com.ertag;

import com.ertag.ui.SquareFrame;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Точка входа Spring Boot + Swing.
 * Запускает Spring-контекст и открывает окно исполнителей.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-17
 */
@SpringBootApplication
public class ErTagApplication {

    public static void main(String[] args) {
        // Обязательно ДО запуска Spring
        System.setProperty("java.awt.headless", "false");

        ConfigurableApplicationContext context = SpringApplication.run(ErTagApplication.class, args);
        SquareFrame squareFrame = context.getBean(SquareFrame.class);
        squareFrame.show();
    }
}