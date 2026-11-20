package com.ertag.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class JavaFxApplication extends Application {

    private ConfigurableApplicationContext context;

    // Путь к файлу настроек в домашней директории пользователя: ~/.ertag/window.properties
    private static final Path CONFIG_DIR = Paths.get(System.getProperty("user.home"), ".ertag");
    private static final Path CONFIG_FILE = CONFIG_DIR.resolve("window.properties");

    @Override
    public void init() {
        context = com.ertag.ErTagApplication.getContext();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/stage_view.fxml"));
        loader.setControllerFactory(context::getBean);

        Parent root = loader.load();

        Properties props = new Properties();
        String prefix = "stage_window.";

        double width = 700;
        double height = 400;
        double x = -1;
        double y = -1;

        // Загружаем настройки, если файл существует
        if (Files.exists(CONFIG_FILE)) {
            try (InputStream input = Files.newInputStream(CONFIG_FILE)) {
                props.load(input);
                width = Double.parseDouble(props.getProperty(prefix + "width", "700"));
                height = Double.parseDouble(props.getProperty(prefix + "height", "400"));
                x = Double.parseDouble(props.getProperty(prefix + "x", "-1"));
                y = Double.parseDouble(props.getProperty(prefix + "y", "-1"));
            } catch (Exception e) {
                System.err.println("Ошибка чтения настроек окна: " + e.getMessage());
            }
        }

        Scene scene = new Scene(root, width, height);
        primaryStage.setTitle("ErTag - Справочник этапов");
        primaryStage.setScene(scene);

        if (x != -1 && y != -1) {
            primaryStage.setX(x);
            primaryStage.setY(y);
        }

        primaryStage.setOnCloseRequest(event -> {
            try {
                // Создаем директорию, если ее нет
                if (!Files.exists(CONFIG_DIR)) {
                    Files.createDirectories(CONFIG_DIR);
                }

                // Загружаем старые настройки, чтобы не стереть другие окна
                Properties saveProps = new Properties();
                if (Files.exists(CONFIG_FILE)) {
                    try (InputStream in = Files.newInputStream(CONFIG_FILE)) {
                        saveProps.load(in);
                    }
                }

                // Обновляем только настройки этого окна
                saveProps.setProperty(prefix + "width", String.valueOf(primaryStage.getWidth()));
                saveProps.setProperty(prefix + "height", String.valueOf(primaryStage.getHeight()));
                saveProps.setProperty(prefix + "x", String.valueOf(primaryStage.getX()));
                saveProps.setProperty(prefix + "y", String.valueOf(primaryStage.getY()));

                // Сохраняем обратно
                try (OutputStream output = Files.newOutputStream(CONFIG_FILE)) {
                    saveProps.store(output, "ErTag Window Settings");
                }

                System.out.println("Настройки окна сохранены в: " + CONFIG_FILE.toAbsolutePath());

            } catch (IOException e) {
                System.err.println("Ошибка сохранения настроек окна: " + e.getMessage());
            }
            context.close();
        });

        primaryStage.show();
    }

    @Override
    public void stop() {
        // Контекст закрывается в OnCloseRequest
    }
}