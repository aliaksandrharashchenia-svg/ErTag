package com.ertag.ui;

import com.ertag.db.dao.StageDao;
import com.ertag.model.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class StageController {

    private final StageDao stageDao;

    @FXML private TabPane tabPane;
    @FXML private Tab listTab;
    @FXML private Tab detailTab;

    @FXML private TableView<Stage> stageTable;
    @FXML private TableColumn<Stage, String> colName;
    @FXML private TableColumn<Stage, String> colDescription;

    @FXML private VBox viewBox;
    @FXML private Label labelName;
    @FXML private Label labelDescription;

    @FXML private VBox editBox;
    @FXML private TextField fieldName;
    @FXML private TextArea fieldDescription;

    @FXML private Button btnSave;
    @FXML private Button btnCancelEdit;
    @FXML private Button btnWindowCancel;

    private String currentMode = "VIEW";
    private Stage selectedStage;

    public StageController(StageDao stageDao) {
        this.stageDao = stageDao;
    }

    @FXML
    public void initialize() {
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        stageTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null && currentMode.equals("VIEW")) {
                selectedStage = newSelection;
                updateView(newSelection);
            }
        });

        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            boolean isListTab = newTab.equals(listTab);
            btnWindowCancel.setDisable(!isListTab);
            if (isListTab) {
                stageTable.requestFocus();
                if (selectedStage != null) {
                    stageTable.getSelectionModel().select(selectedStage);
                    stageTable.getFocusModel().focus(stageTable.getSelectionModel().getSelectedIndex());
                }
            }
        });

        loadData();
    }

    private void loadData() {
        ObservableList<Stage> data = FXCollections.observableArrayList(stageDao.getAll());
        stageTable.setItems(data);
        if (!data.isEmpty()) {
            stageTable.getSelectionModel().selectFirst();
        }
    }

    private void updateView(Stage stage) {
        labelName.setText(stage.getName());
        labelDescription.setText(stage.getDescription() != null ? stage.getDescription() : "");
    }

    private void setMode(String mode) {
        this.currentMode = mode;
        tabPane.getSelectionModel().select(detailTab);

        boolean editable = mode.equals("EDIT") || mode.equals("NEW");

        viewBox.setVisible(!editable);
        viewBox.setManaged(!editable);
        editBox.setVisible(editable);
        editBox.setManaged(editable);

        btnSave.setVisible(editable);
        btnSave.setManaged(editable);
        btnCancelEdit.setVisible(editable);
        btnCancelEdit.setManaged(editable);

        switch (mode) {
            case "VIEW" -> detailTab.setText("Подробно");
            case "EDIT" -> detailTab.setText("Редактирование");
            case "NEW" -> detailTab.setText("Новый");
        }
        btnWindowCancel.setDisable(true);
    }

    @FXML
    private void handleNew() {
        selectedStage = null;
        fieldName.clear();
        fieldDescription.clear();
        setMode("NEW");
        fieldName.requestFocus();
    }

    @FXML
    private void handleEdit() {
        if (selectedStage == null) {
            showAlert("Внимание", "Выберите этап для редактирования.");
            return;
        }
        fieldName.setText(selectedStage.getName());
        fieldDescription.setText(selectedStage.getDescription() != null ? selectedStage.getDescription() : "");
        setMode("EDIT");
        fieldName.requestFocus();
    }

    @FXML
    private void handleSave() {
        String name = fieldName.getText().trim();
        String desc = fieldDescription.getText().trim();

        if (name.isEmpty()) {
            showAlert("Ошибка", "Название этапа не может быть пустым.");
            return;
        }

        if (currentMode.equals("NEW")) {
            Stage newStage = new Stage();
            newStage.setName(name);
            newStage.setDescription(desc);
            stageDao.save(newStage);
        } else if (currentMode.equals("EDIT") && selectedStage != null) {
            selectedStage.setName(name);
            selectedStage.setDescription(desc);
            stageDao.update(selectedStage);
        }

        loadData();
        setMode("VIEW");
        if (selectedStage != null) {
            for (Stage s : stageTable.getItems()) {
                if (s.getId() == selectedStage.getId()) {
                    stageTable.getSelectionModel().select(s);
                    updateView(s);
                    break;
                }
            }
        }
        tabPane.getSelectionModel().select(listTab);
        btnWindowCancel.setDisable(false);
    }

    @FXML
    private void handleCancelEdit() {
        tabPane.getSelectionModel().select(listTab);
        setMode("VIEW");
    }

    @FXML
    private void handleDelete() {
        if (selectedStage == null) {
            showAlert("Внимание", "Выберите этап для удаления.");
            return;
        }
        try {
            if (stageDao.isUsedInSquares(selectedStage.getId())) {
                showAlert("Отказ", "Невозможно удалить этап '" + selectedStage.getName() + "', так как он используется.");
                return;
            }
        } catch (Exception e) {
            showAlert("Ошибка", "Ошибка при проверке связей: " + e.getMessage());
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удаление этапа");
        confirm.setContentText("Вы уверены, что хотите удалить этап: " + selectedStage.getName() + "?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                stageDao.delete(selectedStage.getId());
                loadData();
                setMode("VIEW");
                if (!stageTable.getItems().isEmpty()) {
                    stageTable.getSelectionModel().selectFirst();
                } else {
                    labelName.setText("");
                    labelDescription.setText("");
                }
            } catch (Exception e) {
                showAlert("Ошибка", "Не удалось удалить этап: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleCancel() {
        stageTable.getScene().getWindow().hide();
    }

    @FXML
    private void handleExit() {
        System.exit(0);
    }

    @FXML
    private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("О программе");
        alert.setHeaderText("ErTag");
        alert.setContentText("Управление FLAC-тегами. Версия 1.0");
        alert.showAndWait();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}