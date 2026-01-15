package me.oscaranaya.legalrecordsmanager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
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

        // 2. Set default values
        typeCombo.setValue(LetterOptions.LetterType.REQUEST);
        requestTypeCombo.setValue(LetterOptions.RequestType.RECORDS);
        deliveryCombo.setValue(LetterOptions.DeliveryMethod.FAX);

        // 3. Setup logic for Affidavit fields (only show if LetterType is AFFIDAVIT)
        affidavitFields.managedProperty().bind(typeCombo.valueProperty().isEqualTo(LetterOptions.LetterType.AFFIDAVIT));
        affidavitFields.visibleProperty().bind(typeCombo.valueProperty().isEqualTo(LetterOptions.LetterType.AFFIDAVIT));

        // 4. Bind Checkboxes directly to the LetterOptions properties
        omitHitechCheck.selectedProperty().bindBidirectional(options.omitHitechProperty());
        needsAttestationCheck.selectedProperty().bindBidirectional(options.needsAttestationProperty());

        // 5. Setup Medical Provider Table Columns
        providerNameCol.setCellValueFactory(new PropertyValueFactory<>("providerName"));
        orderedDateCol.setCellValueFactory(new PropertyValueFactory<>("orderedDate"));
        faxCol.setCellValueFactory(new PropertyValueFactory<>("providerFax"));
        emailCol.setCellValueFactory(new PropertyValueFactory<>("providerEmail"));
        notesCol.setCellValueFactory(new PropertyValueFactory<>("providerNotes"));
        instructionsCol.setCellValueFactory(new PropertyValueFactory<>("providerInstructions"));

        // Only shows Court/Case fields if "Affidavit" is selected in typeCombo
        affidavitFields.managedProperty().bind(typeCombo.valueProperty().isEqualTo(LetterOptions.LetterType.AFFIDAVIT));
        affidavitFields.visibleProperty().bind(typeCombo.valueProperty().isEqualTo(LetterOptions.LetterType.AFFIDAVIT));

        // Any change to options.getAdditionalFiles() will now reflect in the UI automatically
        additionalFilesList.setItems(options.getAdditionalFiles());

        // Disables the print button until a provider is actually selected in the table
        printBtn.disableProperty().bind(providerTable.getSelectionModel().selectedItemProperty().isNull());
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

        // Set a suggested default name
        String suggestedName = (currentClient.getClientFullName() + "_" + selected.getProviderName())
                .replaceAll("[^a-zA-Z0-9_]", "_") + ".pdf";
        fileChooser.setInitialFileName(suggestedName);

        // Set initial directory to the one used for the report
        if (currentUser.getDefaultSavePath() != null) {
            File initialDir = new File(currentUser.getDefaultSavePath());
            if (initialDir.exists()) fileChooser.setInitialDirectory(initialDir);
        }

        // Only show PDF files in the "Save as type" dropdown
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

            new Alert(Alert.AlertType.INFORMATION, "Letter saved successfully!").show();
        }
    }

    /**
     * Switches back to the Main Dashboard list
     */
    @FXML
    private void onGoBack() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("main-view.fxml"));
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

        // Set filter to only show PDF files
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        // Open in the default save path for speed
        if (currentUser.getDefaultSavePath() != null) {
            chooser.setInitialDirectory(new File(currentUser.getDefaultSavePath()));
        }

        // Blocking call that returns the selected file
        File file = chooser.showOpenDialog(null);
        if (file != null) {
            options.setHipaaPath(file.getAbsolutePath());
        }
    }

    @FXML
    private void onAddAdditionalDocsClick() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Sideload Additional PDF Documents");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        // Allows selecting multiple files at once
        List<File> files = chooser.showOpenMultipleDialog(null);
        if (files != null) {
            for (File f : files) {
                // Add paths to your ObservableList for the UI to see them
                options.getAdditionalFiles().add(f.getAbsolutePath());
            }
        }
    }

    //For the additional docs
    @FXML
    private void onAddAdditionalDocsClick(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Sideload Additional PDF Documents");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        // Set initial directory to report location if available
        if (currentUser != null && currentUser.getDefaultSavePath() != null) {
            File initialDir = new File(currentUser.getDefaultSavePath());
            if (initialDir.exists()) {
                chooser.setInitialDirectory(initialDir);
            }
        }

        java.util.List<File> files = chooser.showOpenMultipleDialog(null);
        if (files != null) {
            for (File f : files) {
                options.getAdditionalFiles().add(f.getAbsolutePath());
            }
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