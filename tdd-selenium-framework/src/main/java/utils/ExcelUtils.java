package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads test data from an .xlsx file.
 *
 * Interview talking points:
 * - Apache POI for Excel — XSSF for .xlsx, HSSF for old .xls
 * - DataFormatter handles numeric vs string cells uniformly (don't use getStringCellValue
 *   blindly — it throws if cell is numeric)
 * - Returns Object[][] because TestNG @DataProvider requires that shape
 */
public class ExcelUtils {

    public static Object[][] readSheet(String filePath, String sheetName) {
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) throw new RuntimeException("Sheet not found: " + sheetName);

            int rowCount = sheet.getPhysicalNumberOfRows();
            int colCount = sheet.getRow(0).getPhysicalNumberOfCells();
            DataFormatter formatter = new DataFormatter();

            List<Object[]> data = new ArrayList<>();
            // skip header row (i=1)
            for (int i = 1; i < rowCount; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                Object[] rowData = new Object[colCount];
                for (int j = 0; j < colCount; j++) {
                    rowData[j] = formatter.formatCellValue(row.getCell(j));
                }
                data.add(rowData);
            }
            return data.toArray(new Object[0][]);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read Excel: " + filePath, e);
        }
    }
}
