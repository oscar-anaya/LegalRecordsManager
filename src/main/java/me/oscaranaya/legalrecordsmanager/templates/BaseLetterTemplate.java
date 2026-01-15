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

public abstract class BaseLetterTemplate {
    protected static final PDType1Font FONT_BOLD = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
    protected static final PDType1Font FONT_REG = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    protected static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    /**
     * This is the "Contract". Every specific letter (Bill, Records, etc.)
     * must implement this method to draw its unique text.
     */
    public abstract void drawContent(PDDocument doc, Client client, MedicalProvider provider, LetterOptions options, User user) throws IOException;

    /**
     * Shared logic: Draws the Firm Logo and the User's Firm Address/Fax/Email
     */
    protected void drawFirmHeader(PDDocument doc, PDPageContentStream cs, Client client, User user) throws IOException {
        boolean isLawfty = client.getFirmName().toLowerCase().contains("lawfty");

        // 1. Determine Logo Path (Absolute path from resources root)
        String logoPath = isLawfty ? "/logos/lawfty_logo.png" : "/logos/lmlaw_logo.png";

        // 2. Load the image from resources
        try (InputStream is = getClass().getResourceAsStream(logoPath)) {
            if (is != null) {
                // PDFBox 3.0 image handling
                PDImageXObject logo = PDImageXObject.createFromByteArray(doc, is.readAllBytes(), "logo");

                // 3. Draw the Logo (Position: X=50, Y=715 | Size: Width=120, Height=45)
                cs.drawImage(logo, 50, 715, 120, 45);
            } else {
                System.err.println("CRITICAL: Logo file not found at " + logoPath);
            }
        }

        // 2. Draw Firm Contact Info (Pulled from your app_settings.properties via User)
        cs.beginText();
        cs.setFont(FONT_REG, 9);
        cs.newLineAtOffset(350, 750); // Top Right corner
        cs.showText(isLawfty ? "LAWFTY LAW" : "LM LAW");
        cs.newLineAtOffset(0, -12);
        cs.showText(isLawfty ? user.getLawftyAddress() : user.getLMLawAddress());
        cs.newLineAtOffset(0, -12);
        cs.showText("Fax: " + (isLawfty ? user.getLawftyFax() : user.getLMLawFax()));
        cs.newLineAtOffset(0, -12);
        cs.showText("Email: " + (isLawfty ? user.getLawftyEmail() : user.getLMLawEmail()));
        cs.endText();

        // 3. Draw Date
        cs.beginText();
        cs.setFont(FONT_REG, 11);
        cs.newLineAtOffset(50, 680);
        cs.showText(LocalDate.now().format(dtf));
        cs.endText();
    }

    /**
     * Shared logic: Draws the Provider Address Block
     */
    protected void drawProviderBlock(PDPageContentStream cs, MedicalProvider provider) throws IOException {
        cs.beginText();
        cs.setFont(FONT_BOLD, 11);
        cs.newLineAtOffset(50, 650);
        cs.showText("TO: " + provider.getProviderName());
        cs.setFont(FONT_REG, 11);
        cs.newLineAtOffset(0, -15);
        // Assuming provider address is stored with newlines or as a single block
        for (String line : provider.getProviderAddress().split("\n")) {
            cs.showText(line);
            cs.newLineAtOffset(0, -15);
        }
        cs.endText();
    }
}