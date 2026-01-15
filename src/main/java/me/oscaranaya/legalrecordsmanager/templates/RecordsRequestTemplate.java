package me.oscaranaya.legalrecordsmanager.templates;

import me.oscaranaya.legalrecordsmanager.models.LetterOptions;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import java.io.IOException;

public class RecordsRequestTemplate extends RequestLetterBase {

    @Override
    protected void drawSpecificRequestWording(PDPageContentStream cs, LetterOptions options) throws IOException {
        cs.beginText();
        cs.setFont(FONT_BOLD, 12);
        // Start below the patient info block (Y coordinate 480)
        cs.newLineAtOffset(50, 480);
        cs.showText("REQUEST FOR COMPLETE MEDICAL RECORDS");

        cs.setFont(FONT_REG, 11);
        cs.newLineAtOffset(0, -30);
        cs.showText("To the Custodian of Records:");
        cs.newLineAtOffset(0, -20);

        // Comprehensive records list to ensure provider doesn't miss diagnostic data
        cs.showText("Our office represents the above-named client. Please provide a complete and unredacted");
        cs.newLineAtOffset(0, -15);
        cs.showText("copy of all medical records in your possession, including but not limited to: chart notes,");
        cs.newLineAtOffset(0, -15);
        cs.showText("emergency department records, operative reports, radiology imagery (CD or digital link),");
        cs.newLineAtOffset(0, -15);
        cs.showText("laboratory results, physical therapy notes, and discharge summaries.");

        cs.newLineAtOffset(0, -25);
        cs.showText("This request is made pursuant to the enclosed HIPAA authorization. We look forward to");
        cs.newLineAtOffset(0, -15);
        cs.showText("receiving these records within thirty (30) days of your receipt of this letter.");

        cs.newLineAtOffset(0, -30);
        cs.showText("Thank you for your assistance in this matter.");
        cs.endText();
    }
}
