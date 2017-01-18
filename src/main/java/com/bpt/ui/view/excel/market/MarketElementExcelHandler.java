package com.bpt.ui.view.excel.market;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.BPTSettings;
import com.bpt.entity.MarketElement;
import com.bpt.entity.PriceComponent;
import com.bpt.service.MarketElementService;
import com.bpt.service.PriceComponentService;
import com.bpt.util.FileUtil;
import com.bpt.util.NotificationUtil;

@Component
@Scope("prototype")
public class MarketElementExcelHandler {

	@Autowired
	private PriceComponentService priceComponentService;
	@Autowired
	private MarketElementService marketElementService;
	@Autowired  
	BPTSettings bptSettings;
	
	private String extensionName;

	// private static int headerRowNum = 1;
	// 列头所在的行
	private int COLUMN_ROW_NUM = -1;
	// 数据的第一行
	private int DATA_ROW_NUM = -1;

	/**
	 * 解析Excel文件，并返回Transaction集合， 支持的文件格式包括：xls、xlsx。
	 * 
	 * @param excelFile
	 * @return
	 * @throws Exception
	 */
	public List<MarketElement> decodeExcelFile(File file) throws Exception {
		// 创建文档对象
		Workbook book = buildWorkbook(file);
		// 获取文档的第一个工作表
		Sheet sheet = book.getSheetAt(0);

		// 所有的列信息,以列编号——列信息的形式保存
		Map<Integer, HashMap<String, String>> columnMap = buildColumnMap(sheet);

		// 创建要返回的集合
		List<MarketElement> marketElementList = new ArrayList<MarketElement>();
		MarketElement marketElement = null;

		// 可用的最后一行
		int lastRowNum = sheet.getLastRowNum();
		// 遍历每一行数据
		for (int i = DATA_ROW_NUM; i <= lastRowNum; i++) {
			// 获取指定数据行
			Row row = sheet.getRow(i);
			// 允许为空
			if (null == row)
				continue;

			marketElement = buildMarketElement(columnMap, row);
			// 将生成的对象添加到集合中
			marketElementList.add(marketElement);
		}
		// 关闭文档资源
		book.close();
		
		return marketElementList;
	}
	
	private Workbook buildWorkbook(File file) throws Exception {
		// 判断文件是否为空
		if (file == null)
			throw new NullPointerException();
		// 判断文件是否存在
		if (!file.exists())
			throw new FileNotFoundException(file.getName());

		// 针对文件格式进行区别对待
		extensionName = FileUtil.getExtensionName(file);
		if (extensionName.equals("xls")) {
			// 针对2003格式文件，需要先创建POI文件系统，然后在读取文档
			POIFSFileSystem poifsFileSystem = new POIFSFileSystem(new FileInputStream(file));
			return new HSSFWorkbook(poifsFileSystem);
		} else if (extensionName.equals("xlsx")) {
			// 针对2007格式文件
			return new XSSFWorkbook(file);
		} else {
			throw new RuntimeException("文件格式不支持");
		}
	}

	private Map<Integer, HashMap<String, String>> buildColumnMap(Sheet sheet) {
		// 存放列信息的Map
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();

		// 所有的字段信息
		HashMap<String, HashMap<String, String>> property = bptSettings.getExcelTitlePropertyByClassName("MarketElement");
		HashMap<String, String> title = bptSettings.getExcelTitleMapByClassName("MarketElement");

		// 获取列头所在的行
		for (int rowNum = 0; rowNum <= sheet.getLastRowNum(); rowNum++) {
			if (sheet.getRow(rowNum) != null) {
				COLUMN_ROW_NUM = rowNum;
				break;
			}
		}
		
		if (COLUMN_ROW_NUM == -1) {
			return null;
		}
		
		DATA_ROW_NUM = COLUMN_ROW_NUM + 1;
		
		Row row = sheet.getRow(COLUMN_ROW_NUM);
		
		int firstColumnNum = row.getFirstCellNum();
		int lastColumnNum = row.getLastCellNum();

		Cell cell = null;
		String name = null;
		HashMap<String, String> tmp = null;
		
		// 遍历列
		for (int i = firstColumnNum; i < lastColumnNum; i++) {
			// 获取每一个列头
			cell = row.getCell(i);
			name = cell.getStringCellValue();
			
			if (!title.containsKey(name)) {
				errorInfo(cell, "非法字段[" + name + "]");
			}
				
			// 将每一列的字段存起来
			tmp = new HashMap<String, String>();
			tmp.put("name", title.get(name));
			tmp.putAll(property.get(title.get(name)));
			
			map.put(i, tmp);
		}
		
		return map;
	}
	
	private MarketElement buildMarketElement(Map<Integer, HashMap<String, String>> columnMap, Row row) {
		// 创建一个新的Transaction对象
		MarketElement marketElement = new MarketElement();

		// 可用的第一个单元格的序号
		int firstDataNum = row.getFirstCellNum();
		// 可用的最后一个单元格的序号
		int lastDataNum = row.getLastCellNum();
		// 遍历当前行中的每一个（可用）的单元格
		for (int j = firstDataNum; j < lastDataNum; j++) {
			// 获取单元各以及所在列的信息
			Cell cell = row.getCell(j);
			HashMap<String, String> excelColumn = columnMap.get(j);
			// 非空验证
			checkCell(excelColumn, cell);
			// 根据数据类型分别处理
			switch (excelColumn.get("type")) {
			case "BasicColumn":
				setBasicColumn(marketElement, excelColumn, cell);
				break;
			case "ForeignColumn":
				setForeignColumn(marketElement, excelColumn, cell);
				break;
			case "DateColumn":
				setDateColumn(marketElement, excelColumn, cell);
				break;
			default:
				break;
			}
		}
		return marketElement;
	}

	/**
	 * 非空验证
	 * 
	 * @param transaction
	 * @param excelColumn
	 * @param dataCell
	 */
	@SuppressWarnings("deprecation")
	private void checkCell(HashMap<String, String> excelColumn, Cell cell) {
		boolean isEmpty = true;
		
		if (excelColumn.get("type").equals("DateColumn")) {
			String value = "";
			
			switch (cell.getCellType()) {
			case Cell.CELL_TYPE_NUMERIC:
                if (cell.getDateCellValue() != null) {
                	isEmpty = false;
                }
                break;
			case Cell.CELL_TYPE_STRING:
				value = cell.getStringCellValue();
				break;
			}
			
			if (!value.equals("")) {
				value = value.replaceAll("(\\-\\s*)|(\\/\\s*)|(\\.\\s*)|(年\\s*)|(月\\s*)", "\\-");
				value = value.replaceAll("(日|秒)", " ");
				value = value.replaceAll("(点\\s*)|(时\\s*)|(分\\s*)", ":");
				value = value.replaceAll("\\s+", " ").trim();
				
				if (value.endsWith(":")) {
					value += "00";
				}
				
				String ragex = "^(2\\d)?\\d{2}\\-(1[0-2]|0?[1-9])\\-([1-2][0-9]|3[0-1]|0?[1-9])"
						+ "(\\s(1[0-9]|2[0-3]|0?[0-9])(:([1-5][0-9]|0?[0-9])(:([1-5][0-9]|0?[0-9]))?)?)?$";
				
				if (Pattern.matches(ragex, value)) {
					String ragex_ = "^(2\\d)?\\d{2}\\-(1[0-2]|0?[1-9])\\-([1-2][0-9]|3[0-1]|0?[1-9])$"; 
					String ragex_hh24 = "^(2\\d)?\\d{2}\\-(1[0-2]|0?[1-9])\\-([1-2][0-9]|3[0-1]|0?[1-9])"
							+ "\\s(1[0-9]|2[0-3]|0?[0-9])$";
					String ragex_mi = "^(2\\d)?\\d{2}\\-(1[0-2]|0?[1-9])\\-([1-2][0-9]|3[0-1]|0?[1-9])"
							+ "\\s(1[0-9]|2[0-3]|0?[0-9]):([1-5][0-9]|0?[0-9])$";
					
					if (Pattern.matches(ragex_, value)) {
						value = value + " 00:00:00";
					} else if (Pattern.matches(ragex_hh24, value)) {
						value = value + ":00:00";
					} else if (Pattern.matches(ragex_mi, value)) {
						value = value + ":00";
					}
					
					cell.setCellValue(value);
					
					isEmpty = false;
				}
			}
		} else {
			switch (cell.getCellType()) {
			case Cell.CELL_TYPE_NUMERIC: // 数字
				if (cell.getNumericCellValue() != 0)
					isEmpty = false;
				break;
			case Cell.CELL_TYPE_STRING: // 字符串
				if (cell.getStringCellValue() != null)
					isEmpty = false;
				break;
			}
		}
		
		if (excelColumn.get("isNeed").equals("Y") && isEmpty) {
			errorInfo(cell, "不能为空");
		}
	}

	private void errorInfo(Cell dataCell, String info) {
		int rowIndex = dataCell.getRowIndex() + 1;
		int columnIndex = dataCell.getColumnIndex() + 1;
		StringBuffer buffer = new StringBuffer();
		buffer.append("[");
		buffer.append(rowIndex);
		buffer.append(",");
		buffer.append(columnIndex);
		buffer.append("]：");
		buffer.append(info);
		throw new RuntimeException(buffer.toString());
	}

	private void setBasicColumn(MarketElement marketElement, HashMap<String, String> excelColumn, Cell dataCell) {
		switch (excelColumn.get("name")) {
		case "value":
			marketElement.setValue(dataCell.getNumericCellValue());
			break;
		default:
			break;
		}
	}
	
	@SuppressWarnings("deprecation")
	private void setDateColumn(MarketElement marketElement, HashMap<String, String> excelColumn, Cell dataCell) {
		String value = "";
		Date date = null;
		switch (dataCell.getCellType()) {
		case Cell.CELL_TYPE_NUMERIC:
			date = dataCell.getDateCellValue();
			break;
		case Cell.CELL_TYPE_STRING:
			value = dataCell.getStringCellValue();
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			ParsePosition pos = new ParsePosition(0);
			date = format.parse(value, pos);
			break;
		}
		
		switch (excelColumn.get("name")) {
		case "date":
			marketElement.setDate(date);;
			break;
		default:
			break;
		}
	}

	private void setForeignColumn(MarketElement marketElement, HashMap<String, String> excelColumn, Cell dataCell) {
		switch (excelColumn.get("name")) {
		case "element":
			String criteria = dataCell.getStringCellValue();
			PriceComponent element = priceComponentService.findByCode(criteria);
			if (element == null) {
				// errorInfo(dataCell, "客户[" + partyName + "]不存在");
				NotificationUtil.error("客户[" + criteria + "]不存在");
			}
			marketElement.setElement(element);
			break;
		default:
			break;
		}
	}
}
