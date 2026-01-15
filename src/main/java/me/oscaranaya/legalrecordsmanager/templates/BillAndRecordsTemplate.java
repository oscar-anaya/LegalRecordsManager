package me.oscaranaya.legalrecordsmanager.templates;

import me.oscaranaya.legalrecordsmanager.models.LetterOptions;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import java.io.IOException;
import me.oscaranaya.legalrecordsmanager.templates.LetterTemplateFactory;

public class BillAndRecordsTemplate extends RequestLetterBase {

    @Override
    protected void drawSpecificRequestWording(PDPageContentStream cs, LetterOptions options) throws IOException {
        cs.beginText();
        cs.setFont(FONT_BOLD, 12);
        cs.newLineAtOffset(50, 480); // Positioned below the Patient Info block
        cs.showText("REQUEST FOR COMPLETE MEDICAL RECORDS AND ITEMIZED BILLING");

        cs.setFont(FONT_REG, 11);
        cs.newLineAtOffset(0, -30);
        cs.showText("To Whom It May Concern:");
        cs.newLineAtOffset(0, -20);

        // Main Paragraph
        cs.showText("Our office represents the above-named client regarding injuries sustained on the date");
        cs.newLineAtOffset(0, -15);
        cs.showText("referenced above. Please provide a complete and unredacted copy of all medical");
        cs.newLineAtOffset(0, -15);
        cs.showText("records, including but not limited to: physician notes, diagnostic reports, imagery,");
        cs.newLineAtOffset(0, -15);
        cs.showText("and discharge summaries.");

        cs.newLineAtOffset(0, -25);
        cs.showText("Furthermore, please include a complete itemized billing statement for all services");
        cs.newLineAtOffset(0, -15);
        cs.showText("rendered. If any portion of the bill has been paid by health insurance, please identify");
        cs.newLineAtOffset(0, -15);
        cs.showText("the carrier and the amount of the adjustment.");

        cs.newLineAtOffset(0, -30);
        cs.showText("Enclosed is a signed HIPAA compliant authorization. Thank you for your cooperation.");
        cs.endText();
    }
}