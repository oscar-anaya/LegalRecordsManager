package me.oscaranaya.legalrecordsmanager.templates;

import me.oscaranaya.legalrecordsmanager.models.LetterOptions;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import java.io.IOException;

public class BillRequestTemplate extends RequestLetterBase {

    @Override
    protected void drawSpecificRequestWording(PDPageContentStream cs, LetterOptions options) throws IOException {
        cs.beginText();
        cs.setFont(FONT_BOLD, 12);
        cs.newLineAtOffset(50, 480); // Positioned below the Patient Info block
        cs.showText("REQUEST FOR ITEMIZED BILLING STATEMENT");

        cs.setFont(FONT_REG, 11);
        cs.newLineAtOffset(0, -30);
        cs.showText("To Whom It May Concern:");
        cs.newLineAtOffset(0, -20);

        cs.showText("Our office represents the above-named client. Please provide a complete and final");
        cs.newLineAtOffset(0, -15);
        cs.showText("itemized billing statement for all services rendered to date. If any portion of the");
        cs.newLineAtOffset(0, -15);
        cs.showText("bill has been paid by health insurance or a third party, please clearly identify");
        cs.newLineAtOffset(0, -15);
        cs.showText("the carrier, the amount paid, and any contractual adjustments.");

        cs.newLineAtOffset(0, -30);
        cs.showText("We require this information to finalize our client's records. Enclosed is a signed");
        cs.newLineAtOffset(0, -15);
        cs.showText("HIPAA compliant authorization for your files.");

        cs.newLineAtOffset(0, -30);
        cs.showText("Thank you for your prompt attention to this request.");
        cs.endText();
    }
}