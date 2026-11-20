package com.ertag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class ErTagApplication {

    private static ConfigurableApplicationContext context;

    public static void main(String[] args) {
        context = SpringApplication.run(ErTagApplication.class, args);
        // Запускаем JavaFX
        javafx.application.Application.launch(com.ertag.ui.JavaFxApplication.class, args);
    }

    public static ConfigurableApplicationContext getContext() {
        return context;
    }
}