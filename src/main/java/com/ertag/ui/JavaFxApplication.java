package com.ertag.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Точка входа JavaFX-приложения ErTag.
 * Запускает окно исполнителей (square).
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-15
 */
public class JavaFxApplication extends Application {

    private ConfigurableApplicationContext context;

    private static final Path CONFIG_DIR = Paths.get(System.getProperty("user.home"), ".ertag");
    private static final Path CONFIG_FILE = CONFIG_DIR.resolve("window.properties");
    private static final String PREFIX = "square_window.";
    private static final double MIN_WIDTH = 800;
    private static final double MIN_HEIGHT = 500;

    @Override
    public void init() {
        context = com.ertag.ErTagApplication.getContext();
        System.out.println("Spring context: " + context);
    }

    @Override
    public void start(Stage squareStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/square_view.fxml"));
        loader.setControllerFactory(context::getBean);
        Parent root = loader.load();

        Properties props = new Properties();
        double width = 900;
        double height = 600;
        double x = -1;
        double y = -1;

        if (Files.exists(CONFIG_FILE)) {
            try (InputStream input = Files.newInputStream(CONFIG_FILE)) {
                props.load(input);
                width = Double.parseDouble(props.getProperty(PREFIX + "width", "900"));
                height = Double.parseDouble(props.getProperty(PREFIX + "height", "600"));
                x = Double.parseDouble(props.getProperty(PREFIX + "x", "-1"));
                y = Double.parseDouble(props.getProperty(PREFIX + "y", "-1"));
            } catch (Exception e) {
                System.err.println("Ошибка чтения настроек окна: " + e.getMessage());
            }
        }

        Scene scene = new Scene(root, width, height);
        squareStage.setTitle("Исполнители");
        squareStage.setScene(scene);
        squareStage.setMinWidth(MIN_WIDTH);
        squareStage.setMinHeight(MIN_HEIGHT);
        squareStage.getIcons().add(
                new Image(getClass().getResourceAsStream("/icon/ertag-icon.png"))
        );

        if (x != -1 && y != -1) {
            squareStage.setX(x);
            squareStage.setY(y);
        }

        squareStage.setOnHidden(event -> {
            try {
                if (!Files.exists(CONFIG_DIR)) {
                    Files.createDirectories(CONFIG_DIR);
                }

                Properties saveProps = new Properties();
                if (Files.exists(CONFIG_FILE)) {
                    try (InputStream in = Files.newInputStream(CONFIG_FILE)) {
                        saveProps.load(in);
                    }
                }

                saveProps.setProperty(PREFIX + "width", String.valueOf(squareStage.getWidth()));
                saveProps.setProperty(PREFIX + "height", String.valueOf(squareStage.getHeight()));
                saveProps.setProperty(PREFIX + "x", String.valueOf(squareStage.getX()));
                saveProps.setProperty(PREFIX + "y", String.valueOf(squareStage.getY()));

                try (OutputStream output = Files.newOutputStream(CONFIG_FILE)) {
                    saveProps.store(output, "ErTag Window Settings");
                }
            } catch (IOException e) {
                System.err.println("Ошибка сохранения настроек окна: " + e.getMessage());
            }
            context.close();
        });

        squareStage.show();
    }

    /**
     * Рисует иконку: оранжевый круг с текстом "Ёtag".
     */
    private Image createIcon(int size) {
        Canvas canvas = new Canvas(size, size);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        RadialGradient gradient = new RadialGradient(
                0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#FFB84D")),
                new Stop(1, Color.web("#D17D00"))
        );
        gc.setFill(gradient);
        gc.fillOval(0, 0, size, size);

        gc.setStroke(Color.web("#555555"));
        gc.setLineWidth(1);
        gc.strokeOval(0.5, 0.5, size - 1, size - 1);

        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, size * 0.4));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("Ёtag", size / 2.0, size / 2.0 + size * 0.12);

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return canvas.snapshot(params, null);
    }

    @Override
    public void stop() {
        // Контекст закрывается в OnHidden
    }
}