package me.oscaranaya.legalrecordsmanager.models;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;

public class LetterOptions {

    // --- ENUMS FOR CATEGORIES ---
    public enum LetterType {REQUEST_LETTER, FOLLOW_UP_30_DAY, AFFIDAVIT }
    public enum RequestType { HIPAA_ONLY, BILL, RECORDS, BILL_AND_RECORDS, BILL_HEALTH_INS, BILL_RECORDS_HEALTH_INS }
    public enum DeliveryMethod { PORTAL_MAIL_MRO, EMAIL, FAX }

    private ObjectProperty<LetterType> letterType = new SimpleObjectProperty<>(LetterType.REQUEST_LETTER);
    private ObjectProperty<RequestType> requestType = new SimpleObjectProperty<>(RequestType.RECORDS);
    private ObjectProperty<DeliveryMethod> deliveryMethod = new SimpleObjectProperty<>(DeliveryMethod.FAX);

    // --- AFFIDAVIT FIELDS ---
    private StringProperty courtLocation = new SimpleStringProperty("");
    private StringProperty caseNumber = new SimpleStringProperty("");
    private StringProperty defendant = new SimpleStringProperty("");

    // --- TOGGLES (Selected or Not) ---
    private BooleanProperty omitHitech = new SimpleBooleanProperty(false);
    private BooleanProperty needsAttestation = new SimpleBooleanProperty(false);
    private BooleanProperty useSecondRequest = new SimpleBooleanProperty(false);
    private BooleanProperty useOver30Days = new SimpleBooleanProperty(false);
    private BooleanProperty useBillNotIncluded = new SimpleBooleanProperty(false);

    // --- EDITABLE MESSAGE TEXTS ---
    private StringProperty secondRequestText = new SimpleStringProperty("This is a SECOND REQUEST for these records.");
    private StringProperty over30DaysText = new SimpleStringProperty("Our initial request was sent over 30 days ago. Please expedite this matter.");
    private StringProperty billNotIncludedText = new SimpleStringProperty("The previous records received did not include the itemized billing statement.");

    private final StringProperty hipaaPath = new SimpleStringProperty("");
    private final BooleanProperty printSSN = new SimpleBooleanProperty(true);
    private final BooleanProperty printDOB = new SimpleBooleanProperty(true);

    private final ObservableList<String> additionalFiles = FXCollections.observableArrayList();

    //custom date picker variables
    private final BooleanProperty useCustomDate = new SimpleBooleanProperty(false);
    private final ObjectProperty<LocalDate> customStartDate = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> customEndDate = new SimpleObjectProperty<>();

    // --- LOGIC: COMBINE SELECTED MESSAGES FOR PDF ---
    public String getFinalFaxMessage() {
        StringBuilder sb = new StringBuilder();
        if (useSecondRequest.get()) sb.append(secondRequestText.get()).append("\n\n");
        if (useOver30Days.get()) sb.append(over30DaysText.get()).append("\n\n");
        if (useBillNotIncluded.get()) sb.append(billNotIncludedText.get()).append("\n\n");
        return sb.toString().trim();
    }

    // --- GETTERS / SETTERS / PROPERTIES ---
    public LetterType getLetterType() { return letterType.get(); }
    public void setLetterType(LetterType type) { this.letterType.set(type); }

    public RequestType getRequestType() { return requestType.get(); }
    public void setRequestType(RequestType type) { this.requestType.set(type); }

    public DeliveryMethod getDeliveryMethod() { return deliveryMethod.get(); }
    public void setDeliveryMethod(DeliveryMethod method) { this.deliveryMethod.set(method); }

    public String getCourtLocation() { return courtLocation.get(); }
    public void setCourtLocation(String val) { this.courtLocation.set(val); }

    public String getCaseNumber() { return caseNumber.get(); }
    public void setCaseNumber(String val) { this.caseNumber.set(val); }

    public String getDefendant() { return defendant.get(); }
    public void setDefendant(String val) { this.defendant.set(val); }

    public String getHipaaPath() {
        return hipaaPath.get();
    }
    public void setHipaaPath(String path) {
        this.hipaaPath.set(path);
    }
    public StringProperty hipaaPathProperty() {
        return hipaaPath;
    }
    public boolean isPrintSSN() { return printSSN.get(); }
    public void setPrintSSN(boolean val) { this.printSSN.set(val); }
    public BooleanProperty printSSNProperty() { return printSSN; }

    public boolean isPrintDOB() { return printDOB.get(); }
    public void setPrintDOB(boolean val) { this.printDOB.set(val); }
    public BooleanProperty printDOBProperty() { return printDOB; }


    // Boolean Toggles
    public BooleanProperty omitHitechProperty() { return omitHitech; }
    public BooleanProperty needsAttestationProperty() { return needsAttestation; }
    public BooleanProperty useSecondRequestProperty() { return useSecondRequest; }
    public BooleanProperty useOver30DaysProperty() { return useOver30Days; }
    public BooleanProperty useBillNotIncludedProperty() { return useBillNotIncluded; }

    // Message Content
    public String getSecondRequestText() { return secondRequestText.get(); }
    public void setSecondRequestText(String val) { this.secondRequestText.set(val); }
    public String getOver30DaysText() { return over30DaysText.get(); }
    public void setOver30DaysText(String val) { this.over30DaysText.set(val); }
    public String getBillNotIncludedText() { return billNotIncludedText.get(); }
    public void setBillNotIncludedText(String val) { this.billNotIncludedText.set(val); }

    public ObservableList<String> getAdditionalFiles() {
        return additionalFiles;
    }

    // For the Checkbox
    public BooleanProperty useCustomDateProperty() { return useCustomDate; }
    public boolean isUseCustomDate() { return useCustomDate.get(); }
    public void setUseCustomDate(boolean value) { this.useCustomDate.set(value); }

    // For the DatePickers
    public ObjectProperty<LocalDate> customStartDateProperty() { return customStartDate; }
    public ObjectProperty<LocalDate> customEndDateProperty() { return customEndDate; }
}