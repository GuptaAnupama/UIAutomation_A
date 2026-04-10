package com.ciq.perf.automation.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;

import com.ciq.perf.automation.exceptions.FrameworkExceptions;
import com.ciq.perf.automation.exceptions.InvalidExcelPathException;

/**
 * Utility class to read or write to excel.
 * 
 * @see com.testnepal.listeners.MethodInterceptor
 * @see DataProviderUtils
 */
public final class CSVUtils {

	/**
	 * Private constructor to avoid external instantiation
	 */
	private CSVUtils() {}
	
	@SuppressWarnings("resource")
	public static ArrayList<String> csvColumnReader(int column, String filepath, String delimiter) {
		ArrayList<String> columnData = new ArrayList<String>();	
		
		File file = new File(filepath);
	      try {
	    	  BufferedReader bufferReader = new BufferedReader(new FileReader(file.getAbsoluteFile().toString()));
	    	  String line;
	    	  bufferReader.readLine();
	    	  while((line = bufferReader.readLine()) !=null) {	  
	    		  String[] values = line.split(",");
	                if (values.length > column) {
	                    columnData.add(values[column]);
	                }
	    	  	}	    	  
	      	}
	      catch (FileNotFoundException e) {
				throw new InvalidExcelPathException("File not found!!!!");
			} 
	      catch (IOException e) {
				throw new FrameworkExceptions("IO Exception occured while reading file");
	      }      
	      return columnData;
	}
	
	
	public static String readDataFromCSV(String filePath, String columnName) {
		String value = "";
		 try {
	            FileReader fr = new FileReader(filePath);
	            @SuppressWarnings("deprecation")
				Iterable<CSVRecord> records = CSVFormat.DEFAULT.withFirstRecordAsHeader().parse(fr);

	            // Iterate through each record in the CSV
	            for (CSVRecord record : records) {
	                value = record.get(columnName); 
	            }
	        } catch (IOException e) {
	            e.printStackTrace();
	        }
		return value;		
	}
}