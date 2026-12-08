package ua.edu.lab.client;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainController {
    private static final Logger LOGGER = Logger.getLogger(MainController.class.getName());
    private final ApiClient api = new ApiClient();
    private final GeminiClient gemini = new GeminiClient();

    @FXML private TableView<Record> table;
    @FXML private TableColumn<Record, Integer> idColumn;
    @FXML private TableColumn<Record, String> usernameColumn;
    @FXML private TableColumn<Record, String> typeColumn;
    @FXML private TableColumn<Record, LocalDate> dateColumn;
    @FXML private TextField usernameField;
    @FXML private TextField typeField;
    @FXML private DatePicker datePicker;
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;
    @FXML private TextArea outputArea;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("subscriptionType"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        progressBar.setProgress(0);
        loadRecords();
    }

    @FXML
    private void loadRecords() {
        runTask("Завантаження підписок...", () -> {
            List<Record> records = api.getAll();
            javafx.application.Platform.runLater(() -> table.getItems().setAll(records));
            return "Завантажено записів: " + records.size();
        });
    }

    @FXML
    private void saveRecord() {
        String username = usernameField.getText();
        String type = typeField.getText();
        LocalDate date = datePicker.getValue();
        if (username == null || username.isBlank() || type == null || type.isBlank() || date == null) {
            statusLabel.setText("Заповніть ім'я, тип підписки та дату.");
            return;
        }
        Record selected = table.getSelectionModel().getSelectedItem();
        int id = selected == null ? 0 : selected.getId();
        runTask("Збереження запису...", () -> {
            api.save(new Record(id, username.trim(), type.trim(), date));
            return "Запис збережено.";
        }, true);
    }

    @FXML
    private void deleteRecord() {
        Record selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Спочатку виберіть запис у таблиці.");
            return;
        }
        runTask("Видалення запису...", () -> {
            api.delete(selected.getId());
            return "Запис видалено.";
        }, true);
    }

    @FXML
    private void selectRecord() {
        Record selected = table.getSelectionModel().getSelectedItem();
        if (selected != null) {
            usernameField.setText(selected.getUsername());
            typeField.setText(selected.getSubscriptionType());
            datePicker.setValue(selected.getEndDate());
        }
    }

    @FXML
    private void showStatistics() {
        runTask("Обчислення статистики...", () -> {
            Map<String, Integer> stats = api.getStatistics();
            return "Кількість підписок: " + stats.get("totalSubscriptions")
                    + "\nКількість різних типів: " + stats.get("distinctTypes")
                    + "\nЗавершуються протягом 30 днів: " + stats.get("endingWithin30Days");
        });
    }

    @FXML
    private void askGemini() {
        runTask("Надсилання статистики до Gemini...", () -> {
            Map<String, Integer> stats = api.getStatistics();
            List<Record> records = api.getAll();
            return gemini.analyze(stats, records);
        });
    }

    private void runTask(String message, Work work) {
        runTask(message, work, false);
    }

    private void runTask(String message, Work work, boolean reload) {
        Task<String> task = new Task<>() {
            @Override protected String call() throws Exception {
                updateProgress(0, 1);
                String result = work.run();
                updateProgress(1, 1);
                return result;
            }
        };
        statusLabel.setText(message);
        progressBar.progressProperty().bind(task.progressProperty());
        task.setOnSucceeded(e -> {
            progressBar.progressProperty().unbind();
            progressBar.setProgress(0);
            statusLabel.setText(task.getValue());
            outputArea.setText(task.getValue());
            LOGGER.info(task.getValue());
            if (reload) loadRecords();
        });
        task.setOnFailed(e -> {
            progressBar.progressProperty().unbind();
            progressBar.setProgress(0);
            Throwable ex = task.getException();
            String msg = ex == null ? "Невідома помилка" : ex.getMessage();
            statusLabel.setText("Помилка: " + msg);
            outputArea.setText("Не вдалося виконати операцію: " + msg);
            LOGGER.log(Level.SEVERE, "Помилка виконання завдання", ex);
        });
        Thread thread = new Thread(task, "subscription-background-task");
        thread.setDaemon(true);
        thread.start();
    }

    @FunctionalInterface
    private interface Work { String run() throws Exception; }
}
