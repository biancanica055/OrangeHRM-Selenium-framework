package com.orangehrm.utilities;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ExcelReaderUtility {

    public static List<String[]> getSheetData(String filePath, String sheetName){
        List<String[]> data = new ArrayList<>();
        try(FileInputStream fis = new FileInputStream(filePath); Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheet(sheetName);
            if(sheet == null){
                throw new IllegalArgumentException("Sheet " + sheetName + " doesn't exist");
            }

            int totalColumns = sheet.getRow(0).getLastCellNum(); // number of columns from header

            for(Row row: sheet){
                if(row.getRowNum() == 0) continue; // skip header
                String[] rowData = new String[totalColumns];
                for(int c = 0; c < totalColumns; c++){
                    Cell cell = row.getCell(c, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    rowData[c] = getCellValue(cell);
                }
                data.add(rowData);
            }
        } catch(IOException e){
            e.printStackTrace();
        }
        return data;
    }


    private static String getCellValue(Cell cell) {
        if(cell == null){
            return "";
        }
        switch (cell.getCellType()){

            case NUMERIC -> {
               if (DateUtil.isCellDateFormatted(cell)){
                   return cell.getDateCellValue().toString();
               }
               return String.valueOf((int)cell.getNumericCellValue());
            }
            case STRING -> {
                return cell.getStringCellValue();
            }
            case BOOLEAN -> {
                return String.valueOf(cell.getBooleanCellValue());
            }
            case BLANK -> {
                return "";
            }
            default -> {
                return  "";
            }
        }

    }
}
