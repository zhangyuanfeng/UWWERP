package com.bpt.ui.view.derivative.derivativeTransaction;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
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
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeTransaction;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.DerivativeProductService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;
import com.constant.ItemGroupConst;

@Component
@Scope("prototype")
public class DerivativeTransactionExcelHandler {

	@Autowired
	private DerivativeProductService productService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;
	@Autowired  
	BPTSettings bptSettings;
	
	private String extensionName;

	// 列头所在的行
	private int COLUMN_ROW_NUM = -1;
	// 数据的第一行
	private int DATA_ROW_NUM = -1;

	/**
	 * 解析Excel文件，并返回Transaction集合， 支持的文件格式包括：xls、xlsx。
	 * 
	 * @param excelFile
	 * @return null:获取数据为空, isEmpty:获取数据不全
	 * @throws Exception
	 */
	public List<DerivativeTransaction> decodeExcelFile(FtpFileReceiver receiver) throws Exception {
		// 创建要返回的集合
		List<DerivativeTransaction> derivativeTransactionList = new ArrayList<DerivativeTransaction>();
		
		// 创建文档对象
		Workbook book = buildWorkbook(receiver);
		// 获取文档的第一个工作表
		Sheet sheet = book.getSheetAt(0);
		
		// 可用的最后一行
		int lastRowNum = sheet.getLastRowNum();
		
		try {
			// 所有的列信息,以列编号——列信息的形式保存
			Map<Integer, HashMap<String, String>> columnMap = buildColumnMap(sheet, "DerivativeTransaction");
			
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
						derivativeTransactionList.add(buildDerivativeTransaction(columnMap, row));
					} catch (Exception e) {
						System.out.println(e);
						continue;
					}
				}
			}
			
		} catch (Exception e) {
			System.out.println(e);
			return derivativeTransactionList;
		} finally {
			// 关闭文档资源
			book.close();
		}
		
		return derivativeTransactionList;
	}
	
	private Workbook buildWorkbook(FtpFileReceiver receiver) throws Exception {
		// 判断文件是否为空
		if (receiver == null)
			throw new NullPointerException();
		// 判断文件是否存在
		if (receiver.getFos().size() == 0)
			throw new FileNotFoundException(receiver.getOldName());

		InputStream inputStream = new ByteArrayInputStream(receiver.getFos().toByteArray());
		
		// 针对文件格式进行区别对待
		extensionName = FileUtil.getExtensionName(receiver.getOldName());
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

	private Map<Integer, HashMap<String, String>> buildColumnMap(Sheet sheet, String className) {
		// 存放列信息的Map
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();

		// 所有的字段信息
		HashMap<String, HashMap<String, String>> property = bptSettings.getExcelColumnPropertyByClassName(className);
		HashMap<String, String> title = bptSettings.getExcelTitleConfigByClassName(className);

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
	
	private DerivativeTransaction buildDerivativeTransaction(Map<Integer, HashMap<String, String>> columnMap, Row row) {
		// 创建一个新的Transaction对象
		DerivativeTransaction derivativeTransaction = new DerivativeTransaction();
		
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
			HashMap<String, String> excelColumn = columnMap.get(j);
			map.remove(j);
			
			String tmp = "";
			
			// 根据数据类型分别处理
			switch (excelColumn.get("type")) {
			case "NumberColumn":
				tmp = setNumberColumn(derivativeTransaction, excelColumn, cell);
				break;
			case "ForeignColumn":
				tmp = setForeignColumn(derivativeTransaction, excelColumn, cell);
				break;
			case "TimeColumn":
				tmp = setTimeColumn(derivativeTransaction, excelColumn, cell);
				break;
			default:
				break;
			}
			
			if (!StringUtils.isTrimEmpty(tmp)) {
				if (prompt.length() > 0)
					prompt.append("##");

				prompt.append(tmp);
			}
		}
		
		for (HashMap<String, String> tmp :map.values()) {
			if (tmp.get("isNeed").equals("Y")) {
				if (prompt.length() > 0)
					prompt.append("##");
				
				switch (tmp.get("name")) {
				case "account":
					prompt.append("The Account can not be empty.");
					break;
				case "productCode":
					prompt.append("The Product Code can not be empty.");
					break;
				case "tradeType":
					prompt.append("The Trading Type can not be empty.");
					break;
				case "positionType":
					prompt.append("The Position Type can not be empty.");
					break;
				case "lot":
					prompt.append("The Trading Lot can not be empty.");
					break;
				case "price":
					prompt.append("The Trading Price can not be empty.").append("##");
					break;
				case "formatTime":
					prompt.append("The Trading Time can not be empty.").append("##");;
					break;
				default:
					break;
				}
			}
		}
		
		derivativeTransaction.setResult(prompt.toString());
		
		return derivativeTransaction;
	}

	@SuppressWarnings("deprecation")
	private String setNumberColumn(DerivativeTransaction derivativeTransaction, HashMap<String, String> excelColumn, Cell dataCell) {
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
		case "lot":
			Integer lot = null;

			if (criteria.matches("^[-+]?\\d+$")) {
				lot = new Integer(criteria);

				derivativeTransaction.setLot(lot);
			}

			if (excelColumn.get("isNeed").equals("Y") && lot == null) {
				prompt = "The Trading Lot can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+$"))
					prompt = "The Trading Lot [" + criteria + "] format is not supported.";
			}
			break;
		case "price":
			BigDecimal price = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				price = new BigDecimal(criteria);

				derivativeTransaction.setPrice(price);
			}

			if (excelColumn.get("isNeed").equals("Y") && price == null) {
				prompt = "The Trading Price can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = "The Trading Price [" + criteria + "] format is not supported.";
			}
			break;
		default:
			break;
		}
		
		return prompt;
	}
	
	@SuppressWarnings("deprecation")
	private String setTimeColumn(DerivativeTransaction derivativeTransaction, HashMap<String, String> excelColumn, Cell dataCell) {
		String prompt = "";

		String criteria = "";
		boolean supported = true;
		String date = null;

		if (dataCell == null) {
			if (excelColumn.get("isNeed").equals("Y"))
				prompt = "The Cell can not be empty.";

			return prompt;
		}

		switch (dataCell.getCellType()) {
		case Cell.CELL_TYPE_NUMERIC:
			SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
			date = dateFormat.format(dataCell.getDateCellValue());
			break;
		case Cell.CELL_TYPE_STRING:
			criteria = dataCell.getStringCellValue();

			if (StringUtils.isTrimEmpty(criteria)) {
				break;
			}

			String value = formatTime(criteria);
			if (StringUtils.isTrimEmpty(value)) {
				supported = false;
				date = null;
			} else {
				date = value;
			}
			break;
		}
		
		switch (excelColumn.get("name")) {
		case "formatTime":
			derivativeTransaction.setFormatTime(date);;
			if (excelColumn.get("isNeed").equals("Y") && date == null) {
				prompt = "The Trading Time can not be empty.";
				if (!supported)
					prompt = "The Trading Time [" + criteria + "] format is not supported.";
			}
			break;
		default:
			break;
		}
		
		return prompt;
	}
	
	private String formatTime(String value) {
		String tmp = formatDate(value);
		if (!StringUtils.isEmpty(tmp)) {
			return tmp.split("\\s")[1];
		}
		
		value = value.replaceAll("(日|秒)", " ");
		value = value.replaceAll("(点\\s*)|(时\\s*)|(分\\s*)", ":");
		value = value.replaceAll("\\s+", " ").trim();

		if (value.endsWith(":")) {
			value += "00";
		}

		String ragex = "^(1[0-9]|2[0-3]|0?[0-9])(:([1-5][0-9]|0?[0-9])(:([1-5][0-9]|0?[0-9]))?)?$";

		if (Pattern.matches(ragex, value)) {
			String ragex_hh24 = "^1[0-9]|2[0-3]|0?[0-9]$";
			String ragex_mi = "^(1[0-9]|2[0-3]|0?[0-9]):([1-5][0-9]|0?[0-9])$";

			if (Pattern.matches(ragex_hh24, value)) {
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

	@SuppressWarnings("deprecation")
	private String setForeignColumn(DerivativeTransaction derivativeTransaction, HashMap<String, String> excelColumn, Cell dataCell) {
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
		case "productCode":
			DerivativeProduct product = productService.findByCode(criteria);
			if (product == null) {
				prompt = "Product Code [" + criteria + "] does not exist.";
			}
			derivativeTransaction.setProduct(product);
			break;
		case "tradeType":
			Item tradeType = getItem(criteria);
			if (tradeType == null) {
				ItemGroup tradeTypeGroup = itemGroupService.findByName(ItemGroupConst.Derivative_Trading_Type);
				tradeType = itemService.findByItemGroupAndName(tradeTypeGroup,criteria);
			}
			if (tradeType == null) {
				prompt = "Trading Type [" + criteria + "] does not exist.";
			}
			derivativeTransaction.setTradeType(tradeType);
			break;
		case "positionType":
			Item positionType = getItem(criteria);
			if (positionType == null) {
				ItemGroup positionTypeGroup = itemGroupService.findByName(ItemGroupConst.Derivative_Position_Type);
				positionType = itemService.findByItemGroupAndName(positionTypeGroup,criteria);
			}
			if (positionType == null) {
				prompt = "Position Type [" + criteria + "] does not exist.";
			}
			derivativeTransaction.setPositionType(positionType);;
			break;
		default:
			break;
		}
		
		return prompt;
	}
	
	private Item getItem(String criteria) {
		Map<String, Item> map = new HashMap<>();
		
		map.put("买入", ItemEnum.getInstance().DERIVATIVE_TRADING_TYPE_BUY.getItem());
		map.put("买", ItemEnum.getInstance().DERIVATIVE_TRADING_TYPE_BUY.getItem());
		map.put("入", ItemEnum.getInstance().DERIVATIVE_TRADING_TYPE_BUY.getItem());
		map.put("卖出", ItemEnum.getInstance().DERIVATIVE_TRADING_TYPE_SELL.getItem());
		map.put("卖", ItemEnum.getInstance().DERIVATIVE_TRADING_TYPE_SELL.getItem());
		map.put("出", ItemEnum.getInstance().DERIVATIVE_TRADING_TYPE_SELL.getItem());
		
		map.put("开仓", ItemEnum.getInstance().DERIVATIVE_POSITION_TYPE_OPEN.getItem());
		map.put("平仓", ItemEnum.getInstance().DERIVATIVE_POSITION_TYPE_CLOSE.getItem());
		
		return map.get(criteria);
	}
}
