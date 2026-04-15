package com.bpt.ui.view.excel.market;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Vector;
import java.util.regex.Pattern;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.BPTSettings;
import com.bpt.entity.MarketElementTmp;
import com.bpt.entity.PriceIndex;
import com.bpt.service.PriceIndexService;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;

@Component
@Scope("prototype")
public class MarketElementExcelHandler {

	@Autowired
	private PriceIndexService priceComponentService;
	@Autowired
	BPTSettings bptSettings;

	private String extensionName;

	// private static int headerRowNum = 1;
	// 列头所在的行
	private int COLUMN_ROW_NUM = -1;
	// 数据的第一行
	private int DATA_ROW_NUM = -1;

	private final Logger logger = LoggerFactory.getLogger(MarketElementExcelHandler.class);
	/**
	 * 解析Excel文件，并返回Transaction集合， 支持的文件格式包括：xls、xlsx。
	 * 
	 * @param excelFile
	 * @return
	 * @throws Exception
	 */
	public List<MarketElementTmp> decodeExcelFile(FtpFileReceiver receiver) throws Exception {
		// 创建要返回的集合
		List<MarketElementTmp> marketElementTmps = new ArrayList<MarketElementTmp>();

		// 创建文档对象
		Workbook book = buildWorkbook(receiver);
		Sheet sheet = book.getSheetAt(0);

		// 可用的最后一行
		int lastRowNum = sheet.getLastRowNum();

		try {
			// 所有的列信息,以列编号——列信息的形式保存
			Map<Integer, HashMap<String, String>> columnMap = buildColumnMap(sheet);

			if (columnMap.size() != 0) {
				// 遍历每一行数据
				for (int i = DATA_ROW_NUM; i <= lastRowNum; i++) {
					// 获取指定数据行
					Row row = sheet.getRow(i);
					// 允许为空
					if (null == row)
						continue;

					try {
						// 将生成的对象添加到集合中
						marketElementTmps.add(buildMarketElement(columnMap, row));
					} catch (Exception e) {
						logger.warn(e.toString());
						continue;
					}
				}
			}
		} catch (Exception e) {
			logger.warn(e.toString());
			return marketElementTmps;
		} finally {
			// 关闭文档资源
			book.close();
		}

		return marketElementTmps;
	}
	
	public List<MarketElementTmp> decodeSKExcelFile(FtpFileReceiver receiver) throws Exception {
		// 创建要返回的集合
		List<MarketElementTmp> marketElementTmps = new ArrayList<MarketElementTmp>();

		// 创建文档对象
		Workbook book = buildWorkbook(receiver);
		Sheet sheet = book.getSheetAt(0);

		// 可用的最后一行
		int lastRowNum = sheet.getLastRowNum();

		try {
			// 所有的列信息,以列编号——列信息的形式保存
			Map<Integer, HashMap<String, String>> columnMap = buildSKColumnMap(sheet);
			
			System.out.println("buildColumnMap:"+columnMap);

			if (columnMap.size() != 0) {
				// 遍历每一行数据
				for (int i = DATA_ROW_NUM; i <= lastRowNum; i++) {
					// 获取指定数据行
					Row row = sheet.getRow(i);
					// 允许为空
					if (null == row)
						continue;

					try {
						// 将生成的对象添加到集合中
						marketElementTmps.addAll(buildSKMarketElement(columnMap, row));
						
						System.out.println("Row:"+i+" columnMap Size:"+marketElementTmps.size());
					} catch (Exception e) {
						logger.warn(e.toString());
						continue;
					}
				}
			}
		} catch (Exception e) {
			logger.warn(e.toString());
			return marketElementTmps;
		} finally {
			// 关闭文档资源
			book.close();
		}

		return marketElementTmps;
	}

	private Workbook buildWorkbook(FtpFileReceiver receiver) throws Exception {
		// 判断文件是否为空
		if (receiver == null)
			throw new NullPointerException();
		// 判断文件是否存在
		if (receiver.getFos().size() == 0)
			throw new FileNotFoundException(receiver.getOldName());

		// 针对文件格式进行区别对待
		extensionName = FileUtil.getExtensionName(receiver.getOldName());

		InputStream inputStream = new ByteArrayInputStream(receiver.getFos().toByteArray());
		if (extensionName.equals("xls")) {
			// 针对2003格式文件，需要先创建POI文件系统，然后在读取文档
			POIFSFileSystem poifsFileSystem = new POIFSFileSystem(inputStream);
			return new HSSFWorkbook(poifsFileSystem);
		} else if (extensionName.equals("xlsx")) {
			// 针对2007格式文件
			return new XSSFWorkbook(inputStream);
		} else {
			throw new RuntimeException("文件格式不支持");
		}
	}

	private Map<Integer, HashMap<String, String>> buildColumnMap(Sheet sheet) {
		// 存放列信息的Map
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();

		// 所有的字段信息
		HashMap<String, HashMap<String, String>> property = bptSettings
				.getExcelTitlePropertyByClassName("MarketElement");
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

		if (row == null) {
			return null;
		}
		int firstColumnNum = row.getFirstCellNum();
		int lastColumnNum = row.getLastCellNum();

		Cell cell = null;
		String name = null;
		HashMap<String, String> tmp = null;
		HashSet<String> has = new HashSet<String>();

		// 遍历列
		for (int i = firstColumnNum; i < lastColumnNum; i++) {
			// 获取每一个列头
			cell = row.getCell(i);
			
			if(cell==null) {
				continue;
			}
			
			name = cell.getStringCellValue().toLowerCase();

			if (!title.containsKey(name)) {
				continue;
			}

			// 将每一列的字段存起来
			tmp = new HashMap<String, String>();
			tmp.put("name", title.get(name));
			tmp.putAll(property.get(title.get(name)));

			map.put(i, tmp);

			// 记录获得列
			has.add(title.get(name));
		}

		// 判断数据是否齐全
		Iterator<Entry<String, HashMap<String, String>>> iterator = property.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, HashMap<String, String>> entry = iterator.next();

			tmp = entry.getValue();

			if (tmp.get("isNeed").equals("Y") && !has.contains(entry.getKey())) {
				return new HashMap<Integer, HashMap<String, String>>();
			}
		}

		return map;
	}

	private Map<Integer, HashMap<String, String>> buildSKColumnMap(Sheet sheet) {
		// 存放列信息的Map
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();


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

		if (row == null) {
			return null;
		}
		int firstColumnNum = row.getFirstCellNum();
		int lastColumnNum = row.getLastCellNum();

		Cell cell = null;
		String name = null;
		HashMap<String, String> tmp = null;

		// 遍历列
		for (int i = firstColumnNum; i < lastColumnNum; i++) {
			// 获取每一个列头
			cell = row.getCell(i);
			
			if(cell==null) {
				continue;
			}
				
			name = cell.getStringCellValue();
			
			if(name.equalsIgnoreCase("Date")) {
				tmp = new HashMap<String, String>();
				tmp.put("name", "Date");
				map.put(i, tmp);
				
			}else {

				PriceIndex priceIndex = priceComponentService.findByCode(name);
				
				if (priceIndex==null) {
					continue;
				}
	
				// 将每一列的字段存起来
				tmp = new HashMap<String, String>();
				tmp.put("name", priceIndex.getComponentCode());
				
				map.put(i, tmp);
			}
		}

		return map;
	}
	
	private List<MarketElementTmp> buildSKMarketElement(Map<Integer, HashMap<String, String>> columnMap, Row row) {
		List elementList = new Vector();
		
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();
		map.putAll(columnMap);
		
		// 解析提示
		StringBuffer prompt = new StringBuffer();

		// 可用的第一个单元格的序号
		int firstDataNum = row.getFirstCellNum();
		// 可用的最后一个单元格的序号
		int lastDataNum = row.getLastCellNum();
		// 遍历当前行中的每一个（可用）的单元格
		
		Date date= null;
		
		for (int j = firstDataNum; j < lastDataNum; j++) {
			// 非解析列
			if (!columnMap.containsKey(j))
				continue;

			// 获取单元各以及所在列的信息
			Cell cell = row.getCell(j);
			HashMap<String, String> excelColumn = map.get(j);
			map.remove(j);

			String tmp = "";
			
			String headerName = excelColumn.get("name");
			if(headerName!=null&&cell!=null) {
				
				
				if(headerName.equalsIgnoreCase("Date")) {
					
					String criteria = "";			
					switch (cell.getCellType()) {
					case Cell.CELL_TYPE_NUMERIC:
						date = cell.getDateCellValue();
						break;
					case Cell.CELL_TYPE_STRING:
						criteria = cell.getStringCellValue();

						if (StringUtils.isTrimEmpty(criteria)) {
							break;
						}

						String value = formatDate(criteria);
						if (StringUtils.isTrimEmpty(value)) {
							date = null;
						} else {
							System.out.println("DateValue:"+value);
							SimpleDateFormat format = new SimpleDateFormat("dd/MM/yy");
							ParsePosition pos = new ParsePosition(0);
							date = format.parse(value, pos);
						}
						break;
					}	
					
				}else {
					PriceIndex priceIndex = priceComponentService.findByCode(headerName);
					MarketElementTmp marketElement = new MarketElementTmp();
					
					String criteria;
					
					switch (cell.getCellType()) {
					case Cell.CELL_TYPE_NUMERIC: // 数字
						criteria = cell.getNumericCellValue() + "";
						break;
					case Cell.CELL_TYPE_STRING: // 字符串
						criteria = StringUtils.formatSpaces(cell.getStringCellValue());
						break;
					default:
						cell.setCellType(Cell.CELL_TYPE_STRING);
						criteria = StringUtils.formatSpaces(cell.toString());
						break;
					}
					
					BigDecimal value = null;

					if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
						value = new BigDecimal(criteria.trim());

						marketElement.setValue(value);
						marketElement.setElement(priceIndex);
						marketElement.setDate(date);
						marketElement.setResult("Successful");
						
						elementList.add(marketElement);
					}
				}
			}

		}
		
		return elementList;
	}
	
	
	private MarketElementTmp buildMarketElement(Map<Integer, HashMap<String, String>> columnMap, Row row) {
		MarketElementTmp marketElement = new MarketElementTmp();
		
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();
		map.putAll(columnMap);
		
		// 解析提示
		StringBuffer prompt = new StringBuffer();

		// 可用的第一个单元格的序号
		int firstDataNum = row.getFirstCellNum();
		// 可用的最后一个单元格的序号
		int lastDataNum = row.getLastCellNum();
		// 遍历当前行中的每一个（可用）的单元格
		for (int j = firstDataNum; j < lastDataNum; j++) {
			// 非解析列
			if (!columnMap.containsKey(j))
				continue;

			// 获取单元各以及所在列的信息
			Cell cell = row.getCell(j);
			HashMap<String, String> excelColumn = map.get(j);
			map.remove(j);

			String tmp = "";

			// 根据数据类型分别处理
			switch (excelColumn.get("type")) {
			case "BasicColumn":
				tmp = setBasicColumn(marketElement, excelColumn, cell);
				break;
			case "ForeignColumn":
				tmp = setForeignColumn(marketElement, excelColumn, cell);
				break;
			case "DateColumn":
				tmp = setDateColumn(marketElement, excelColumn, cell);
				break;
			default:
				break;
			}

			if (!StringUtils.isTrimEmpty(tmp)) {
				if (j > firstDataNum)
					prompt.append("##");

				prompt.append(tmp);
			}
		}
		
		for (HashMap<String, String> tmp :map.values()) {
			if (tmp.get("isNeed").equals("Y")) {
				switch (tmp.get("name")) {
				case "element":
					prompt.append("The Index Code can not be empty.").append("##");;
					break;
				case "value":
					prompt.append("The Index Value can not be empty.").append("##");;
					break;
				case "date":
					prompt.append("The Date can not be empty.").append("##");;
					break;
				default:
					break;
				}
			}
		}
		
		marketElement.setResult(prompt.toString());
		
		return marketElement;
	}

	private String setBasicColumn(MarketElementTmp marketElement, HashMap<String, String> excelColumn, Cell dataCell) {
		String prompt = "";

		String criteria = "";

		if (dataCell == null) {
			if (excelColumn.get("isNeed").equals("Y"))
				prompt = "The Cell can not be empty.";

			return prompt;
		}

		switch (dataCell.getCellType()) {
		case Cell.CELL_TYPE_NUMERIC: // 数字
			criteria = dataCell.getNumericCellValue() + "";
			break;
		case Cell.CELL_TYPE_STRING: // 字符串
			criteria = StringUtils.formatSpaces(dataCell.getStringCellValue());
			break;
		default:
			dataCell.setCellType(Cell.CELL_TYPE_STRING);
			criteria = StringUtils.formatSpaces(dataCell.toString());
			break;
		}

		switch (excelColumn.get("name")) {
		case "value":
			BigDecimal value = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				value = new BigDecimal(criteria.trim());

				marketElement.setValue(value);
			}

			if (excelColumn.get("isNeed").equals("Y") && value == null) {
				prompt = "The Index Value can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = "The Index Value [" + criteria + "] format is not supported.";
			}
			break;
		default:
			break;
		}

		return prompt;
	}

	@SuppressWarnings("deprecation")
	private String setDateColumn(MarketElementTmp marketElement, HashMap<String, String> excelColumn, Cell dataCell) {
		String prompt = "";

		String criteria = "";
		boolean supported = true;
		Date date = null;

		if (dataCell == null) {
			if (excelColumn.get("isNeed").equals("Y"))
				prompt = "The Cell can not be empty.";

			return prompt;
		}

		switch (dataCell.getCellType()) {
		case Cell.CELL_TYPE_NUMERIC:
			date = dataCell.getDateCellValue();
			break;
		case Cell.CELL_TYPE_STRING:
			criteria = dataCell.getStringCellValue();

			if (StringUtils.isTrimEmpty(criteria)) {
				break;
			}

			String value = formatDate(criteria);
			if (StringUtils.isTrimEmpty(value)) {
				supported = false;
				date = null;
			} else {
				SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				ParsePosition pos = new ParsePosition(0);
				date = format.parse(value, pos);
			}
			break;
		}

		switch (excelColumn.get("name")) {
		case "date":
			marketElement.setDate(date);
			if (excelColumn.get("isNeed").equals("Y") && date == null) {
				// NotificationUtil.error("Index Code [" + criteria + "] does
				// not exist.");

				prompt = "The Date can not be empty.";
				if (!supported)
					prompt = "The Date [" + criteria + "] format is not supported.";
			}
			break;
		default:
			break;
		}

		return prompt;
	}

	private String formatDate(String value) {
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
		}

		if (Pattern.matches(ragex, value)) {
			return value;
		}

		return "";
	}

	private String setForeignColumn(MarketElementTmp marketElement, HashMap<String, String> excelColumn,
			Cell dataCell) {
		String prompt = "";
		String criteria = "";

		if (dataCell == null) {
			if (excelColumn.get("isNeed").equals("Y"))
				prompt = "The Cell can not be empty.";

			return prompt;
		}

		switch (dataCell.getCellType()) {
		case Cell.CELL_TYPE_NUMERIC: // 数字
			criteria = dataCell.getNumericCellValue() + "";
			break;
		case Cell.CELL_TYPE_STRING: // 字符串
			criteria = StringUtils.formatSpaces(dataCell.getStringCellValue());
			break;
		default:
			dataCell.setCellType(Cell.CELL_TYPE_STRING);
			criteria = StringUtils.formatSpaces(dataCell.toString());
			break;
		}

		switch (excelColumn.get("name")) {
		case "element":
			PriceIndex element = priceComponentService.findByCode(criteria);
			if (excelColumn.get("isNeed").equals("Y") && element == null) {
				// NotificationUtil.error("Index Code [" + criteria + "] does
				// not exist.");

				prompt = "The Index Code [" + criteria + "] does not exist.";
			}
			marketElement.setElement(element);
			break;
		default:
			break;
		}

		return prompt;
	}
}
