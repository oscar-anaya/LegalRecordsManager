package me.oscaranaya.legalrecordsmanager.templates;

import me.oscaranaya.legalrecordsmanager.models.*;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.util.Matrix;
import org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;

public abstract class RequestLetterBase extends BaseLetterTemplate {

    @Override
    public void drawContent(PDDocument doc, Client client, MedicalProvider provider, LetterOptions options, User user) throws IOException {
        loadFonts(doc);

        // 1. Generate Fax Cover Page first if delivery method is FAX
        if (options.getDeliveryMethod() == LetterOptions.DeliveryMethod.FAX) {
            generateFaxCoverPage(doc, client, provider, options, user);
        }

        // 2. Create the main Letter Page
        PDPage page = new PDPage(PDRectangle.LETTER);
        doc.addPage(page);

        try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
            // Use methods from BaseLetterTemplate
            drawFirmHeader(doc, cs, client, user);
            drawLetterDate(cs);

            drawProviderBlock(cs, provider);

            // 3. Draw Patient Info Block (RE: Name, DOB, DOA)
            float patientY = 620 - 15;
            cs.beginText();
// Row 1: Client Name
            cs.setFont(FONT_REG, 12);
            cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getTranslateInstance(85, patientY));
            cs.showText("Re:");
            cs.setFont(FONT_BOLD_ITALIC, 12);
            cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getTranslateInstance(150, patientY));
            cs.showText("Our Client:                " + client.getClientFullName());

// Row 2: DOB
            cs.setFont(FONT_BOLD_ITALIC, 12);
            cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getTranslateInstance(150, patientY - 15)); // Aligning under "Our Client"
            cs.showText("DOB:                         " + client.getClientDOB());

// Row 3: Dates of Service
            String dateRange = getFormattedDateRange(client, options);
            cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getTranslateInstance(150, patientY - 30));
            cs.showText("Dates of Service:       " + dateRange);
            cs.endText();

            // 4. Call the specific wording (implemented by child classes like BillAndRecords)
            float endY = drawSpecificRequestWording(cs, client, options, user);

            // 5. Draw Signature (Dynamic based on User)
            // Capture where the specific wording ends
            //float endY = drawSpecificRequestWording(cs, client, options); // Added client here
            // Pass that endY to your signature method
            drawSignature(doc, cs, client, user, endY);

            drawFirmFooter(doc, cs, client, user);
        }
    }

    /**
     * Each specific template will fill this in with its unique legal wording.
     */
    protected abstract float drawSpecificRequestWording(PDPageContentStream cs, Client client, LetterOptions options, User user) throws IOException;

    protected String getFormattedDateRange(Client client, LetterOptions options) {
        if (options.isUseCustomDate() && options.customStartDateProperty().get() != null) {
            String start = options.customStartDateProperty().get().format(dtf);
            String end = options.customEndDateProperty().get() != null
                    ? options.customEndDateProperty().get().format(dtf)
                    : "Present";
            return start + " to " + end;
        }
        // Default to Accident Date found in your updated report
        return client.getAccidentDate() + " to Present";
    }

    private void generateFaxCoverPage(PDDocument doc, Client client, MedicalProvider provider, LetterOptions options, User user) throws IOException {
        PDPage page = new PDPage(PDRectangle.LETTER);
        doc.addPage(page);

        try (PDPageContentStream cs = new PDPageContentStream(doc, page, PDPageContentStream.AppendMode.OVERWRITE, true, true)) {
            // 1. REUSE YOUR CENTERED HEADER
            drawFirmHeader(doc, cs, client, user);

            // 2. LARGE DATE HEADER (Matching your sample)
            String faxDate = "Faxed on " + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("M/d/yyyy"));
            float dateWidth = FONT_BOLD.getStringWidth(faxDate) / 1000 * 24;
            cs.beginText();
            cs.setFont(FONT_BOLD, 24);
            cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getTranslateInstance((612 - dateWidth) / 2, 680));
            cs.showText(faxDate);
            cs.endText();

            // 3. THE TWO-COLUMN GRID (TO, FROM, FAX, EMAIL, RE)
            float y = 640;
            float L1 = 50, V1 = 100; // Left column indents
            float L2 = 310, V2 = 360; // Right column indents

            boolean isLawfty = client.getFirmName().toLowerCase().contains("lawfty");
            String firmFax = isLawfty ? user.getLawftyFax() : user.getLMLawFax();
            String userEmail = isLawfty ? user.getLawftyEmail() : user.getLMLawEmail();

            y = drawGridRow(cs, "TO:", provider.getProviderName(), "FROM:", user.getFullName(), y, L1, V1, L2, V2);
            y = drawGridRow(cs, "", "", "", isLawfty ? "Lawfty Law" : "LM Law", y + 5, L1, V1, L2, V2);

            drawThinLine(cs, y);
            y = drawGridRow(cs, "EMAIL:", "", "EMAIL:", userEmail, y - 15, L1, V1, L2, V2);

            drawThinLine(cs, y);
            y = drawGridRow(cs, "FAX:", provider.getProviderFax(), "FAX:", firmFax, y - 15, L1, V1, L2, V2);

            drawThinLine(cs, y);
            y = drawGridRow(cs, "PHONE:", "", "PHONE:", user.getPhone() , y - 15, L1, V1, L2, V2);

            drawThinLine(cs, y + 7);

            String pgCount = (options.getAdditionalFiles().size() + 2) + " (plus cover)";
            // Dynamically determine the subject based on the request type
            String subject = "Medical Records Request"; // default

            if (options.getRequestType() == LetterOptions.RequestType.BILL ||
                    options.getRequestType() == LetterOptions.RequestType.BILL_HEALTH_INS) {
                subject = "Request for Itemized Bill";
            } else if (options.getRequestType() == LetterOptions.RequestType.BILL_AND_RECORDS ||
                    options.getRequestType() == LetterOptions.RequestType.BILL_RECORDS_HEALTH_INS) {
                subject = "HITECH Medical Records and Billing Request";
            }

            //y = drawGridRow(cs, "RE:", subject + " - " + client.getClientFullName(), "PAGES:", pgCount, y, L1, V1, L2, V2);
            y = drawGridRow(cs, "RE:", subject, "PAGES:", pgCount, y, L1, V1, L2, V2);


            drawThinLine(cs, y);

            // 4. CHECKBOXES (Urgent, Review, etc.)
            y -= 40;
            drawStatusCheckboxes(cs, y);

            // 5. THICK DIVIDER & LEGAL DISCLAIMER
            //drawThickLine(cs, y - 60);

            // Pass 7 arguments: the 0 at the end means "no indent"
            // 2. The Paperless Office Note (Update this line too!)
            // Now your footer call will work fine

            float bottomY = 200;

            cs.setLineWidth(3.0f);
            cs.moveTo(50, bottomY + 10);
            cs.lineTo(562, bottomY + 10);
            cs.stroke();

            String disclaimer = "The information contained in this e-mail or facsimile message is attorney privileged and confidential " +
                    "information intended only for the use of the individual or entity named above. If the reader of this message " +
                    "is not the intended recipient or the employee or agent responsible to deliver it to the intended recipient, you " +
                    "are hereby notified that any dissemination, distribution or copying of this communication is strictly prohibited. " +
                    "If you have received this communication in error, please immediately notify us by telephone and return the " +
                    "original message to us at the above address via the U. S. Postal Service. Thank you.";
            float disclaimerEndY = drawParagraph(cs, disclaimer, 50, bottomY, 512, 10f);
/**
            isLawfty = client.getFirmName().toLowerCase().contains("lawfty");
            String userEmail = isLawfty ? user.getLawftyEmail() : user.getLMLawEmail();
            String firmFax = isLawfty ? user.getLawftyFax() : user.getLMLawFax();*/
            String mailingAddress = isLawfty ? user.getLawftyMailing() : user.getLMLawMailing();

            String noteText = "***NOTE: We are a paperless office. Please respond to " + user.getFullName() + "via Download Portal, " +
                    userEmail + ", or to our eFax service at (202) 688-2695. Any checks or other physical " +
                    "correspondence that is not otherwise able to be sent electronically MUST be sent to our Mailing " +
                    "Address ONLY. DO NOT send general correspondence to our office address.***";

            drawParagraph(cs, "<b>" + noteText + "</b>", 50, disclaimerEndY - 15, 512, 10f);

            drawFirmFooter(doc, cs, client, user);
        }
    }

    private void drawSignature(PDDocument doc, PDPageContentStream cs, Client client, User user, float endY) throws IOException {
        float pageWidth = 612;
        float startY = endY - 10; // 30pt gap below text
        float sigWidth = 100;    // Standard signature image width

        // 1. Center "Very Truly Yours,"
        String valediction = "Very Truly Yours,";
        float valWidth = FONT_REG.getStringWidth(valediction) / 1000 * 11;
        cs.beginText();
        cs.setFont(FONT_REG, 11);
        cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getTranslateInstance((pageWidth - valWidth) / 2, startY));
        cs.showText(valediction);
        cs.endText();

        // 2. Center the Signature Image
        String signaturePath = "/signatures/" + user.getUsername() + "_signature.png";
        try (InputStream is = getClass().getResourceAsStream(signaturePath)) {
            if (is != null) {
                org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject sigImg =
                        org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject.createFromByteArray(doc, is.readAllBytes(), "signature");

                float sigX = (pageWidth - sigWidth) / 2;

                org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState gs =
                        new org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState();
                gs.setAlphaSourceFlag(true);
                cs.setGraphicsStateParameters(gs);

                cs.drawImage(sigImg, sigX, startY - 45, sigWidth, 40);
            }
        }

        // 3. Center the Typed Name
        String name = user.getFullName();
        float nameWidth = FONT_REG.getStringWidth(name) / 1000 * 11;
        cs.beginText();
        cs.setFont(FONT_REG, 11);
        cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getTranslateInstance((pageWidth - nameWidth) / 2, startY - 60));
        cs.showText(name);
        cs.endText();

        // 4. Center the Contact Detail Line (P: Phone | F: Fax | Email)
        boolean isLawfty = client.getFirmName().toLowerCase().contains("lawfty");
        String userEmail = isLawfty ? user.getLawftyEmail() : user.getLMLawEmail();
        String firmFax = isLawfty ? user.getLawftyFax() : user.getLMLawFax();

        String contactLine = "P: " + user.getPhone() + " | F: " + firmFax + " | " + userEmail;
        float contactWidth = FONT_REG.getStringWidth(contactLine) / 1000 * 11;

        cs.beginText();
        cs.setFont(FONT_REG, 11);
        cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getTranslateInstance((pageWidth - contactWidth) / 2, startY - 75));
        cs.showText(contactLine);
        cs.endText();
    }


    //helper methods f the geenrate fax cover
    private float drawGridRow(PDPageContentStream cs, String L1, String V1, String L2, String V2, float y, float x1, float x2, float x3, float x4) throws IOException {
        cs.beginText();
        cs.setFont(FONT_REG, 10);
        cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getTranslateInstance(x1, y)); cs.showText(L1);
        cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getTranslateInstance(x2, y)); cs.showText(V1 != null ? V1 : "");
        cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getTranslateInstance(x3, y)); cs.showText(L2);
        cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getTranslateInstance(x4, y)); cs.showText(V2 != null ? V2 : "");
        cs.endText();
        return y - 18;
    }

    private void drawThinLine(PDPageContentStream cs, float y) throws IOException {
        cs.setLineWidth(0.5f);
        cs.moveTo(50, y + 5); cs.lineTo(562, y + 5); cs.stroke();
    }

    private void drawThickLine(PDPageContentStream cs, float y) throws IOException {
        cs.setLineWidth(3.0f);
        cs.moveTo(50, y); cs.lineTo(562, y); cs.stroke();
    }

    private void drawStatusCheckboxes(PDPageContentStream cs, float y) throws IOException {
        String[] labels = {"Urgent", "For review", "Please reply"};
        float x = 50;
        for (String label : labels) {
            cs.beginText();
            cs.setFont(FONT_REG, 10);
            cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getTranslateInstance(x, y));
            cs.showText("[X] " + label);
            cs.endText();
            x += 125;
        }
    }
}