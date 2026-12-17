package com.ertag.ui;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import org.springframework.stereotype.Component;

/**
 * Контроллер для окна исполнителей (square).
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-15
 */
@Component
public class SquareController {

    @FXML private Button btnHideMenu;
    @FXML private Button btnHideToolbar;
    @FXML private HBox menuBar;
    @FXML private HBox toolBar;
    @FXML private Button btnNew;
    @FXML private Button btnEdit;
    @FXML private Button btnDetail;
    @FXML private Button btnDelete;
    @FXML private TextField searchField;
    @FXML private Button btnFind;
    @FXML private TabPane tabPane;
    @FXML private Tab tabArtist;
    @FXML private Tab tabDetail;
    @FXML private TableView<?> squareTable;
    @FXML private TableColumn<?, ?> colName;
    @FXML private TableColumn<?, ?> colCreated;
    @FXML private Button btnClose;

    @FXML
    public void initialize() {
        tabPane.setTabMinWidth(90);
        tabPane.setTabMaxWidth(90);
        // Пока пусто, логика будет позже
    }

    @FXML
    private void handleHideMenu() {
        menuBar.setVisible(!menuBar.isVisible());
        menuBar.setManaged(!menuBar.isManaged());
    }

    @FXML
    private void handleHideToolbar() {
        toolBar.setVisible(!toolBar.isVisible());
        toolBar.setManaged(!toolBar.isManaged());
    }

    @FXML
    private void handleSettings() {
        // Заглушка
        System.out.println("Настройки — пока не реализовано");
    }

    @FXML
    private void handleNew() { /* TODO */ }
    @FXML
    private void handleEdit() { /* TODO */ }
    @FXML
    private void handleDetail() { /* TODO */ }
    @FXML
    private void handleDelete() { /* TODO */ }
    @FXML
    private void handleFind() { /* TODO */ }
    @FXML
    private void handleClose() {
        tabPane.getScene().getWindow().hide();
    }
}