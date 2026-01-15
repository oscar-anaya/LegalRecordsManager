package me.oscaranaya.legalrecordsmanager.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import me.oscaranaya.legalrecordsmanager.models.Client;
import me.oscaranaya.legalrecordsmanager.models.LetterOptions;
import me.oscaranaya.legalrecordsmanager.models.MedicalProvider;
import me.oscaranaya.legalrecordsmanager.models.User;
import me.oscaranaya.legalrecordsmanager.utils.AuditLogger;
import me.oscaranaya.legalrecordsmanager.utils.LetterGenerator;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class ClientDetailController {

    // --- UI ELEMENTS (Linked to FXML) ---
    @FXML private Label clientHeaderLabel;
    @FXML private Label hipaaLabel;
    @FXML private ComboBox<LetterOptions.LetterType> typeCombo;
    @FXML private ComboBox<LetterOptions.RequestType> requestTypeCombo;
    @FXML private ComboBox<LetterOptions.DeliveryMethod> deliveryCombo;
    @FXML private VBox affidavitFields;
    @FXML private TextField courtField, caseField, defendantField;
    @FXML private CheckBox omitHitechCheck, needsAttestationCheck;
    @FXML private Button secondReqBtn, over30Btn, missingBillBtn;
    @FXML private Button printBtn;
    @FXML private ListView<String> additionalFilesList;
    @FXML private TableView<MedicalProvider> providerTable;
    @FXML private TableColumn<MedicalProvider, String> providerNameCol, orderedDateCol, faxCol, emailCol, notesCol, instructionsCol;
    @FXML private CheckBox useCustomDateCheck;
    @FXML private HBox dateRangeBox; // The container for your DatePickers
    @FXML private DatePicker startDatePicker, endDatePicker;

    // --- DATA ---
    private Client currentClient;
    private LetterOptions options = new LetterOptions();
    private User currentUser;
    private List<Client> allClients;

    /**
     * Standard JavaFX initialize method.
     * Runs automatically when the FXML is loaded.
     */
    @FXML
    public void initialize() {
        // 1. Fill ComboBoxes with options from your LetterOptions Enums
        typeCombo.getItems().setAll(LetterOptions.LetterType.values());
        requestTypeCombo.getItems().setAll(LetterOptions.RequestType.values());
        deliveryCombo.getItems().setAll(LetterOptions.DeliveryMethod.values());

        // 2. Set initial default values
        typeCombo.setValue(LetterOptions.LetterType.REQUEST_LETTER);
        requestTypeCombo.setValue(LetterOptions.RequestType.RECORDS);
        deliveryCombo.setValue(LetterOptions.DeliveryMethod.FAX);

        // 3. UI Logic: Toggle Affidavit fields (only show if LetterType is AFFIDAVIT)
        affidavitFields.managedProperty().bind(typeCombo.valueProperty().isEqualTo(LetterOptions.LetterType.AFFIDAVIT));
        affidavitFields.visibleProperty().bind(typeCombo.valueProperty().isEqualTo(LetterOptions.LetterType.AFFIDAVIT));

        // 4. Data Binding: Link UI Checkboxes/Pickers to the LetterOptions model
        // This ensures that when you click/type, the 'options' object is updated automatically
        omitHitechCheck.selectedProperty().bindBidirectional(options.omitHitechProperty());
        needsAttestationCheck.selectedProperty().bindBidirectional(options.needsAttestationProperty());
        useCustomDateCheck.selectedProperty().bindBidirectional(options.useCustomDateProperty());
        startDatePicker.valueProperty().bindBidirectional(options.customStartDateProperty());
        endDatePicker.valueProperty().bindBidirectional(options.customEndDateProperty());

        // 5. UI Logic: Toggle Date Range visibility based on checkbox
        dateRangeBox.visibleProperty().bind(useCustomDateCheck.selectedProperty());
        dateRangeBox.managedProperty().bind(useCustomDateCheck.selectedProperty());

        // 6. Setup Medical Provider Table Columns
        providerNameCol.setCellValueFactory(new PropertyValueFactory<>("providerName"));
        orderedDateCol.setCellValueFactory(new PropertyValueFactory<>("orderedDate"));
        faxCol.setCellValueFactory(new PropertyValueFactory<>("providerFax"));
        emailCol.setCellValueFactory(new PropertyValueFactory<>("providerEmail"));
        notesCol.setCellValueFactory(new PropertyValueFactory<>("providerNotes"));
        instructionsCol.setCellValueFactory(new PropertyValueFactory<>("providerInstructions"));

        // 7. Additional Documents List
        additionalFilesList.setItems(options.getAdditionalFiles());

        // 8. Security/UX: Disable print button until a provider is selected in the table
        printBtn.disableProperty().bind(providerTable.getSelectionModel().selectedItemProperty().isNull());

        // 9. Date Reset Logic: If checkbox is turned off, reset the dates to default
        useCustomDateCheck.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal && currentClient != null) {
                // Reset to current date as the end date; start date logic handled in Template
                endDatePicker.setValue(LocalDate.now());
            }
        });
    }

    /**
     * Receives data from the Main Dashboard when a client is "Opened"
     */
    public void initializeClientData(Client client, User user, List<Client> masterList) {
        this.currentClient = client;
        this.currentUser = user;
        this.allClients = masterList;

        clientHeaderLabel.setText(client.getClientFullName() + " - " + client.getClientPhase());
        hipaaLabel.setText("Make sure HIPAA is: " + client.getFirmName());

        // Load the client's providers into the table
        if (client.getMedProviders() != null) {
            providerTable.getItems().setAll(client.getMedProviders());
        }
    }

    /**
     * HANDLES THE SMALL POPUP EDIT WINDOW
     * This is triggered by clicking: 2nd Request, Over 30 Days, or Bill Missing
     */
    @FXML
    private void handleFaxMessageEdit(ActionEvent event) {
        Button btn = (Button) event.getSource();
        String btnId = btn.getId();

        // 1. Create a custom Dialog instead of TextInputDialog
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Edit Fax Message");
        dialog.setHeaderText("Enter the message for the fax cover:");

        // 2. Use a TextArea for multi-line support
        TextArea textArea = new TextArea();
        textArea.setWrapText(true);
        textArea.setPrefRowCount(10); // Increases the vertical height
        textArea.setPrefColumnCount(40); // Increases the horizontal width

        // Set the current content
        if (btnId.equals("secondReqBtn")) textArea.setText(options.getSecondRequestText());
        else if (btnId.equals("over30Btn")) textArea.setText(options.getOver30DaysText());
        else if (btnId.equals("missingBillBtn")) textArea.setText(options.getBillNotIncludedText());

        // 3. Add standard Save and Cancel buttons
        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(textArea);

        // 4. Handle the result
        dialog.setResultConverter(button -> (button == saveButtonType) ? textArea.getText() : null);

        dialog.showAndWait().ifPresent(newText -> {
            if (btnId.equals("secondReqBtn")) {
                options.setSecondRequestText(newText);
                options.useSecondRequestProperty().set(true);
            } // ... (repeat for other buttons)

            btn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        });
    }

    /**
     * Triggered when the "Print PDF" button is clicked
     */
    @FXML
    private void onPrintClick() {
        MedicalProvider selected = providerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.WARNING, "Select a medical provider first!").show();
            return;
        }

        // 1. Setup the "Save As" Dialog
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Request Letter");

        String suggestedName = (currentClient.getClientFullName() + "_" + selected.getProviderName())
                .replaceAll("[^a-zA-Z0-9_]", "_") + ".pdf";
        fileChooser.setInitialFileName(suggestedName);

        if (currentUser.getDefaultSavePath() != null) {
            File initialDir = new File(currentUser.getDefaultSavePath());
            if (initialDir.exists()) fileChooser.setInitialDirectory(initialDir);
        }

        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        // 2. Show the "Save As" window
        File fileToSave = fileChooser.showSaveDialog(printBtn.getScene().getWindow());

        if (fileToSave != null) {
            // Finalize options and generate
            options.setLetterType(typeCombo.getValue());
            options.setRequestType(requestTypeCombo.getValue());
            options.setDeliveryMethod(deliveryCombo.getValue());

            // Pass the chosen file path to your generator
            LetterGenerator.generate(currentClient, selected, options, currentUser, fileToSave.getAbsolutePath());

            // 2026 Audit Requirement: Log the generation event
            AuditLogger.log(currentUser.getUsername(), "PDF_GENERATION",
                    "Created letter for Provider: " + selected.getProviderName() +
                            " regarding Client: " + currentClient.getCaseID());

            // 3. ENHANCED 3-BUTTON SUCCESS POP-UP
            ButtonType openButton = new ButtonType("Open Letter");
            ButtonType folderButton = new ButtonType("Open Folder");
            ButtonType okButton = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Letter saved successfully!");
            alert.setContentText("File: " + fileToSave.getName());

            // Link the buttons to the alert
            alert.getButtonTypes().setAll(openButton, folderButton, okButton);

            // Handle the user choice
            alert.showAndWait().ifPresent(response -> {
                if (response == openButton) {
                    openDocument(fileToSave);
                } else if (response == folderButton) {
                    // Opens the directory containing the file
                    openDocument(fileToSave.getParentFile());
                }
            });
        }
    }

    /**
     * Opens the generated PDF using the system's default PDF viewer.
     * Cross-platform 2026 file opener. Works on Windows, Mac, and Linux (Ubuntu).
     */
    private void openDocument(File file) {
        if (file == null || !file.exists()) return;

        // Use a background thread to keep the UI responsive
        new Thread(() -> {
            try {
                String os = System.getProperty("os.name").toLowerCase();

                if (os.contains("linux")) {
                    // Standard for Ubuntu 2026: xdg-open is the most stable
                    new ProcessBuilder("xdg-open", file.getAbsolutePath()).start();
                } else if (java.awt.Desktop.isDesktopSupported()) {
                    // Standard for Windows and macOS
                    java.awt.Desktop.getDesktop().open(file);
                } else {
                    System.err.println("Audit: System Desktop API not supported.");
                }
            } catch (Exception e) {
                // If anything goes wrong, log it and alert the user safely
                javafx.application.Platform.runLater(() -> {
                    new Alert(Alert.AlertType.ERROR, "Could not open path: " + e.getMessage()).show();
                });
            }
        }).start();
    }


    /**
     * Switches back to the Main Dashboard list
     */
    @FXML
    private void onGoBack() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/me/oscaranaya/legalrecordsmanager/main-view.fxml"));
        javafx.scene.Parent root = loader.load();

        MainController mainController = loader.getController();

        // Now both variables exist as "symbols" the compiler can find
        mainController.initializeDashboard(currentUser, allClients);

        Stage stage = (Stage) clientHeaderLabel.getScene().getWindow();
        stage.getScene().setRoot(root);
    }

    @FXML
    private void onChooseHipaaClick() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select HIPAA Template");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        if (currentUser.getDefaultSavePath() != null) {
            File initDir = new File(currentUser.getDefaultSavePath());
            if (initDir.exists()) chooser.setInitialDirectory(initDir);
        }

        // Modal dialogue: Blocks the app until a selection is made
        File file = chooser.showOpenDialog(typeCombo.getScene().getWindow());

        if (file != null) {
            options.setHipaaPath(file.getAbsolutePath());

            // 2026 Audit Requirement: Log the specific file name selected
            AuditLogger.log(currentUser.getUsername(), "FILE_SELECTED",
                    "Sideload HIPAA selected: " + file.getName());
        }
    }

    @FXML
    private void onAddAdditionalDocsClick() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Sideload Additional PDF Documents");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        // 1. Set the initial folder (The "Step 2" logic)
        if (currentUser != null && currentUser.getDefaultSavePath() != null) {
            File initialDir = new File(currentUser.getDefaultSavePath());
            // Verify the directory exists before setting it
            if (initialDir.exists() && initialDir.isDirectory()) {
                chooser.setInitialDirectory(initialDir);
            }
        }

        // 2. CRITICAL FIX: Pass the Stage (window) handle instead of 'null'
        // This forces the OS to respect the initialDirectory setting
        java.util.List<File> files = chooser.showOpenMultipleDialog(printBtn.getScene().getWindow());

        if (files != null) {
            for (File f : files) {
                // Avoid duplicates in the list
                if (!options.getAdditionalFiles().contains(f.getAbsolutePath())) {
                    options.getAdditionalFiles().add(f.getAbsolutePath());
                }
            }

            // 2026 Audit: Log the selection of additional files
            AuditLogger.log(currentUser.getUsername(), "ADDITIONAL_DOCS_ADDED",
                    "Count: " + files.size());
        }
    }

    @FXML
    private void onRemoveSelectedDocClick(ActionEvent event) {
        String selected = additionalFilesList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            options.getAdditionalFiles().remove(selected);
        }
    }
}