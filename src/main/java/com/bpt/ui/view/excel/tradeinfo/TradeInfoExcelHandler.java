package com.bpt.ui.view.excel.tradeinfo;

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
import com.bpt.entity.Contractresource;
import com.bpt.entity.MarketElementTmp;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.RMBTradeInfo;
import com.bpt.service.ContractresourceService;
import com.bpt.service.PriceIndexService;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;

@Component
@Scope("prototype")
public class TradeInfoExcelHandler {

	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	BPTSettings bptSettings;

	private String extensionName;

	// private static int headerRowNum = 1;
	// 列头所在的行
	private int COLUMN_ROW_NUM = -1;
	// 数据的第一行
	private int DATA_ROW_NUM = -1;

	private final Logger logger = LoggerFactory.getLogger(TradeInfoExcelHandler.class);
	/**
	 * 解析Excel文件，并返回Transaction集合， 支持的文件格式包括：xls、xlsx。
	 * 
	 * @param excelFile
	 * @return
	 * @throws Exception
	 */
	public List<RMBTradeInfo> decodeExcelFile(FtpFileReceiver receiver) throws Exception {
		// 创建要返回的集合
		List<RMBTradeInfo> marketElementTmps = new ArrayList<RMBTradeInfo>();

		// 创建文档对象
		Workbook book = buildWorkbook(receiver);
		Sheet sheet = book.getSheetAt(0);

		// 可用的最后一行
		int lastRowNum = sheet.getLastRowNum();

		try {
			// 所有的列信息,以列编号——列信息的形式保存
			Map<Integer, HashMap<String, String>> columnMap = buildColumnMap(sheet);

			System.out.println("columnMap:"+columnMap.size());
			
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

		System.out.println("marketElementTmps:"+marketElementTmps.size());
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
		HashMap<String, HashMap<String, String>> property = bptSettings.getExcelTitlePropertyByClassName("TradeInfoElement");
		HashMap<String, String> title = bptSettings.getExcelTitleMapByClassName("TradeInfoElement");

		System.out.println("title:"+title.toString());
			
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
			
		}

		return map;
	}

	private RMBTradeInfo buildMarketElement(Map<Integer, HashMap<String, String>> columnMap, Row row) {
		RMBTradeInfo marketElement = new RMBTradeInfo();
		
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
			case "NumberColumn":
				tmp = setBasicColumn(marketElement, excelColumn, cell);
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
		
		return marketElement;
	}

	private String setBasicColumn(RMBTradeInfo marketElement, HashMap<String, String> excelColumn, Cell dataCell) {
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
		
		String value = "";

		switch (excelColumn.get("name")) {
		case "resource":
			value = criteria.trim();
			
			if(value!=null&&value.startsWith("NG")) {
				value = value.substring(2,value.length());
			}

			Contractresource resource = contractresourceService.findByResourceRef(value);
			if(resource!=null) {
				List<Contractresource> resourceList = contractresourceService.findByCounterpartyResource(resource);
				
				for(Contractresource exportresource:resourceList) {
					if(exportresource.getContract().getCounterpartyId().getCompanyCode().equalsIgnoreCase("RGL")||exportresource.getContract().getCounterpartyId().getCompanyCode().equalsIgnoreCase("RYL")
							||exportresource.getContract().getCounterpartyId().getCompanyCode().equalsIgnoreCase("XINSTEEL")
							) {
						marketElement.setResource(exportresource);
						break;
					}
				}
				
				if(marketElement.getResource()==null) {
					marketElement.setComment(value + " not found.");
				}
			}else {
				marketElement.setResource(null);
				marketElement.setComment(value + " not found.");
			}

			break;
			
		case "data":
			value = criteria.trim();
			
			value = value.substring(value.indexOf(":")+1,value.length());
			
			value = value.substring(value.indexOf("：")+1,value.length());
			
			String[] info = value.split("[0-9]*\\.?[0-9]+");
		
			String[] number = value.split("[^0-9*\\.]");
			
			StringBuffer sb = new StringBuffer();
		    for(int i=0; i<number.length; i++) {
		           if("".equals(number[i])) {
		               continue;
		           }
		           sb.append(number[i]);
		           if(i != number.length - 1) {
		               sb.append(";");
		           }
		       }
		    
		    number = sb.toString().split(";");
			
			if(info.length>=2&&number.length>=3) {
				marketElement.setBuyer(info[0]);
				marketElement.setPort(info[1]);
				marketElement.setPrice(new BigDecimal(number[0]));
				marketElement.setQty(new BigDecimal(number[number.length-1]).multiply(new BigDecimal("10000")));
			}else {
				marketElement.setComment(value + " cannot convert");
			}
			
			break;
		case "buyer":
			value = criteria.trim();
			marketElement.setBuyer(value);
			break;
		case "port":
			value = criteria.trim();
			marketElement.setPort(value);
			break;
		case "price":
			BigDecimal price = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				price = new BigDecimal(criteria.trim());

				marketElement.setPrice(price);
			}
			break;
		case "qty":
			BigDecimal qty = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				qty = new BigDecimal(criteria.trim());

				marketElement.setQty(qty);
			}
			break;
			
		default:
			break;
		}

		return prompt;
	}

	@SuppressWarnings("deprecation")
	private String setDateColumn(RMBTradeInfo marketElement, HashMap<String, String> excelColumn, Cell dataCell) {
		String prompt = "";

		String criteria = "";
		boolean supported = true;
		Date date = null;
		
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
				SimpleDateFormat format = new SimpleDateFormat("yyyy/MM/dd");
				ParsePosition pos = new ParsePosition(0);
				date = format.parse(value, pos);
			}
			break;
		}

		switch (excelColumn.get("name")) {
			case "tradedate":
				marketElement.setTradeDate(date);
				if (excelColumn.get("isNeed").equals("Y") && date == null) {
					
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
}
