package me.oscaranaya.legalrecordsmanager.templates;

import me.oscaranaya.legalrecordsmanager.models.*;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.util.Matrix;
import org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState;

import java.io.IOException;
import java.io.InputStream;

public abstract class RequestLetterBase extends BaseLetterTemplate {

    @Override
    public void drawContent(PDDocument doc, Client client, MedicalProvider provider, LetterOptions options, User user) throws IOException {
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
            drawProviderBlock(cs, provider);

            // 3. Draw Patient Info Block (RE: Name, DOB, DOA)
            cs.beginText();
            cs.setFont(FONT_BOLD, 11);
            cs.newLineAtOffset(50, 580);
            cs.showText("RE: " + client.getClientFullName());
            cs.setFont(FONT_REG, 11);
            cs.newLineAtOffset(0, -15);
            cs.showText("DOB: " + client.getClientDOB());
            cs.newLineAtOffset(0, -15);

            // Use the dynamic date range logic we built
            String dateRange = getFormattedDateRange(client, options);
            cs.showText("Dates of Service: " + dateRange);
            cs.endText();

            // 4. Call the specific wording (implemented by child classes like BillAndRecords)
            drawSpecificRequestWording(cs, options);

            // 5. Draw Signature (Dynamic based on User)
            drawSignature(doc, cs, user);
        }
    }

    /**
     * Each specific template will fill this in with its unique legal wording.
     */
    protected abstract void drawSpecificRequestWording(PDPageContentStream cs, LetterOptions options) throws IOException;


    private String getFormattedDateRange(Client client, LetterOptions options) {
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
        PDPage faxPage = new PDPage(PDRectangle.LETTER);
        doc.addPage(faxPage);
        try (PDPageContentStream cs = new PDPageContentStream(doc, faxPage)) {
            drawFirmHeader(doc, cs, client, user);

            cs.beginText();
            cs.setFont(FONT_BOLD, 18);
            cs.newLineAtOffset(200, 600);
            cs.showText("FACSIMILE COVER SHEET");

            cs.setFont(FONT_REG, 12);
            cs.newLineAtOffset(-150, -50);
            cs.showText("TO: " + provider.getProviderName());
            cs.newLineAtOffset(0, -20);
            cs.showText("FAX: " + provider.getProviderFax());
            cs.newLineAtOffset(0, -40);

            // Draw the Fax Message from your pop-up edit windows
            String msg = options.getFinalFaxMessage();
            if (!msg.isEmpty()) {
                for (String line : msg.split("\n")) {
                    cs.showText(line);
                    cs.newLineAtOffset(0, -15);
                }
            }
            cs.endText();
        }
    }

    private void drawSignature(PDDocument doc, PDPageContentStream cs, User user) throws IOException {
        // 1. DRAW THE IMAGE FIRST (The "Bottom" layer)
        String signaturePath = "/signatures/" + user.getUsername() + "_signature.png";
        try (InputStream is = getClass().getResourceAsStream(signaturePath)) {
            if (is != null) {
                PDImageXObject sigImg = PDImageXObject.createFromByteArray(doc, is.readAllBytes(), "signature");

                // --- USE: PDExtendedGraphicsState ---
                // This is the specific 2026 fix for PNG transparency
                org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState gs =
                        new org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState();
                gs.setAlphaSourceFlag(true); // Tells PDFBox to respect the PNG's clear background
                gs.setNonStrokingAlphaConstant(0.9f); // Makes it look natural "behind" the text
                cs.setGraphicsStateParameters(gs);

                // Draw at fixed coordinates
                cs.drawImage(sigImg, 50, 140, 100, 40);

                // Reset state so subsequent text is 100% black
                gs.setNonStrokingAlphaConstant(1.0f);
                cs.setGraphicsStateParameters(gs);
            }
        }

        // 2. DRAW "SINCERELY," (The "Middle" layer)
        cs.beginText();
        cs.setFont(FONT_REG, 11);
        // --- USE: Matrix ---
        // This forces absolute positioning at Y=180
        cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getTranslateInstance(50, 180));
        cs.showText("Sincerely,");
        cs.endText();

        // 3. DRAW TYPED NAME (The "Top" layer)
        cs.beginText();
        cs.setFont(FONT_REG, 11);
        // Positioned at Y=125
        cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getTranslateInstance(50, 125));
        cs.showText(user.getFullName());
        cs.endText();
    }
}