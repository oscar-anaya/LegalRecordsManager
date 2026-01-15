package me.oscaranaya.legalrecordsmanager.utils;

import java.util.ArrayList;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import me.oscaranaya.legalrecordsmanager.models.Client;
import me.oscaranaya.legalrecordsmanager.models.MedicalProvider;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.*;
import java.util.*;
import java.text.SimpleDateFormat;

public class ReadFilevineReport {

    public static String setPathToReport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Filevine Report (.xlsx)");

        String userHome = System.getProperty("user.home");
        String os = System.getProperty("os.name").toLowerCase();
        //System.out.println("The application is running on: " + os);
        File defaultDirectory;

        if (os.contains("win")) {
            // Path for Windows (adjust to your actual folder)
            defaultDirectory = new File(userHome + "\\Documents\\RecordsManager Project");
        } else {
            // Path for Linux/Mac
            defaultDirectory = new File(userHome + "/Documents/RecordsManager Project");
        }

        // Safety check: if the folder doesn't exist, just use the home folder
        if (defaultDirectory.exists()) {
            fileChooser.setInitialDirectory(defaultDirectory);
        } else {
            fileChooser.setInitialDirectory(new File(userHome));
        }

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel Files", "*.xlsx")
        );

        File selectedFile = fileChooser.showOpenDialog(new Stage());
        return (selectedFile != null) ? selectedFile.getAbsolutePath() : null;
    }

    public static ArrayList<Client> readReport(String path, List<String> finalSkippedList) {
        // 1. Declare local variables ONCE at the top
        ArrayList<Client> reportArray;
        Map<String, Client> clientMap = new LinkedHashMap<>();
        Set<String> includedIds = new HashSet<>();
        Map<String, String> potentiallySkipped = new HashMap<>(); // ID -> Name

        try (FileInputStream fis = new FileInputStream(new File(path));
             Workbook clientReport = new XSSFWorkbook(fis)) {

            Sheet sheet = clientReport.getSheetAt(0);

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Skip Header

                // Extract key values for this row
                String receivedDate = getCellValue(row.getCell(0));
                String clientId = getCellValue(row.getCell(1));
                String clientName = getCellValue(row.getCell(3));

                // Row-level skip: check if records were already received
                if (!receivedDate.isEmpty()) {
                    potentiallySkipped.put(clientId, clientName);
                    continue;
                }

                // If we are here, the row is valid. Mark the client as "Included"
                includedIds.add(clientId);

                // 2. Manage the client list (Grouping by ID)
                Client client = clientMap.get(clientId);
                if (client == null) {
                    client = new Client(
                            clientId,                     // Col 1
                            clientName,                   // Col 2
                            getCellValue(row.getCell(2)),//DOA
                            getCellValue(row.getCell(4)), // DOB
                            getCellValue(row.getCell(5)), // SSN
                            getCellValue(row.getCell(6)), // Address
                            getCellValue(row.getCell(7)), // Follow-up Task
                            getCellValue(row.getCell(8)), // Firm Name (Shifted for your column map)
                            getCellValue(row.getCell(9)), // Project Phase
                            getCellValue(row.getCell(10)), // Phase Date
                            getCellValue(row.getCell(11)) // Hashtag
                    );
                    clientMap.put(clientId, client);
                }

                // 3. Add the Medical Provider from this row to the client
                MedicalProvider provider = new MedicalProvider(
                        getCellValue(row.getCell(12)), // Provider Name
                        getCellValue(row.getCell(13)), // Ordered Date
                        getCellValue(row.getCell(14)), // Address
                        getCellValue(row.getCell(15)), // Fax
                        getCellValue(row.getCell(16)), // Email
                        getCellValue(row.getCell(17)), // Notes
                        getCellValue(row.getCell(18))  // Detail Notes
                );

                client.addMedProvider(provider);
                client.increaseNumMedItems();
            }

            // 4. Reconciliation: Identify clients who had ALL their rows skipped
            for (String id : potentiallySkipped.keySet()) {
                if (!includedIds.contains(id)) {
                    finalSkippedList.add(potentiallySkipped.get(id) + " (ID: " + id + ")");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Convert to the final list for your UI
        reportArray = new ArrayList<>(clientMap.values());
        return reportArray;
    }

    /**
     * Helper to safely extract cell values as Strings regardless of Excel type
     */
    private static String getCellValue(Cell cell) {

        if (cell == null) return "";

        // If it's a numeric cell that Excel treats as a Date
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
            return sdf.format(cell.getDateCellValue());
        }

        DataFormatter formatter = new DataFormatter(); // POI utility to reformat each cell column into whatever it's visible
        return formatter.formatCellValue(cell).trim();
        }
    }

