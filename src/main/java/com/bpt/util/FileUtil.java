package com.bpt.util;

import java.io.File;

/**
 * 文件工具类
 * 
 * @author 宋永
 *
 */
public class FileUtil {

	/**
	 * 获取文件的扩展名
	 * 
	 * @param file
	 * @return
	 */
	public static String getExtensionName(File file) {
		return getExtensionName(file.getName());
	}
	
	public static String getExtensionName(String fileName) {
		return fileName.substring(fileName.lastIndexOf(".") + 1);
	}
}
