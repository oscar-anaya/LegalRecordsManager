/**package me.oscaranaya.legalrecordsmanager.templates;

import me.oscaranaya.legalrecordsmanager.models.*;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.util.Matrix;
import java.io.IOException;
import java.time.LocalDate;

public class FaxCoverTemplate extends BaseLetterTemplate {

    @Override
    public void drawContent(PDDocument doc, Client client, MedicalProvider provider, LetterOptions options, User user) throws IOException {
        loadFonts(doc);
        PDPage page = new PDPage(PDRectangle.LETTER);
        doc.addPage(page);

        try (PDPageContentStream cs = new PDPageContentStream(doc, page, PDPageContentStream.AppendMode.OVERWRITE, true, true)) {
            // 1. REUSE YOUR CENTERED HEADER (Logo & Date)
            drawFirmHeader(doc, cs, client, user);

            // 2. LARGE FAX DATE (Center-Aligned)
            String faxDate = "Faxed on " + LocalDate.now().format(dtf);
            float dateWidth = FONT_BOLD.getStringWidth(faxDate) / 1000 * 22;
            cs.beginText();
            cs.setFont(FONT_BOLD, 22);
            cs.setTextMatrix(Matrix.getTranslateInstance((612 - dateWidth) / 2, 675));
            cs.showText(faxDate);
            cs.endText();

            // 3. THE TWO-COLUMN GRID
            float y = 635;
            boolean isLawfty = client.getFirmName().toLowerCase().contains("lawfty");
            String firmFax = isLawfty ? user.getLawftyFax() : user.getLMLawFax();
            String userEmail = isLawfty ? user.getLawftyEmail() : user.getLMLawEmail();

            y = drawGridRow(cs, "TO:", provider.getProviderName(), "FROM:", user.getFullName(), y);
            y = drawGridRow(cs, "", "", "", isLawfty ? "Lawfty Law" : "LM Law", y + 10); // Firm name

            drawGridLine(cs, y);
            y -= 15;
            y = drawGridRow(cs, "EMAIL:", "", "EMAIL:", userEmail, y);
            drawGridLine(cs, y);
            y -= 15;
            y = drawGridRow(cs, "FAX:", provider.getProviderFax(), "FAX:", firmFax, y);
            drawGridLine(cs, y);
            y -= 15;
            y = drawGridRow(cs, "PHONE:","", "PHONE:", user.getPhone(), y);
            drawGridLine(cs, y);
            y = drawGridRow(cs, "RE:", "Records Request - " + client.getClientFullName(), "PAGES:", (options.getAdditionalFiles().size() + 2) + " (plus cover)", y);
            drawGridLine(cs, y);

            // 4. CHECKBOXES
            y -= 30;
            drawCheckboxes(cs, y);

            // 5. THE THICK DIVIDER
            y -= 40;
            cs.setLineWidth(3.0f);
            cs.moveTo(50, y);
            cs.lineTo(562, y);
            cs.stroke();

            // 6. LEGAL DISCLAIMER (The "Company Crap")
            y -= 25;
            String disclaimer = "The information contained in this e-mail or facsimile message is attorney privileged and confidential " +
                    "information intended only for the use of the individual or entity named above. If you have received " +
                    "this in error, please notify us by telephone immediately. Thank you.";
            y = drawParagraph(cs, disclaimer, 50, y - 80, 512, 8.5f, 0);

            // 7. REUSE YOUR SIGNATURE BLOCK (Centered)
            // Passing 0 as indent to keep signature centered
            drawSignature(doc, cs, client, user, y - 20);

            // 8. REUSE YOUR CENTERED FOOTER
            drawFirmFooter(doc, cs, client, user);
        }
    }

    private float drawGridRow(PDPageContentStream cs, String L1, String V1, String L2, String V2, float y) throws IOException {
        cs.beginText();
        cs.setFont(FONT_REG, 10);
        cs.setTextMatrix(Matrix.getTranslateInstance(50, y)); cs.showText(L1);
        cs.setTextMatrix(Matrix.getTranslateInstance(100, y)); cs.showText(V1);
        cs.setTextMatrix(Matrix.getTranslateInstance(320, y)); cs.showText(L2);
        cs.setTextMatrix(Matrix.getTranslateInstance(370, y)); cs.showText(V2);
        cs.endText();
        return y - 18;
    }

    private void drawGridLine(PDPageContentStream cs, float y) throws IOException {
        cs.setLineWidth(0.5f);
        cs.moveTo(50, y + 5);
        cs.lineTo(562, y + 5);
        cs.stroke();
    }

    private void drawCheckboxes(PDPageContentStream cs, float y) throws IOException {
        String[] labels = {"Urgent", "For review", "Please comment", "Please reply", "Please recycle"};
        float x = 50;
        for (String label : labels) {
            cs.beginText();
            cs.setFont(FONT_REG, 10);
            cs.setTextMatrix(Matrix.getTranslateInstance(x, y));
            cs.showText("☐ " + label);
            cs.endText();
            x += 105;
        }
    }
}
*/