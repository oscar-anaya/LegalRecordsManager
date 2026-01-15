package me.oscaranaya.legalrecordsmanager.templates;

import me.oscaranaya.legalrecordsmanager.models.*;
import org.apache.pdfbox.pdmodel.*;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Fills in the identifying fields on a sideloaded HIPAA form.
 * Does NOT include a signature, leaving it blank for the client.
 */
public class HIPAATemplate extends BaseLetterTemplate {

    @Override
    public void drawContent(PDDocument doc, Client client, MedicalProvider provider, LetterOptions options, User user) throws IOException {
        // Targets the first page of the sideloaded HIPAA
        PDPage page = doc.getPage(0);

        // Append mode allows us to write over the existing lines of the PDF
        try (PDPageContentStream cs = new PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
            cs.beginText();
            cs.setFont(FONT_REG, 11);

            // 1. Patient Name (Adjust X/Y to your form's line)
            cs.newLineAtOffset(120, 680);
            cs.showText(client.getClientFullName());

            // 2. DOB and SSN (Adjust X/Y to your form's line)
            cs.newLineAtOffset(0, -25);
            cs.showText("DOB: " + client.getClientDOB() + "    SSN: " + client.getClientSSN());

            // 3. Medical Provider Name (The 'Discloser')
            cs.newLineAtOffset(0, -45);
            cs.showText(provider.getProviderName());

            // 4. Date Range (Date of Accident to PRESENT)
            cs.newLineAtOffset(0, -45);
            cs.showText(client.getAccidentDate() + " to PRESENT");

            // 5. Today's Date (Placed next to the blank signature line)
            cs.newLineAtOffset(350, -200);
            cs.showText(LocalDate.now().format(dtf));

            cs.endText();
        }
    }
}