package me.oscaranaya.legalrecordsmanager.templates;

import me.oscaranaya.legalrecordsmanager.models.LetterOptions;

/**
 * Factory class to return the correct letter template based on
 * the user's selection in the UI.
 *
 * This version uses the "UniversalTemplate" logic to load wording
 * from .txt files, making it easy to update legal language without code changes.
 */
public class LetterTemplateFactory {

    /**
     * Returns a template object that implements the specific legal wording
     * required for the chosen RequestType.
     *
     * @param type The RequestType selected in the UI ComboBox
     * @return A subclass of BaseLetterTemplate (specifically UniversalTemplate)
     */
    public static BaseLetterTemplate getTemplate(LetterOptions.RequestType type) {

        // Use Java 21 switch expressions to map the Enum to the correct .txt file
        return switch (type) {

            case BILL ->
                    new UniversalTemplate("bill_request.txt", "REQUEST FOR ITEMIZED BILLING STATEMENT");

            case RECORDS ->
                    new UniversalTemplate("records_request.txt", "REQUEST FOR COMPLETE MEDICAL RECORDS");

            case BILL_AND_RECORDS ->
                    new UniversalTemplate("combined_request.txt", "REQUEST FOR MEDICAL RECORDS AND BILLING");

            case HIPAA_ONLY ->
                    new UniversalTemplate("hipaa_transmittal.txt", "ENCLOSED HIPAA AUTHORIZATION");

            case BILL_HEALTH_INS ->
                    new UniversalTemplate("bill_health_ins.txt", "REQUEST FOR BILLING AND INSURANCE INFORMATION");

            case BILL_RECORDS_HEALTH_INS ->
                    new UniversalTemplate("full_request_health.txt", "COMPREHENSIVE REQUEST: RECORDS, BILLING, AND INSURANCE");

            default ->
                    new UniversalTemplate("combined_request.txt", "LEGAL RECORDS REQUEST");
        };
    }
}





    /**
     * Returns a template object that implements the specific legal wording
     * requiredBaseLetterTemplate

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
}*/