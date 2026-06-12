package com.ciq.ui.automation.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFFormulaEvaluator;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.ciq.ui.automation.constants.FrameworkConstants;
import com.ciq.ui.automation.exceptions.FrameworkExceptions;
import com.ciq.ui.automation.exceptions.InvalidExcelPathException;

/**
 * Utility class to read or write to excel.
 * 
 * @see com.testnepal.listeners.MethodInterceptor
 * @see DataProviderUtils
 */
public final class ExcelUtils {

	/**
	 * Private constructor to avoid external instantiation
	 */
	private ExcelUtils() {}

	/**
	 * Encapsulates all the value from the mentioned excel sheet and store it in
	 * List holding HashMaps. Key for the map in the column header in the excel sheet.
	 * 
	 * @param sheetname : Excel sheetname to read the value from
	 * @return List where each index holds a map and Each map holds the details about the test
	 * TODO create reusable methods
	 */
	
	
	public static List<Map<String, String>> getExcelData(String sheetname) {
		List<Map<String, String>> list = new ArrayList<>();

		try(FileInputStream fis = new FileInputStream(FrameworkConstants.getTestDataExcelPath());
				XSSFWorkbook workbook = new XSSFWorkbook(fis);) {

			XSSFSheet sheet = workbook.getSheet(sheetname);
			if (sheet == null) return list;

			XSSFRow headerRow = sheet.getRow(0);
			if (headerRow == null) return list;
			int colLastNum = headerRow.getLastCellNum();
			DataFormatter df = new DataFormatter();

			int lastRowNum = sheet.getLastRowNum();
			for (int i = 1; i <= lastRowNum; i++) {
				XSSFRow row = sheet.getRow(i);
				if (row == null) continue;
				// Skip phantom rows where TestName (col 0) is missing — openpyxl
				// and other editors can leave empty rows behind after edits.
				XSSFCell testNameCell = row.getCell(0);
				if (testNameCell == null
						|| df.formatCellValue(testNameCell).trim().isEmpty()) {
					continue;
				}
				Map<String, String> map = new HashMap<>();
				for (int j = 0; j < colLastNum; j++) {
					XSSFCell headerCell = headerRow.getCell(j);
					if (headerCell == null) continue;
					String key = df.formatCellValue(headerCell);
					XSSFCell dataCell = row.getCell(j);
					String value = dataCell == null ? "" : df.formatCellValue(dataCell);
					map.put(key, value);
				}
				list.add(map);
			}

		} catch (FileNotFoundException e) {
			throw new InvalidExcelPathException("Test data Excel file not found!!!!");
		} catch (IOException e) {
			throw new FrameworkExceptions("IO Excepton occured while reading test data excel file");
		}
		return list;
	}
	
	public static String getExcelDataValue(String sheetName, int rowNum, int cellNum) {
		String value = "";		
		try(FileInputStream fis = new FileInputStream(FrameworkConstants.getDateBlockExcelPath());
				XSSFWorkbook workbook = new XSSFWorkbook(fis);) {
				XSSFCell cell = workbook.getSheet(sheetName).getRow(rowNum).getCell(cellNum);

				XSSFFormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
				DataFormatter df = new DataFormatter();
				
				value = df.formatCellValue(cell,evaluator).replace("/", "-");

			} 
		catch (FileNotFoundException e) {
			throw new InvalidExcelPathException("Test data Excel file not found!!!!");
			} 
		catch (IOException e) {
			throw new FrameworkExceptions("IO Excepton occured while reading test data excel file");
			}		
		return value;
	}


	public static String getExcelCachedValue(String sheetName, int rowNum, int cellNum) {
        String excelValue = "";

        try (FileInputStream fis = new FileInputStream(FrameworkConstants.getDateBlockExcelPath());
             XSSFWorkbook workbook = new XSSFWorkbook(fis)) {

            XSSFCell cell = workbook.getSheet(sheetName).getRow(rowNum).getCell(cellNum);

            if (cell == null || cell.getCellType() == CellType.BLANK) {
                return ""; // or throw an exception if you prefer
            }

            if (cell.getCellType() == CellType.FORMULA) {
                CellType cachedType = cell.getCachedFormulaResultType();

                if (cachedType == CellType.NUMERIC) {
                    if (DateUtil.isCellDateFormatted(cell)) {
                        Date date = cell.getDateCellValue();
                        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd-yyyy");
                        excelValue = sdf.format(date);
                    }
                    else {
                    	excelValue = String.valueOf(cell.getNumericCellValue());
                    }
                } 
            }
            else {
            	excelValue = String.valueOf((int) cell.getNumericCellValue());
          }

        } catch (FileNotFoundException e) {
            throw new InvalidExcelPathException("Test data Excel file not found!");
        } catch (IOException e) {
            throw new FrameworkExceptions("IO Exception occurred while reading test data Excel file");
        }
        return excelValue;
    }
		
						
				/*if (cell != null && cell.getCellType() == CellType.FORMULA) {
	                if (cell.getCachedFormulaResultType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
	                    Date date = cell.getDateCellValue();  
	                    SimpleDateFormat sdf = new SimpleDateFormat("MM-dd-yyyy");
	                    dateStr = sdf.format(date);
	                }
	                else if(cell.getCachedFormulaResultType() == CellType.NUMERIC) {
	                	dateStr = String.valueOf((int) cell.getNumericCellValue());
	                }
	                else if (cell.getCachedFormulaResultType() == CellType.BLANK) {
	                	Date date = cell.getDateCellValue();  
	                    SimpleDateFormat sdf = new SimpleDateFormat("MM-dd-yyyy");
	                    dateStr = sdf.format(date).replaceAll("[^0-9]", "");
	                }
				}
				else if(cell != null && cell.getCellType() == CellType.NUMERIC) {
					dateStr = String.valueOf((int) cell.getNumericCellValue());
				}
				else if(cell != null && cell.getCellType() == CellType.FORMULA && cell.getCachedFormulaResultType() == CellType.BLANK ) {
					Date date = cell.getDateCellValue();  
                    SimpleDateFormat sdf = new SimpleDateFormat("MM-dd-yyyy");
                    dateStr = sdf.format(date).replaceAll("[^0-9]", "");
				}
				else {
	                dateStr = String.valueOf((int) cell.getNumericCellValue());	                	
	            }
		catch (FileNotFoundException e) {
			throw new InvalidExcelPathException("Test data Excel file not found!!!!");
			} 
		catch (IOException e) {
			throw new FrameworkExceptions("IO Exception occured while reading test data excel file");
			}		
		return dateStr;
	}*/
	

	public static void batExecutor() {
		try {
            File projectRoot = new File(".").getCanonicalFile();
            String batchFilePath = new File(projectRoot, "src/test/resources/RefreshDateBlockExcel.bat").getAbsolutePath();
            ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", batchFilePath);
            Process process = pb.start();
            process.waitFor();
			} 
		catch (IOException | InterruptedException e) {
			throw new InvalidExcelPathException("File not found!!!!");
       }
	}
}
