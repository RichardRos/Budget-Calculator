import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import javafx.stage.FileChooser;
import java.io.File;
import javafx.scene.chart.PieChart;

public class BudgetTrackerGUI extends Application {

    @Override
    public void start(Stage stage) {
        BudgetTracker tracker = new BudgetTracker();

        try {
            tracker.loadFromFile("transactions.csv");
        } catch (IOException e) {
            System.out.println("No existing data found — starting fresh.");
        } catch (InvalidTransactionException e) {
            System.out.println("Saved data contains invalid transaction: " + e.getMessage());
        }

        TextField amountField = new TextField();
        amountField.setPromptText("0.00");



        ComboBox<Transaction.Category> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll(Transaction.Category.values());

        HBox amountCategoryRow = new HBox(10, new VBox(new Label("Amount"), amountField),
                new VBox(new Label("Category"), categoryBox));


        DatePicker datePicker = new DatePicker();


        TextField descriptionField = new TextField();
        descriptionField.setPromptText("e.g. Groceries");


        CheckBox expenseCheckBox = new CheckBox("This is an expense");


        Button addButton = new Button("Add transaction");


        Label balanceLabel = new Label("Current balance: $0.00");
        Label countLabel = new Label("Transactions: 0");


        ListView<String> transactionList = new ListView<>();
        transactionList.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.contains("Expense")) {
                        setStyle("-fx-text-fill: #e2645f;");
                    } else {
                        setStyle("-fx-text-fill: #5dcaa5;");
                    }
                }
            }
        });

        PieChart spendingChart = new PieChart();
        spendingChart.setTitle("Spending by Category");

        refreshDisplay(tracker, balanceLabel, countLabel, transactionList);
        refreshChart(tracker, spendingChart);

        ComboBox<Month> filterMonthBox = new ComboBox<>();
        filterMonthBox.getItems().addAll(Month.values());

        TextField filterYearField = new TextField();
        filterYearField.setPromptText("Year, e.g. 2026");

        Button filterButton = new Button("Filter");
        Button clearFilterButton = new Button("Clear filter");
        Button exportButton = new Button("Export");

        HBox filterRow = new HBox(10, filterMonthBox, filterYearField, filterButton, clearFilterButton, exportButton);

        filterButton.setOnAction(event -> {
            Month month = filterMonthBox.getValue();
            if (month == null) {
                balanceLabel.setText("Please select a month.");
                return;
            }

            try {
                int year = Integer.parseInt(filterYearField.getText());
                List<Transaction> filtered = tracker.getTransactionsByMonth(month, year);

                transactionList.getItems().clear();
                for (Transaction t : filtered) {
                    transactionList.getItems().add(t.toString());
                }

                balanceLabel.setText("Balance (filtered): $" + tracker.calculateBalance(filtered));
                countLabel.setText("Transactions (filtered): " + filtered.size());

            } catch (NumberFormatException e) {
                balanceLabel.setText("Invalid year entered.");
            }
        });

        clearFilterButton.setOnAction(event -> {
            refreshDisplay(tracker, balanceLabel, countLabel, transactionList);
        });

        exportButton.setOnAction(event -> {
            Month month = filterMonthBox.getValue();
            if (month == null) {
                balanceLabel.setText("Please select a month to export.");
                return;
            }

            try {
                int year = Integer.parseInt(filterYearField.getText());
                List<Transaction> filtered = tracker.getTransactionsByMonth(month, year);

                FileChooser fileChooser = new FileChooser();
                fileChooser.setTitle("Export Transactions");
                fileChooser.setInitialFileName(month + "_" + year + "_transactions.csv");
                fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV files", "*.csv"));

                File file = fileChooser.showSaveDialog(stage);
                if (file != null) {
                    tracker.exportToFile(file.getAbsolutePath(), filtered);
                    balanceLabel.setText("Exported " + filtered.size() + " transaction(s).");
                }

            } catch (NumberFormatException e) {
                balanceLabel.setText("Invalid year entered.");
            } catch (IOException e) {
                balanceLabel.setText("Export failed: " + e.getMessage());
            }
        });


        addButton.setOnAction(event -> {
            String amountText = amountField.getText();
            Transaction.Category category = categoryBox.getValue();
            LocalDate date = datePicker.getValue();
            String description = descriptionField.getText();
            boolean isExpense = expenseCheckBox.isSelected();

            try {
                double amount = Double.parseDouble(amountText);
                Transaction t = new Transaction(amount, category, date, description, isExpense);
                tracker.addTransaction(t);

                try {
                    tracker.saveToFile("transactions.csv");
                } catch (IOException e) {
                    balanceLabel.setText("Error saving: " + e.getMessage());
                }

                refreshDisplay(tracker, balanceLabel, countLabel, transactionList);
                refreshChart(tracker, spendingChart);


            } catch (NumberFormatException e) {
                balanceLabel.setText("Invalid amount entered.");
            } catch (InvalidTransactionException e) {
                balanceLabel.setText("Could not add: " + e.getMessage());
            }
        });


        VBox root = new VBox(16,
                new Label("Add transaction"),
                amountCategoryRow,
                new VBox(new Label("Date"), datePicker),
                new VBox(new Label("Description"), descriptionField),
                expenseCheckBox,
                addButton,
                new Separator(),
                balanceLabel,
                countLabel,
                filterRow,
                new Label("Recent transactions"),
                transactionList,
                spendingChart
        );
        root.setPadding(new Insets(24));

        Scene scene = new Scene(root, 550, 850);
        scene.getStylesheets().add(getClass().getResource("dark-theme.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Budget Tracker");
        stage.show();
    }

    private void refreshDisplay(BudgetTracker tracker, Label balanceLabel, Label countLabel, ListView<String> transactionList) {
        balanceLabel.setText("Current balance: $" + tracker.getBalance());
        countLabel.setText("Transactions: " + tracker.getAllTransactions().size());

        transactionList.getItems().clear();
        for (Transaction t : tracker.getAllTransactions()) {
            transactionList.getItems().add(t.toString());
        }
    }

    private void refreshChart(BudgetTracker tracker, PieChart chart) {
        chart.getData().clear();
        for (Transaction.Category category : Transaction.Category.values()) {
            double total = tracker.getTotalByCategory(category);
            if (total > 0) {
                chart.getData().add(new PieChart.Data(category.toString(), total));
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
