package me.oscaranaya.legalrecordsmanager.templates;

import me.oscaranaya.legalrecordsmanager.models.LetterOptions;

/**
 * Factory class to return the correct letter template based on
 * the user's selection in the UI.
 */
public class LetterTemplateFactory {

    /**
     * Returns a template object that implements the specific legal wording
     * required for the chosen RequestType.
     *
     * @param type The RequestType selected in the ComboBox
     * @return A subclass of BaseLetterTemplate
     */
    public static BaseLetterTemplate getTemplate(LetterOptions.RequestType type) {
        // Using modern Java switch expressions (Java 21+)
        return switch (type) {
            case BILL -> new BillRequestTemplate();
            case RECORDS -> new RecordsRequestTemplate();
            case BILL_AND_RECORDS -> new BillAndRecordsTemplate();
            //case BILL_HEALTH_INS -> new HealthInsuranceBillTemplate();
            //case BILL_RECORDS_HEALTH_INS -> new FullHealthAndRecordsTemplate();
            case HIPAA_ONLY -> new RecordsRequestTemplate(); // Defaulting to records for HIPAA only
            default -> new BillAndRecordsTemplate();
        };
    }
}