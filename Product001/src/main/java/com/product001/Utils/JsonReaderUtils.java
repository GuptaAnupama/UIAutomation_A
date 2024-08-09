package com.product001.Utils;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.product001.Constants.FrameworkConstants;
import com.product001.enums.ConfigProperties;
import com.product001.Exceptions.PropertyFileUsageException;

/**
 * To construct the map by the reading the config values from JSON. Not used in this framework but can be leveraged
 * instead of property file based on the requirements
 * 
 * @see PropertyUtils
 */
public class JsonReaderUtils {

	/**
	 * Private constructor to avoid external instantiation
	 */
	private JsonReaderUtils(){}
	
	private static Map<String, String> configMap;
	
	static {
		try {
			configMap = new ObjectMapper().readValue(new File(FrameworkConstants.getTestDataJsonPath()), 
					new TypeReference<HashMap<String,String>>() {});
			
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Receives the {@link com.product001.enums.ConfigProperties},converts to lower case,
	 * return the corresponding value for the key from the HashMap
	 * 
	 * @param key : To be fetched from json file
	 * @return corresponding value for the requested key if found else {@link PropertyFileUsageException}
	 */
	public static String get(ConfigProperties key) {
		if (Objects.isNull(key) || Objects.isNull(configMap.get(key.name().toLowerCase()))) {
			throw new PropertyFileUsageException("Property name " + key + " is not found. Please check config.properties");
		}
		return configMap.get(key.name().toLowerCase());
	}
}