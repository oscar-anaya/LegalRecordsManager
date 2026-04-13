package me.oscaranaya.legalrecordsmanager.templates;

import me.oscaranaya.legalrecordsmanager.models.User;
import me.oscaranaya.legalrecordsmanager.models.*;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.util.Matrix;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class UniversalTemplate extends RequestLetterBase {
    private final String fileName;
    private final String headerTitle;

    public UniversalTemplate(String fileName, String headerTitle) {
        this.fileName = fileName;
        this.headerTitle = headerTitle;
    }

    @Override
    protected float drawSpecificRequestWording(PDPageContentStream cs, Client client, LetterOptions options, User user) throws IOException {
        // 1. Initial coordinates for the start of the body
        float y = 560 - 10;
        float margin = 50;
        float fontSize = 12f;

        // 1. Determine which email to use from the User model
        boolean isLawfty = client.getFirmName().toLowerCase().contains("lawfty");
        String userEmail = isLawfty ? user.getLawftyEmail() : user.getLMLawEmail();

        // 2. Load and Process Content
        String dateRange = getFormattedDateRange(client, options);
        String rawContent = loadTextFile(fileName);

        String processedContent = rawContent
                .replace("{{client_name}}", client.getClientFullName())
                .replace("{{date_range}}", dateRange)
                .replace("{{user_email}}", userEmail);

        // 4. Split into paragraphs and draw using the justification engine
        String[] paragraphs = processedContent.split("\\n\\s*\\n");

        for (String paragraph : paragraphs) {
            if (!paragraph.isBlank()) {
                // Sanitize text to remove internal line breaks that crash the font
                String cleanParagraph = paragraph.replace("\n", " ").replace("\r", " ").trim();

                // Call the engine from BaseLetterTemplate
                y = drawParagraph(cs, cleanParagraph, margin, y, 512, fontSize);

                // Add a small gap between paragraphs
                y -= 10;
            }
        }

        return y; // Returns final Y for signature placement
    }

    /**
     * Loads the raw text from resources/txt_templates/
     */
    private String loadTextFile(String name) throws IOException {
        try (InputStream is = getClass().getResourceAsStream("/txt_templates/" + name)) {
            if (is == null) return "CRITICAL ERROR: Template [" + name + "] not found.";
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}