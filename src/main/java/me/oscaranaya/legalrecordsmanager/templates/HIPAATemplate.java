package me.oscaranaya.legalrecordsmanager.templates;

import me.oscaranaya.legalrecordsmanager.models.*;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.util.Matrix;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Fills in the identifying fields on a sideloaded HIPAA form.
 * Uses Standard 14 Helvetica to prevent scrambled text on overlays in PDFBox 3.0.
 */
public class HIPAATemplate extends BaseLetterTemplate {

    @Override
    public void drawContent(PDDocument doc, Client client, MedicalProvider provider, LetterOptions options, User user) throws IOException {
        // 1. Mandatory Font Loading (keeps the base class healthy)
        loadFonts(doc);

        // 2. Target the first page of the sideloaded PDF
        if (doc.getNumberOfPages() == 0) {
            System.err.println("CRITICAL: Sideloaded HIPAA document has no pages!");
            return;
        }
        PDPage page = doc.getPage(0);

        // 3. RESET CONTEXT: The final 'true, true' parameters are CRITICAL in PDFBox 3.0.
        try (PDPageContentStream cs = new PDPageContentStream(doc, page,
                PDPageContentStream.AppendMode.APPEND, true, true)) {

            // 4. Initialize Font for calculations
            PDType1Font helvetica = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            float nameFontSize = 15;
            float standardFontSize = 13;

            // --- COMMENTED OUT FIELDS (Kept for reference) ---
            /**
             cs.beginText();
             cs.setFont(helvetica, standardFontSize);
             cs.setTextMatrix(new Matrix());

             // 1. Patient Name (Adjust X/Y to your form's line)
             cs.newLineAtOffset(120, 680);
             cs.showText(client.getClientFullName());

             // 2. DOB and SSN (Adjust X/Y to your form's line)
             cs.newLineAtOffset(0, -25);
             cs.showText("DOB: " + client.getClientDOB() + "    SSN: " + client.getClientSSN());

             // 3. Medical Provider Name (The 'Discloser' - Old Static Version)
             // cs.setTextMatrix(Matrix.getTranslateInstance(120, 610));
             // cs.showText(provider.getProviderName());

             // 4. Date Range (Date of Accident to PRESENT)
             cs.newLineAtOffset(0, -45);
             cs.showText(client.getAccidentDate() + " to PRESENT");
             cs.endText();
             */


            // --- ACTIVE FIELDS ---

            // 3. Medical Provider Name (Centered at Y=610)
            String providerName = provider.getProviderName();
            // Calculate the width to center it on 612pt (Letter width)
            float titleWidth = helvetica.getStringWidth(providerName) / 1000 * nameFontSize;
            float centeredX = (612 - titleWidth) / 2;

            cs.beginText();
            cs.setFont(helvetica, nameFontSize);
            cs.setTextMatrix(Matrix.getTranslateInstance(centeredX, 608));
            cs.showText(providerName);
            cs.endText();

            // 5. Today's Date (Using Absolute Positioning)
            cs.beginText();
            cs.setFont(helvetica, standardFontSize);
            cs.setTextMatrix(Matrix.getTranslateInstance(350, 180));
            cs.showText(LocalDate.now().format(dtf));
            cs.endText();
        }
    }
}