package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;

public class ExcelUtil {

    // Excel file path (relative path)
    private static final String FILE_PATH =
            "src/test/resources/testData.xlsx";

    // Sheet name used in Excel
    private static final String SHEET_NAME = "Sheet1";

    // Read search text from Excel
    public static String getSearchText() throws Exception {

        Workbook workbook = openWorkbook();
        Sheet sheet = getSheet(workbook);

        // Read value from row 1, column 1
        String value =
                sheet.getRow(1).getCell(1).getStringCellValue();

        closeWorkbook(workbook);
        return value;
    }

    // Read expected keyword from Excel
    public static String getExpectedKeyword() throws Exception {

        Workbook workbook = openWorkbook();
        Sheet sheet = getSheet(workbook);

        // Read value from row 1, column 2
        String value =
                sheet.getRow(1).getCell(2).getStringCellValue();

        closeWorkbook(workbook);
        return value;
    }

    // Write actual result and status into Excel
    public static void writeResult(String actualText, String status)
            throws Exception {

        FileInputStream fis = new FileInputStream(FILE_PATH);
        Workbook workbook = new XSSFWorkbook(fis);
        fis.close();

        Sheet sheet = workbook.getSheet(SHEET_NAME);
        Row row = sheet.getRow(1);

        // Write actual text and test status
        row.createCell(3).setCellValue(actualText);
        row.createCell(4).setCellValue(status);

        FileOutputStream fos =
                new FileOutputStream(FILE_PATH);
        workbook.write(fos);

        fos.close();
        workbook.close();
    }

    // Open Excel workbook
    private static Workbook openWorkbook() throws Exception {

        FileInputStream fis =
                new FileInputStream(FILE_PATH);

        return new XSSFWorkbook(fis);
    }

    // Get required sheet from workbook
    private static Sheet getSheet(Workbook workbook) {
        return workbook.getSheet(SHEET_NAME);
    }

    // Close Excel workbook
    private static void closeWorkbook(Workbook workbook)
            throws Exception {

        workbook.close();
    }
}