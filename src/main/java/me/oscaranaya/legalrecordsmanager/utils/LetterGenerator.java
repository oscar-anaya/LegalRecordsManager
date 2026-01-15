package me.oscaranaya.legalrecordsmanager;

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

        File finalFile = new File(finalPath);

        try (PDDocument mainDoc = new PDDocument()) {

            // 1. Page 1: Fax Cover (if selected)
            if (options.getDeliveryMethod() == LetterOptions.DeliveryMethod.FAX) {
                generateFaxCover(mainDoc, client, provider, options);
            }

            // 2. Page 2: Request Letter
            generateRequestLetter(mainDoc, client, provider, options);

            // 3. Sideloaded HIPAA/HITECH Bundle (Page 3 & 4)
            overlaySideloadedBundle(mainDoc, client, provider, options);

            // 4. Any Additional PDFs
            // We can implement a loop for options.getAdditionalFiles() later

            mainDoc.save(finalFile);
            System.out.println("Letter successfully created at: " + finalFile.getAbsolutePath());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void overlaySideloadedBundle(PDDocument mainDoc, Client client, MedicalProvider provider, LetterOptions options) throws IOException {
        String path = options.getHipaaPath();
        if (path == null || path.isBlank()) return;

        File bundleFile = new File(path);
        if (!bundleFile.exists()) return;

        try (PDDocument bundleTemplate = Loader.loadPDF(bundleFile)) {
            int actualPageCount = bundleTemplate.getNumberOfPages();
            Map<Integer, String> specificPageOverlays = new HashMap<>();

            // Layer 1: HIPAA Text
            File f1 = createTempOverlay(doc -> {
                writeText(doc, client.getClientFullName(), HIPAA_NAME_X, HIPAA_NAME_Y);
                if (options.isPrintSSN()) writeText(doc, client.getClientSSN(), HIPAA_SSN_X, HIPAA_SSN_Y);
                if (options.isPrintDOB()) writeText(doc, client.getClientDOB(), HIPAA_DOB_X, HIPAA_DOB_Y);
                writeText(doc, LocalDate.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy")), HIPAA_DATE_X, HIPAA_DATE_Y);
            });
            specificPageOverlays.put(1, f1.getAbsolutePath());

            // Layer 2: HITECH Text (Only if page 2 exists)
            File f2 = null;
            if (actualPageCount >= 2) {
                f2 = createTempOverlay(doc -> {
                    writeText(doc, client.getClientFullName(), HIT_NAME_X, HIT_NAME_Y);
                    writeText(doc, client.getClientDOB(), HIT_DOB_X, HIT_DOB_Y);
                    writeText(doc, provider.getProviderName(), HIT_PROVIDER_X, HIT_PROVIDER_Y);
                    writeText(doc, "Accident Date Here", HIT_ACCIDENT_X, HIT_ACCIDENT_Y);
                    writeText(doc, "Present", HIT_PRESENT_X, HIT_PRESENT_Y);
                });
                specificPageOverlays.put(2, f2.getAbsolutePath());
            }

            Overlay overlay = new Overlay();
            overlay.setInputPDF(bundleTemplate);
            try (PDDocument result = overlay.overlay(specificPageOverlays)) {
                for (PDPage page : result.getPages()) {
                    mainDoc.importPage(page);
                }
            }
            f1.delete();
            if (f2 != null) f2.delete();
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
        String logoPath = client.getFirmName().contains("Lawfty") ? "/logos/lawfty_logo.png" : "/logos/lm_law_logo.png";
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
}