package com.ertag.ui;

import com.ertag.db.dao.SquareDao;
import com.ertag.model.Square;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Контроллер для окна исполнителей (square).
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-17
 */
@Component
public class SquareController {

    private final SquareDao squareDao;

    @FXML private Button btnShowArtist;
    @FXML private Button btnShowStages;
    @FXML private Button btnShowProviders;
    @FXML private Button btnShowSettings;
    @FXML private TextField searchField;
    @FXML private TableView<Square> squareTable;
    @FXML private TableColumn<Square, String> colName;
    @FXML private TableColumn<Square, String> colCreated;
    @FXML private VBox detailPanel;
    @FXML private Button btnClose;

    public SquareController(SquareDao squareDao) {
        this.squareDao = squareDao;
    }

    @FXML
    public void initialize() {
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCreated.setCellValueFactory(cellData -> {
            Square s = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(
                    s.getCreatedAt() != null ? s.getCreatedAt().toString() : "");
        });

        try {
            List<Square> squares = squareDao.getAll();
            ObservableList<Square> data = FXCollections.observableArrayList(squares);
            squareTable.setItems(data);
        } catch (Exception e) {
            System.err.println("Ошибка загрузки исполнителей: " + e.getMessage());
        }
    }

    @FXML
    private void handleShowArtist() {
        squareTable.setVisible(true);
        detailPanel.setVisible(false);
    }

    @FXML
    private void handleShowStages() {
        squareTable.setVisible(false);
        detailPanel.setVisible(true);
    }

    @FXML
    private void handleShowProviders() {
        squareTable.setVisible(false);
        detailPanel.setVisible(true);
    }

    @FXML
    private void handleShowSettings() {
        squareTable.setVisible(false);
        detailPanel.setVisible(true);
    }

    @FXML
    private void handleClose() {
        btnClose.getScene().getWindow().hide();
    }
}