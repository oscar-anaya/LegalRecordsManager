package me.oscaranaya.legalrecordsmanager.utils;

import me.oscaranaya.legalrecordsmanager.models.Client;
import me.oscaranaya.legalrecordsmanager.models.LetterOptions;
import me.oscaranaya.legalrecordsmanager.models.MedicalProvider;
import me.oscaranaya.legalrecordsmanager.models.User;
import me.oscaranaya.legalrecordsmanager.templates.BaseLetterTemplate;
import me.oscaranaya.legalrecordsmanager.templates.LetterTemplateFactory;
import me.oscaranaya.legalrecordsmanager.templates.HIPAATemplate;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.multipdf.Overlay;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.*;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.util.Matrix;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class LetterGenerator {

    // --- COORDINATE CONSTANTS (Adjust these for your specific paper forms) ---
    // Page 1: HIPAA
    private static final float HIPAA_NAME_X = 105, HIPAA_NAME_Y = 660;
    private static final float HIPAA_SSN_X  = 105, HIPAA_SSN_Y = 640;
    private static final float HIPAA_DOB_X  = 380, HIPAA_DOB_Y = 640;
    private static final float HIPAA_DATE_X = 450, HIPAA_DATE_Y = 710;

    // Page 2: HITECH
    private static final float HIT_NAME_X     = 120, HIT_NAME_Y     = 690;
    private static final float HIT_DOB_X      = 120, HIT_DOB_Y      = 670;
    private static final float HIT_PROVIDER_X = 120, HIT_PROVIDER_Y = 650;
    private static final float HIT_ACCIDENT_X = 120, HIT_ACCIDENT_Y = 630;
    private static final float HIT_PRESENT_X  = 420, HIT_PRESENT_Y  = 630;

    private static final PDType1Font FONT_BOLD = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
    private static final PDType1Font FONT_REG = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

    public static void generate(Client client, MedicalProvider provider, LetterOptions options, User user, String finalPath) {
        // 1. We still use a temp file to "bake" the letter before merging extra docs
        File tempFile = new File(finalPath + ".tmp");

        try {
            // Step A: Draw the Letter and Sideload the HIPAA
            try (PDDocument mainDoc = new PDDocument()) {
                BaseLetterTemplate template = LetterTemplateFactory.getTemplate(options.getRequestType());
                template.drawContent(mainDoc, client, provider, options, user);

                // This method fills the HIPAA and imports pages into mainDoc
                overlaySideloadedBundle(mainDoc, client, provider, options, user);

                mainDoc.save(tempFile);
            }

            // Step B: Merge Additional Docs using the 3.0.3 Merger
            // 1. Keep your original line
            org.apache.pdfbox.multipdf.PDFMergerUtility merger = new org.apache.pdfbox.multipdf.PDFMergerUtility();

// 2. ADD THIS LINE IMMEDIATELY AFTER:
// This prevents the "scrambled" text by keeping the HIPAA fonts separate from the letter fonts
            merger.setDocumentMergeMode(org.apache.pdfbox.multipdf.PDFMergerUtility.DocumentMergeMode.PDFBOX_LEGACY_MODE);

            merger.setDestinationFileName(finalPath);

            // Add the generated letter
            merger.addSource(tempFile);

            // Add any extra PDFs Oscar/Raul chose
            for (String addPath : options.getAdditionalFiles()) {
                merger.addSource(new File(addPath));
            }

            // --- THE FIX ---
            // Passing null tells PDFBox 3.0 to use the default StreamCache,
            // which avoids the restricted org.apache.pdfbox.io package.
            merger.mergeDocuments(null);

            // 2. Cleanup and Audit
            tempFile.delete();
            System.out.println("Audit: Document finalized successfully at " + finalPath);

        } catch (IOException e) {
            System.err.println("Merge Error: " + e.getMessage());
        }
    }

    /**
     * Streamlined 2026 Sideloading:
     * Fills the specific identifiers onto whatever PDF you picked,
     * then merges it into the main letter.
     */
    private static void overlaySideloadedBundle(PDDocument mainDoc, Client client, MedicalProvider provider, LetterOptions options, User user) {
        // 1. Get the path assigned from your FileChooser (Choose Documents button)
        String selectedPath = options.getHipaaPath();

        if (selectedPath == null || selectedPath.isEmpty()) {
            System.out.println("Audit: Skipping sideload. No file selected.");
            return;
        }

        File hipaaFile = new File(selectedPath);
        if (!hipaaFile.exists()) {
            System.err.println("CRITICAL: Sideload file missing at: " + selectedPath);
            return;
        }

        try {
            // 2. 2026 Fix: Do NOT use try-with-resources to close hipaaDoc here.
            // PDFBox 3.0 needs the source doc to remain open until the target is saved.
            PDDocument hipaaDoc = Loader.loadPDF(hipaaFile);

            // 3. FILL: Use HIPAATemplate to stamp Name, DOB, etc. onto the form
            HIPAATemplate filler = new HIPAATemplate();
            filler.drawContent(hipaaDoc, client, provider, options, user);

            // 4. MERGE: Import pages into the main letter
            for (PDPage page : hipaaDoc.getPages()) {
                // importPage ensures fonts and graphics are copied correctly
                mainDoc.importPage(page);
            }

            // Audit: Track the document that was successfully merged
            System.out.println("Audit: Merged and filled: " + hipaaFile.getName());

        } catch (IOException e) {
            System.err.println("Error during sideload merge: " + e.getMessage());
        }
    }

    // Functional interface for temporary overlay creation
    @FunctionalInterface interface OverlayContent { void draw(PDPageContentStream cs) throws IOException; }

    private static File createTempOverlay(OverlayContent content) throws IOException {
        File temp = File.createTempFile("overlay_", ".pdf");
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.LETTER);
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(FONT_REG, 11);
                content.draw(cs);
                cs.endText();
            }
            doc.save(temp);
        }
        return temp;
    }

    private static void writeText(PDPageContentStream cs, String text, float x, float y) throws IOException {
        if (text == null || text.isBlank()) return;

        // In PDFBox 3.0, we use the Matrix class.
        // The parameters (1, 0, 0, 1, x, y) mean:
        // No rotation (1,0,0,1) and translate to coordinates (x, y).
        cs.setTextMatrix(new Matrix(1, 0, 0, 1, x, y));
        cs.showText(text);
    }

    // --- REUSE YOUR PREVIOUS BRANDING LOGIC ---
    private static void generateFaxCover(PDDocument doc, Client client, MedicalProvider provider, LetterOptions options) throws IOException {
        PDPage page = new PDPage(PDRectangle.LETTER);
        doc.addPage(page);
        try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
            drawHeader(doc, cs, client);
            // ... (Fax content drawing as per previous steps) ...
            cs.beginText();
            cs.setFont(FONT_BOLD, 18);
            cs.newLineAtOffset(220, 600);
            cs.showText("FACSIMILE COVER SHEET");
            cs.endText();

            // Draw message from popups
            String msg = options.getFinalFaxMessage();
            if(!msg.isEmpty()) {
                cs.beginText();
                cs.setFont(FONT_REG, 11);
                cs.newLineAtOffset(50, 450);
                for(String line : msg.split("\n")) {
                    cs.showText(line);
                    cs.newLineAtOffset(0, -15);
                }
                cs.endText();
            }
        }
    }

    private static void generateRequestLetter(PDDocument doc, Client client, MedicalProvider provider, LetterOptions options) throws IOException {
        PDPage page = new PDPage(PDRectangle.LETTER);
        doc.addPage(page);
        try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
            drawHeader(doc, cs, client);
            // ... (Letter content drawing as per previous steps) ...
        }
    }

    private static void drawHeader(PDDocument doc, PDPageContentStream cs, Client client) throws IOException {
        String logoPath = client.getFirmName().contains("Lawfty") ? "/logos/lawfty_logo.png" : "/logos/lmlaw_logo.png";
        InputStream is = LetterGenerator.class.getResourceAsStream(logoPath);
        if (is != null) {
            PDImageXObject logo = PDImageXObject.createFromByteArray(doc, is.readAllBytes(), "logo");
            cs.drawImage(logo, 50, 720, 100, 40);
        }
    }

    private static void drawField(PDPageContentStream cs, String label, String value, float x, float y) throws IOException {
        cs.beginText();
        cs.setFont(FONT_BOLD, 11);

        // Use Matrix here too
        cs.setTextMatrix(new Matrix(1, 0, 0, 1, x, y));
        cs.showText(label);

        cs.setFont(FONT_REG, 11);
        // Since we are in a text block, we can use newLineAtOffset
        // relative to the label position we just set with the Matrix
        cs.newLineAtOffset(80, 0);
        cs.showText(value != null ? value : "");
        cs.endText();
    }

    /**
     * Merges additional PDF files selected in the UI into the final document.
     */
    private static void appendAdditionalPdfs(PDDocument mainDoc, LetterOptions options) throws IOException {
        // Get the list of paths from your LetterOptions (ObservableList)
        java.util.List<String> paths = options.getAdditionalFiles();

        if (paths == null || paths.isEmpty()) {
            return;
        }

        for (String path : paths) {
            File file = new File(path);
            if (file.exists()) {
                // Load the additional document
                try (PDDocument additionalDoc = Loader.loadPDF(file)) {
                    // Import each page into our main document
                    for (PDPage page : additionalDoc.getPages()) {
                        mainDoc.importPage(page);
                    }
                } catch (IOException e) {
                    System.err.println("Error merging additional file: " + path);
                }
            }
        }
    }
}