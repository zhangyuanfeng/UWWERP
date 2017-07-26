package com.bpt.ui.view.derivative.derivativeTransaction;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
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
import com.bpt.entity.Company;
import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeTransaction;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.CompanyService;
import com.bpt.service.DerivativeAccountService;
import com.bpt.service.DerivativeProductService;
import com.bpt.service.ItemService;
import com.bpt.util.FileUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Component
@Scope("prototype")
public class DerivativeTransactionExcelHandler {

	@Autowired
	private DerivativeAccountService accountService;
	@Autowired
	private DerivativeProductService productService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ItemService itemService;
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
	 * @return null:获取数据为空, isEmpty:获取数据不全
	 * @throws Exception
	 */
	public List<DerivativeTransaction> decodeExcelFile(File file) throws Exception {
		// 创建文档对象
		Workbook book = buildWorkbook(file);
		// 获取文档的第一个工作表
		Sheet sheet = book.getSheetAt(0);

		// 所有的列信息,以列编号——列信息的形式保存
		Map<Integer, HashMap<String, String>> columnMap = buildColumnMap(sheet);
		
		if (columnMap == null) {
			return null;
		} 
		
		if (columnMap.size() == 0) {
			return new ArrayList<DerivativeTransaction>();
		}

		// 创建要返回的集合
		List<DerivativeTransaction> derivativeTransactionList = new ArrayList<DerivativeTransaction>();
		DerivativeTransaction derivativeTransaction = null;

		// 可用的最后一行
		int lastRowNum = sheet.getLastRowNum();
		int count = 0;
		// 遍历每一行数据
		for (int i = DATA_ROW_NUM; i <= lastRowNum; i ++) {
			// 获取指定数据行
			Row row = sheet.getRow(i);
			// 允许为空
			if (null == row)
				continue;

			derivativeTransaction = buildDerivativeTransaction(columnMap, row);
			// 将生成的对象添加到集合中
			if (derivativeTransaction != null) {
				derivativeTransactionList.add(derivativeTransaction);
			}
			
			count ++;
		}
		
		// 关闭文档资源
		book.close();
		
		if (count == 0) {
			return null;
		}
		
		return derivativeTransactionList;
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
		HashMap<String, HashMap<String, String>> property = bptSettings.getExcelTitlePropertyByClassName("DerivativeTransaction");
		HashMap<String, String> title = bptSettings.getExcelTitleMapByClassName("DerivativeTransaction");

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
		HashSet<String> has = new HashSet<String>();
		
		// 遍历列
		for (int i = firstColumnNum; i < lastColumnNum; i++) {
			// 获取每一个列头
			cell = row.getCell(i);
			name = cell.getStringCellValue().toLowerCase();
			
			if (!title.containsKey(name)) {
//				errorInfo(cell, "非法字段[" + name + "]");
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
			case "NumberColumn":
				setNumberColumn(derivativeTransaction, excelColumn, cell);
				break;
			case "StringColumn":
				setStringColumn(derivativeTransaction, excelColumn, cell);
				break;
			case "ForeignColumn":
				setForeignColumn(derivativeTransaction, excelColumn, cell);
				break;
			case "DateColumn":
				setDateColumn(derivativeTransaction, excelColumn, cell);
				break;
			default:
				break;
			}
		}
		
		return derivativeTransaction;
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
				value = value.replaceAll("\\s+", " ").trim();
				
				String ragex = "^(2\\d)?\\d{2}\\-(1[0-2]|0?[1-9])\\-([1-2][0-9]|3[0-1]|0?[1-9])$"; 
				
				if (Pattern.matches(ragex, value)) {
					cell.setCellValue(value);
					
					isEmpty = false;
				}
			}
		} else if (excelColumn.get("type").equals("NumberColumn")) {
			switch (cell.getCellType()) {
			case Cell.CELL_TYPE_NUMERIC: // 数字
				if (cell.getNumericCellValue() != 0)
					isEmpty = false;
				break;
			case Cell.CELL_TYPE_STRING: // 字符串
				if (cell.getStringCellValue() != null) {
					String value = StringUtils.formatSpaces(cell.getStringCellValue());
					if (Pattern.matches("^\\d+(\\.d*)?$", value)) {
						BigDecimal d = new BigDecimal(value);
						
						if (d.compareTo(new BigDecimal("0")) != 0) {
							cell.setCellType(Cell.CELL_TYPE_STRING);
							cell.setCellValue(value);
							
							isEmpty = false;
						}
					}
				}
				break;
			default:
				break;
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
			default:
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

	private void setNumberColumn(DerivativeTransaction derivativeTransaction, HashMap<String, String> excelColumn, Cell dataCell) {
		String criteria = "";
		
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
		
		if (criteria.matches("^\\d+(.\\d*)?$")) {
			switch (excelColumn.get("name")) {
			case "lot":
				derivativeTransaction.setLot(new Integer(criteria));
				break;
			case "price":
				derivativeTransaction.setPrice(new BigDecimal(criteria));
				break;
			case "commission":
				derivativeTransaction.setCommission(new BigDecimal(criteria));;
				break;
			case "clearingFee":
				derivativeTransaction.setClearingFee(new BigDecimal(criteria));
				break;
			default:
				break;
			}
		}
	}
	
	@SuppressWarnings("deprecation")
	private void setStringColumn(DerivativeTransaction derivativeTransaction, HashMap<String, String> excelColumn, Cell dataCell) {
		String criteria = "";
		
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
		case "positionType":
			derivativeTransaction.setPositionType(criteria);
			break;
		default:
			break;
		}
	}
	
	@SuppressWarnings("deprecation")
	private void setDateColumn(DerivativeTransaction derivativeTransaction, HashMap<String, String> excelColumn, Cell dataCell) {
		String value = "";
		Date date = null;
		switch (dataCell.getCellType()) {
		case Cell.CELL_TYPE_NUMERIC:
			date = dataCell.getDateCellValue();
			break;
		case Cell.CELL_TYPE_STRING:
			value = dataCell.getStringCellValue();
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
			ParsePosition pos = new ParsePosition(0);
			date = format.parse(value, pos);
			break;
		}
		
		switch (excelColumn.get("name")) {
		case "tradeDate":
			derivativeTransaction.setTradeDate(date);;
			break;
		default:
			break;
		}
	}

	@SuppressWarnings("deprecation")
	private void setForeignColumn(DerivativeTransaction derivativeTransaction, HashMap<String, String> excelColumn, Cell dataCell) {
		String criteria = "";
		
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
		case "account":
			
			DerivativeAccount account = accountService.findByName(criteria);
			if (account == null) {
				NotificationUtil.error("Account [" + criteria + "] does not exist.");
			}
			derivativeTransaction.setAccount(account);
			break;
		case "brokerCode":
			Company broker = companyService.findByCode(criteria);
			if (broker == null) {
				NotificationUtil.error("Broker Code [" + criteria + "] does not exist.");
			}
			derivativeTransaction.setCompany(broker);
			break;
		case "productCode":
			DerivativeProduct product = productService.findByCode(criteria);
			if (product == null) {
				NotificationUtil.error("Product Code [" + criteria + "] does not exist.");
			}
			derivativeTransaction.setProduct(product);
			break;
		case "tradeType":
			ItemGroup tradeTypeGroup = new ItemGroup();
			tradeTypeGroup.setId(ItemConstants.GROUP_DERIVATIVE_TRADE_TYPE);
			Item tradeType = itemService.findByItemGroupAndName(tradeTypeGroup,criteria);
			if (tradeType == null) {
				NotificationUtil.error("Trade Type [" + criteria + "] does not exist.");
			}
			derivativeTransaction.setTradeType(tradeType);
			break;
		default:
			break;
		}
	}
}
