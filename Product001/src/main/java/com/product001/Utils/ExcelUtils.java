package com.product001.Utils;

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
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.product001.Constants.FrameworkConstants;
import com.product001.Exceptions.FrameworkExceptions;
import com.product001.Exceptions.InvalidExcelPathException;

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
		List<Map<String, String>> list = null;

		try(FileInputStream fis = new FileInputStream(FrameworkConstants.getTestDataExcelPath());
				XSSFWorkbook workbook = new XSSFWorkbook(fis);) {

			XSSFSheet sheet = workbook.getSheet(sheetname);

			Map<String, String> map = null;
			list = new ArrayList<>();

			int lastRowNum =  sheet.getLastRowNum();
			int colLastNum = sheet.getRow(0).getLastCellNum();

			for(int i=1; i<=lastRowNum; i++) {
				map = new HashMap<>();
				for(int j=0; j<colLastNum; j++) {
					String key = sheet.getRow(0).getCell(j).getStringCellValue();
					String value = sheet.getRow(i).getCell(j).getStringCellValue();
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
		String dateStr = "";		
		try(FileInputStream fis = new FileInputStream(FrameworkConstants.getDateBlockExcelPath());
				XSSFWorkbook workbook = new XSSFWorkbook(fis);) {
				XSSFCell cell = workbook.getSheet(sheetName).getRow(rowNum).getCell(cellNum);
				
				/*if(cell.getCellType()==CellType.FORMULA) {
					switch(cell.getCachedFormulaResultType()) {
					case STRING: value=cell.getStringCellValue();
					default:value="unsupported result type";
						break;
					}
				}*/
				
				if (cell != null && cell.getCellType() == CellType.FORMULA) {
	                if (cell.getCachedFormulaResultType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
	                    Date date = cell.getDateCellValue();  
	                    SimpleDateFormat sdf = new SimpleDateFormat("MM-dd-yyyy");
	                    dateStr = sdf.format(date);
	                }
	                else {
	                	dateStr = String.valueOf((int) cell.getNumericCellValue());	                	
	                }
				}
				else if(cell != null && cell.getCellType() == CellType.NUMERIC) {
					dateStr = String.valueOf((int) cell.getNumericCellValue());
				}
		}
		catch (FileNotFoundException e) {
			throw new InvalidExcelPathException("Test data Excel file not found!!!!");
			} 
		catch (IOException e) {
			throw new FrameworkExceptions("IO Excepton occured while reading test data excel file");
			}		
		return dateStr;
	}
	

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