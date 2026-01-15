package me.oscaranaya.legalrecordsmanager.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.scene.layout.HBox;
import javafx.scene.control.TableCell;
import javafx.stage.FileChooser;
import de.siegmar.fastcsv.writer.CsvWriter;

import java.io.File;
import javafx.fxml.FXMLLoader;
import me.oscaranaya.legalrecordsmanager.models.Client;
import me.oscaranaya.legalrecordsmanager.models.User;
import me.oscaranaya.legalrecordsmanager.utils.AuditLogger;

/**
 * @author Oscar Anaya
 */

public class MainController {
    @FXML
    private Label welcomeText;
    @FXML
    private TableView<Client> clientTable;
    @FXML
    private TableColumn<Client, String> clientColumn;
    @FXML
    private TableColumn<Client, String> phaseColumn;
    @FXML
    private TableColumn<Client, String> phaseDateColumn;
    @FXML
    private TableColumn<Client, Integer> providerCountColumn;
    @FXML
    private TableColumn<Client, String> taskDueColumn;
    @FXML
    private TextField clientSearchField;
    @FXML
    private TextField providerSearchField;

    private ObservableList<Client> masterData = FXCollections.observableArrayList();
    private User currentUser;
    private FilteredList<Client> filteredData;
    private SortedList<Client> sortedData;
    private final int oldCaseMonths = 4;

    public void initializeDashboard(User user, List<Client> clients) {
        this.currentUser = user;

        if (clients != null) {
            masterData.setAll(clients);
        }
        int totalCases = clients.size();

        // Create the FilteredList and bind to TableView
        filteredData = new FilteredList<>(masterData, p -> true);
        sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(clientTable.comparatorProperty());
        clientTable.setItems(sortedData);

       // Setup Columns with data from Client class
        clientColumn.setCellValueFactory(new PropertyValueFactory<>("clientFullName"));
        phaseColumn.setCellValueFactory(new PropertyValueFactory<>("clientPhase"));
        phaseDateColumn.setCellValueFactory(new PropertyValueFactory<>("clientPhaseDate"));
        providerCountColumn.setCellValueFactory(new PropertyValueFactory<>("numMedItems"));
        taskDueColumn.setCellValueFactory(new PropertyValueFactory<>("followUpDate"));

        addOpenButtonToTable();

        DateTimeFormatter dateSortingFormatter = DateTimeFormatter.ofPattern("M/d/y");

        phaseDateColumn.setComparator((String d1, String d2) -> {
            // Safety check for empty or null cells
            if (d1 == null || d1.isBlank()) return -1;
            if (d2 == null || d2.isBlank()) return 1;

            try {
                // Parse strings into real date objects for chronological comparison
                LocalDate date1 = LocalDate.parse(d1, dateSortingFormatter);
                LocalDate date2 = LocalDate.parse(d2, dateSortingFormatter);
                return date1.compareTo(date2);
            } catch (Exception e) {
                // If parsing fails (e.g. bad data), treat it as an empty cell
                return 0;
            }
        });

        taskDueColumn.setComparator((String d1, String d2) -> {
            if (d1 == null || d1.isBlank()) return -1;
            if (d2 == null || d2.isBlank()) return 1;
            try {
                return LocalDate.parse(d1, dateSortingFormatter).compareTo(LocalDate.parse(d2, dateSortingFormatter));
            } catch (Exception e) {
                return 0;
            }
        });

        // ADD THE COUNTING LOGIC FOR OLD CASES AND BIG CASES
        long oldCasesCount = masterData.stream()
                .filter(client -> client.isOldCase(oldCaseMonths))
                .count();
        long bigCasesCount = masterData.stream()
                .filter(client -> client.getClientHashtag() != null && client.getClientHashtag().contains("#BIGCase"))
                .count();
        // Update the UI Label with the fresh counts
        welcomeText.setText("Hello " + user.getUsername() + "!\n\n You are managing " + totalCases + " cases.\n\n"
                + oldCasesCount + " Cases older than " + oldCaseMonths + " months.\n\n" + bigCasesCount + " Big cases.");

        clientTable.setStyle("-fx-focus-color: transparent; -fx-faint-focus-color: transparent;");

        setupSearchFilters();
    }

    @FXML
    protected void onHelloButtonClick() {
        System.out.println("Side button clicked.");
    }

    @FXML
    private void onBigCaseButtonClick() {
        filteredData.setPredicate(client ->
                client.getClientHashtag() != null && client.getClientHashtag().contains("#BIGCase"));
    }

    @FXML
    private void onLitigationButtonClick() {
        filteredData.setPredicate(client ->
                "Litigation *R&B".equalsIgnoreCase(client.getClientPhase()));
    }

    @FXML
    private void onOldCasesButtonClick() {
        if (filteredData != null) {
            //final int MONTHS_CUTOFF = 3;

            filteredData.setPredicate(client -> {
                // Use the new helper method we added to the Client class
                return client.isOldCase(oldCaseMonths);
            });

            clientTable.refresh();
            System.out.println("Filtered: Showing cases older than " + oldCaseMonths + " months.");
        }
    }

    @FXML
    private void onShowAllClick() {
        filteredData.setPredicate(p -> true); // Reset filter

        clientTable.refresh();
    }

    private void addOpenButtonToTable() {
        clientColumn.setCellFactory(new Callback<TableColumn<Client, String>, TableCell<Client, String>>() {
            @Override
            public TableCell<Client, String> call(TableColumn<Client, String> param) {
                return new TableCell<>() {
                    private final Button openButton = new Button("Open");
                    private final Label nameLabel = new Label();
                    private final HBox container = new HBox(10, openButton, nameLabel);

                    {
                        openButton.setStyle("-fx-font-size: 10px; -fx-background-color: #e0e0e0;");
                        container.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

                        openButton.setOnAction(event -> {
                            Client selectedClient = getTableView().getItems().get(getIndex());
                            handleOpenClient(selectedClient);
                        });
                    }

                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                            setGraphic(null);
                        } else {
                            // In TableView, 'item' is the value from the PropertyValueFactory (clientFullName)
                            nameLabel.setText(item);
                            setGraphic(container);
                        }
                    }
                };
            }
        });
    }

    private void handleOpenClient(Client selectedClient) {
        // PHI ACCESS LOG
        AuditLogger.log(currentUser.getUsername(), "PHI_ACCESS",
                "Opened Client: " + selectedClient.getClientFullName() + " (ID: " + selectedClient.getCaseID() + ")");

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/me/oscaranaya/legalrecordsmanager/client-detail-view.fxml"));
            javafx.scene.Parent root = loader.load();

            // 1. Get the controller instance
            ClientDetailController detailController = loader.getController();

            // 2. PASS ALL THREE ARGUMENTS (This fixes the length error)
            // Ensure 'currentUser' and 'masterData' are available in this class
            detailController.initializeClientData(selectedClient, currentUser, masterData);

            // 3. Switch the scene
            javafx.stage.Stage stage = (javafx.stage.Stage) clientTable.getScene().getWindow();
            stage.getScene().setRoot(root);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onPrintButtonClick() {
        if (filteredData == null || filteredData.isEmpty()) {
            System.out.println("Nothing to print!");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save CSV Report");
        fileChooser.setInitialFileName("Legal_Report_" + LocalDate.now() + ".csv");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));

        File file = fileChooser.showSaveDialog(clientTable.getScene().getWindow());

        if (file != null) {
            try (CsvWriter csv = CsvWriter.builder().build(file.toPath())) {
                // 1. Write Header Row
                csv.writeRecord("Client Name", "Phase", "Phase Date", "Provider Count", "Task Due");

                // 2. Write Data Rows from the currently filtered list
                for (Client client : filteredData) {
                    csv.writeRecord(
                            client.getClientFullName(),
                            client.getClientPhase(),
                            client.getClientPhaseDate(),
                            String.valueOf(client.getNumMedItems()),
                            client.getFollowUpDate()
                    );
                }
                System.out.println("Report successfully saved to: " + file.getAbsolutePath());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void showSkippedItems(List<String> skips) {
        if (skips.isEmpty()) return;

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Import Summary");
        alert.setHeaderText(skips.size() + " rows were skipped during import.");

        // Create a scrollable area for the names
        StringBuilder sb = new StringBuilder();
        for (String item : skips) {
            sb.append("- ").append(item).append("\n");
        }

        TextArea textArea = new TextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefHeight(300);

        alert.getDialogPane().setContent(textArea);
        alert.showAndWait();
    }
    private void setupSearchFilters() {
        // Combine listeners for both search fields
        clientSearchField.textProperty().addListener((obs, oldVal, newVal) -> updateFilter());
        providerSearchField.textProperty().addListener((obs, oldVal, newVal) -> updateFilter());
    }

    private void updateFilter() {
        String clientQuery = clientSearchField.getText().toLowerCase().trim();
        String providerQuery = providerSearchField.getText().toLowerCase().trim();

        filteredData.setPredicate(client -> {
            // 1. Check Client Name Match (Exact or Partial)
            boolean clientMatch = clientQuery.isEmpty() ||
                    client.getClientFullName().toLowerCase().contains(clientQuery);

            // 2. Check Provider Match (Partial search within the nested list)
            boolean providerMatch = providerQuery.isEmpty() ||
                    client.getMedProviders().stream().anyMatch(provider ->
                            provider.getProviderName().toLowerCase().contains(providerQuery)
                    );

            // Result: Shows client if BOTH search conditions are met
            return clientMatch && providerMatch;
        });
    }
}