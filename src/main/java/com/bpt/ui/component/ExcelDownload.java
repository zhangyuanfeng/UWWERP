package com.bpt.ui.component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.util.FileUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.vaadin.server.StreamResource.StreamSource;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ExcelDownload implements StreamSource {
	private File file;
	Map<String, String> variableMap;
	
	public void init(File file, Map<String, String> variableMap) {
		this.file = file;
		this.variableMap = variableMap;
	}

	@Override
	public InputStream getStream() {
		// 判断文件是否为空
		if (file == null) {
			throw new NullPointerException();
		}
		
		if (ObjectUtils.isEmpty(variableMap)) {
			throw new RuntimeException("文件格式不支持");
		}

		// 创建文档对象
		Workbook book = null;
		
		try {
			// 判断文件是否存在
			if (!file.exists())
				throw new FileNotFoundException(file.getName());
			
			// 针对文件格式进行区别对待
			String extensionName = FileUtil.getExtensionName(file);
			
			if (extensionName.equals("xls")) {
				// 针对2003格式文件，需要先创建POI文件系统，然后在读取文档
				POIFSFileSystem poifsFileSystem = new POIFSFileSystem(new FileInputStream(file));;
				book = new HSSFWorkbook(poifsFileSystem);
			} else if (extensionName.equals("xlsx")) {
				// 针对2007格式文件
				book = new XSSFWorkbook(file);
			} else {
				throw new RuntimeException("文件格式不支持");
			}
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (InvalidFormatException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		// 获取文档的第一个工作表
		for (int s = 0; s < book.getNumberOfSheets(); s ++) {
			Sheet sheet = book.getSheetAt(s);
			
			// 可用的最后一行
			int lastRowNum = sheet.getLastRowNum();
			// 遍历每一行数据
			for (int r = 0; r <= lastRowNum; r ++) {
				// 获取指定数据行
				Row row = sheet.getRow(r);
				// 允许为空
				if (null == row)
					continue;
				
				// 可用的第一个单元格的序号
				int firstDataNum = row.getFirstCellNum();
				// 可用的最后一个单元格的序号
				int lastDataNum = row.getLastCellNum();
				// 遍历当前行中的每一个（可用）的单元格
				for (int c = firstDataNum; c < lastDataNum; c ++) {
					// 获取单元各以及所在列的信息
					Cell cell = row.getCell(c);
					// 允许为空
					if(cell == null
							|| cell.getCellType() != cell.CELL_TYPE_STRING
							|| StringUtils.isTrimEmpty(cell.getStringCellValue())) {
                        continue;
                    }
					
					//替换单元格内容  
					String value = cell.getStringCellValue();
					
					Map<String, String> tmp = new HashMap<String, String>();
					Matcher matcher = Pattern.compile("\\$\\{[a-zA-Z0-9_]+!!\\}").matcher(value);
					while (matcher.find()) {
						tmp.put(matcher.group(), matcher.group().replaceAll("[^a-zA-Z0-9_]", ""));
					}
					
					if (ObjectUtils.isEmpty(tmp)) {
						continue;
					}
					
					for (String key : tmp.keySet()) {
						
						String variable = tmp.get(key);
						String replace = "";
						if (variableMap.containsKey(variable)) {
							replace = variableMap.get(variable);
						}
								
						Matcher m = Pattern.compile("\\$\\{"+ variable +"!!\\}").matcher(value);
						value = m.replaceAll(replace);
					}
					
					//写入单元格内容  
	                cell.setCellType(cell.CELL_TYPE_STRING);  
	                cell.setCellValue(value);  
				}
			}
		}
		
		ByteArrayOutputStream buffer = null;
		
		try {
			buffer = new ByteArrayOutputStream();
			book.write(buffer);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return new ByteArrayInputStream(buffer.toByteArray());
	}

}
