package BrokenLink;

import Utilities.Logs;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Collection;

public class BrokenLinkExcelReportWriter {

    public static void generateExcelReport() {

        Collection<BrokenLinkData> brokenLinks =
                BrokenLinkTracker.getBrokenLinks();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Broken Links");

        // 🔴 Red row style
        CellStyle redStyle = workbook.createCellStyle();
        redStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
        redStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Normal style
        CellStyle normalStyle = workbook.createCellStyle();

        // Header
        Row header = sheet.createRow(0);
        String[] headers = {
                "Sr No", "Broken Link", "Link Text",
                "Page Where Found", "Article Date", "Server Response"
        };

        for (int i = 0; i < headers.length; i++) {
            header.createCell(i).setCellValue(headers[i]);
        }

        int rowNum = 1;
        int redCount = 0;

        for (BrokenLinkData data : brokenLinks) {

            Row row = sheet.createRow(rowNum++);
            boolean isRed =
                    ArticleDateExtractor.isRed(data.getArticleDate());
            if (isRed) redCount++;

            CellStyle rowStyle = isRed ? redStyle : normalStyle;

            createCell(row, 0, rowNum - 1, rowStyle);
            createCell(row, 1, data.getBrokenLink(), rowStyle);
            createCell(row, 2, data.getLinkText(), rowStyle);
            createCell(row, 3, data.getPageFound(), rowStyle);
            createCell(row, 4, data.getArticleDate(), rowStyle);
            createCell(row, 5, data.getServerResponse(), rowStyle);
        }

        // Summary
        Row summaryStart = sheet.createRow(rowNum + 1);
        summaryStart.createCell(0).setCellValue("Total Broken Links");
        summaryStart.createCell(1).setCellValue(brokenLinks.size());

        Row summaryRed = sheet.createRow(rowNum + 2);
        summaryRed.createCell(0).setCellValue("Acutal Broken Links");
        summaryRed.createCell(1).setCellValue(redCount);

        try {
            File dir = new File("reports");
            if (!dir.exists()) dir.mkdirs();

            File file = new File(dir, "Broken_Link_Report.xlsx");
            FileOutputStream fos = new FileOutputStream(file);
            workbook.write(fos);
            workbook.close();
            fos.close();

            Logs.getLog().getLogger().info(
                    "Excel report generated at: " + file.getAbsolutePath()
            );

        } catch (Exception e) {
            Logs.getLog().getLogger().error(
                    "Failed to generate Excel report: " + e.getMessage()
            );
        }
    }

    private static void createCell(Row row, int col,
                                   String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value == null ? "" : value);
        cell.setCellStyle(style);
    }

    private static void createCell(Row row, int col,
                                   int value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
}
