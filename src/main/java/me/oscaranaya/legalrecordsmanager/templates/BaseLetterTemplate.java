package me.oscaranaya.legalrecordsmanager.templates;

import me.oscaranaya.legalrecordsmanager.models.Client;
import me.oscaranaya.legalrecordsmanager.models.MedicalProvider;
import me.oscaranaya.legalrecordsmanager.models.LetterOptions;
import me.oscaranaya.legalrecordsmanager.models.User;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.*;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.util.Matrix;

public abstract class BaseLetterTemplate {
    protected PDType0Font FONT_REG;
    protected PDType0Font FONT_BOLD;
    protected PDType0Font FONT_BOLD_ITALIC;
    protected static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    /**
     * This is the "Contract". Every specific letter (Bill, Records, etc.)
     * must implement this method to draw its unique text.
     */
    public abstract void drawContent(PDDocument doc, Client client, MedicalProvider provider, LetterOptions options, User user) throws IOException;

    /**
     * Draws the centered Logo, centered Firm Name, and centered Date (April 12, 2026).
     */
    protected void drawFirmHeader(PDDocument doc, PDPageContentStream cs, Client client, User user) throws IOException {
        boolean isLawfty = client.getFirmName().toLowerCase().contains("lawfty");
        String logoPath = isLawfty ? "/logos/lawfty_logo.png" : "/logos/lmlaw_logo.png";
        float pageWidth = 612; // Standard Letter Width

        // 1. Draw Centered Logo
        try (InputStream is = getClass().getResourceAsStream(logoPath)) {
            if (is != null) {
                PDImageXObject logo = PDImageXObject.createFromByteArray(doc, is.readAllBytes(), "logo");

                // Use the 'isLawfty' that is already defined at the top of the method
                float maxWidth = isLawfty ? 198 : 120;
                float maxHeight = isLawfty ? 66 : 40;

                float widthScale = maxWidth / logo.getWidth();
                float heightScale = maxHeight / logo.getHeight();
                float scale = Math.min(widthScale, heightScale);

                float targetWidth = logo.getWidth() * scale;
                float targetHeight = logo.getHeight() * scale;

                float logoX = (pageWidth - targetWidth) / 2;
                float logoY = 720;

                cs.drawImage(logo, logoX, logoY, targetWidth, targetHeight);
            }
        }

    }
    // Draw CENTERED and SPELLED OUT Date (April 12, 2026)
    // Note: Java's MMMM d, yyyy pattern automatically uses "April" (Capitalized)

    protected void drawLetterDate(PDPageContentStream cs) throws IOException {
        float pageWidth = 612; // Add this line to fix the red text
        String dateText = LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy"));
        float dateSize = 12;
        float dateWidth = FONT_REG.getStringWidth(dateText) / 1000 * dateSize;
        float dateX = (pageWidth - dateWidth) / 2;

        cs.beginText();
        cs.setFont(FONT_REG, dateSize);
        cs.setTextMatrix(Matrix.getTranslateInstance(dateX, 700));
        cs.showText(dateText);
        cs.endText();
    }

    /**
     * Shared logic: Draws the Provider Address Block
     */
    protected void drawProviderBlock(PDPageContentStream cs, MedicalProvider provider) throws IOException {
        cs.beginText();
        cs.newLineAtOffset(50, 670);
        cs.setFont(FONT_REG, 12);
        // Assuming provider address is stored with newlines or as a single block
        for (String line : provider.getProviderAddress().split("\n")) {
            cs.showText(line);
            cs.newLineAtOffset(0, -15);
        }
        cs.endText();
    }

    /**
     * The Drawing Engine: Handles word-wrap, justification, bold, and underline.
     * Uses your new FONT_REG and FONT_BOLD (Tinos).
     */
    protected float drawParagraph(PDPageContentStream cs, String text, float x, float y, float width, float fontSize) throws IOException {
        String cleanText = text.replace("\n", " ").replace("\r", " ");
        float leading = fontSize * 1.2f;
        List<StyledWord> words = new ArrayList<>();

        // THE STATE TOGGLES
        boolean isBold = false;
        boolean isUnderline = false;

        for (String s : cleanText.split("\\s+")) {
            // 1. Check if this word STARTS a style
            if (s.contains("<b>")) isBold = true;
            if (s.contains("<u>")) isUnderline = true;

            // 2. Create the word using the current state
            String txt = s.replaceAll("<[^>]*>", ""); // Strip tags for measuring/printing
            words.add(new StyledWord(txt, isBold, isUnderline, isBold ? FONT_BOLD : FONT_REG, fontSize));

            // 3. Check if this word ENDS a style (for the NEXT word)
            if (s.contains("</b>")) isBold = false;
            if (s.contains("</u>")) isUnderline = false;
        }


        // 2. Wrap words into lines
        List<List<StyledWord>> lines = new ArrayList<>();
        List<StyledWord> currentLine = new ArrayList<>();
        float curLineWidth = 0;
        float spaceWidth = (FONT_REG.getStringWidth(" ") / 1000f) * fontSize;

        for (StyledWord sw : words) {
            if (curLineWidth + sw.width > width && !currentLine.isEmpty()) {
                lines.add(new ArrayList<>(currentLine));
                currentLine.clear();
                curLineWidth = 0;
            }
            currentLine.add(sw);
            curLineWidth += sw.width + spaceWidth;
        }
        lines.add(currentLine);

        // 3. Render and Justify
        float curY = y;
        for (int i = 0; i < lines.size(); i++) {
            List<StyledWord> line = lines.get(i);
            float curX = x;

            // Justification math (skip for last line)
            float extraSpace = (i < lines.size() - 1 && line.size() > 1)
                    ? (width - (float)line.stream().mapToDouble(w -> w.width).sum()) / (line.size() - 1)
                    : spaceWidth;

            for (StyledWord sw : line) {
                cs.beginText();
                cs.setFont(sw.font, fontSize);
                cs.newLineAtOffset(curX, curY);
                cs.showText(sw.txt);
                cs.endText();

                if (sw.isU) { // Draw the underline
                    cs.setLineWidth(0.5f);
                    cs.moveTo(curX, curY - 2);
                    cs.lineTo(curX + sw.width, curY - 2);
                    cs.stroke();
                }
                curX += sw.width + extraSpace;
            }
            curY -= leading;
        }
        return curY; // Return Y for the next paragraph
    }

    /**
    *Footer method
    */
    protected void drawFirmFooter(PDDocument doc, PDPageContentStream cs, Client client, User user) throws IOException {
        float pageWidth = 612; // Standard Letter Width
        float footerY = 40;    // Height from the bottom
        float fontSize = 11f;

        // 1. Determine firm and pull addresses from the User model
        boolean isLawfty = client.getFirmName().toLowerCase().contains("lawfty");

        String mailingStr = isLawfty ? user.getLawftyMailing() : user.getLMLawMailing();
        String officeStr  = isLawfty ? user.getLawftyAddress() : user.getLMLawAddress();

        // Add prefixes to match your branding
        String mailingLine = "Mailing: " + (mailingStr != null ? mailingStr : "");
        String officeLine  = "Office: " + (officeStr != null ? officeStr : "");

        // 2. Draw Centered Mailing Line
        // FONT_REG.getStringWidth returns units/1000, so we divide by 1000 and multiply by size
        float mailingWidth = FONT_REG.getStringWidth(mailingLine) / 1000 * fontSize;
        float mailingX = (pageWidth - mailingWidth) / 2;

        cs.beginText();
        cs.setFont(FONT_REG, fontSize);
        cs.setTextMatrix(Matrix.getTranslateInstance(mailingX, footerY + 12));
        cs.showText(mailingLine);
        cs.endText();

        // 3. Draw Centered Office Line
        float officeWidth = FONT_REG.getStringWidth(officeLine) / 1000 * fontSize;
        float officeX = (pageWidth - officeWidth) / 2;

        cs.beginText();
        cs.setFont(FONT_REG, fontSize);
        cs.setTextMatrix(Matrix.getTranslateInstance(officeX, footerY));
        cs.showText(officeLine);
        cs.endText();
    }

    // Helper class for the engine
    private static class StyledWord {
        String txt; boolean isU;
        org.apache.pdfbox.pdmodel.font.PDFont font;
        float width;
        StyledWord(String t, boolean b, boolean u, org.apache.pdfbox.pdmodel.font.PDFont f, float s) throws IOException {
            txt = t; isU = u; font = f;
            width = (f.getStringWidth(t) / 1000f) * s;
        }
    }

    protected void loadFonts(PDDocument doc) throws IOException {
        // This looks inside your src/main/resources/fonts folder
        try (InputStream regIs = getClass().getResourceAsStream("/fonts/Tinos-Regular.ttf");
             InputStream bldIs = getClass().getResourceAsStream("/fonts/Tinos-Bold.ttf")) {

            if (regIs == null || bldIs == null) {
                throw new IOException("FONT ERROR: Could not find Tinos files in resources/fonts/");
            }

            // This 'loads' them into the current PDF document
            this.FONT_REG = PDType0Font.load(doc, regIs);
            this.FONT_BOLD = PDType0Font.load(doc, bldIs);

            //adding bold italic font
            try (InputStream biIs = getClass().getResourceAsStream("/fonts/Tinos-BoldItalic.ttf")) {
                if (biIs == null) throw new IOException("Bold-Italic font missing!");
                this.FONT_BOLD_ITALIC = PDType0Font.load(doc, biIs, false);
            }

        }
    }
}