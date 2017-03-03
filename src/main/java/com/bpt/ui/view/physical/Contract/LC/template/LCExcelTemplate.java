package com.bpt.ui.view.physical.Contract.LC.template;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpHelper;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.LCResourceService;
import com.bpt.util.FileUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class LCExcelTemplate implements LCTemplate {

	private Letterofcredit lc;
	private String templateName;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private ApplicationContext context;

	public void initData(Letterofcredit lc, String templateName) {
		this.lc = lc;
		this.templateName = templateName;
	}

	@Override
	public InputStream getStream() {

		Map<String, Object> map = buildData();
		
		ByteArrayOutputStream source = new ByteArrayOutputStream();
		ByteArrayOutputStream target = new ByteArrayOutputStream();
		
		try {
			// 从FTP服务器读取模板文件
			FtpHelper ftpHelper = context.getBean(FtpHelper.class, "/ERP/Template/");
			ftpHelper.retrieveFile(templateName, source);
			// 将文件与数据整合
			fillDoc(new ByteArrayInputStream(source.toByteArray()), target, map);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return new ByteArrayInputStream(target.toByteArray());

	}

	private Map<String, Object> buildData() {
		// 查询出合同主项的子项信息
		List<LcResourceMapping> lcResourceList = lcResourceService.findByLetterofcredit(lc);

		// 将信息转换称Map
		Map<String, Object> lcMap = new HashMap<>();
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		DecimalFormat df = new DecimalFormat("#.00");

		// 主项
		Map<String, String> lcMain = new HashMap<>();
		lcMap.put("main", lcMain);
		
		if (lc.getRequestDate() != null)
			lcMain.put("${requestDate}", sdf.format(lc.getRequestDate()));
		
		if (lc.getApplicant() != null) {
			lcMain.put("${applicant}", lc.getApplicant().getCompanyName());
			
			if (!StringUtils.isTrimEmpty(lc.getApplicant().getCompanyAddress()))
				lcMain.put("${applicantAddress}", lc.getApplicant().getCompanyAddress());
		}
		
		if (lc.getCounterparty() != null) {
			lcMain.put("${counterparty}", lc.getCounterparty().getCompanyName());
			
			if (!StringUtils.isTrimEmpty(lc.getCounterparty().getCompanyAddress()))
				lcMain.put("${counterpartyAddress}", lc.getCounterparty().getCompanyAddress());
		}
		
		if (lc.getAdvisingBank() != null)
			lcMain.put("${advisingBank}", lc.getAdvisingBank().getCompanyName());
		
		if (!StringUtils.isTrimEmpty(lc.getSightUsance()))
			lcMain.put("${sightUsance}", lc.getSightUsance());
		
		if (lc.getExpiryDate() != null)
			lcMain.put("${expiryDate}", sdf.format(lc.getExpiryDate()));
		
		if (lc.getPlaceOfExpiry() != null)
			lcMain.put("${placeOfExpiry}", lc.getPlaceOfExpiry().getName());
		
		if (lc.getLcAmount() != null)
			lcMain.put("${lcAmount}", df.format(lc.getLcAmount()));
		
		double positive = lc.getPositiveTolerance() == null ? 0D : lc.getPositiveTolerance().doubleValue();
		double negative = lc.getNegativeTolerance() == null ? 0D : lc.getNegativeTolerance().doubleValue();
		
		StringBuffer sb = new StringBuffer();
		if (positive == negative) {
			if (positive > 0) {
				sb.append("+/-").append(df.format(positive));
			}
		} else {
			if (positive > 0)
	    		sb.append("+").append(df.format(positive));
	    	if (negative > 0)
	    	sb.append(positive > 0 ? "" : "/")
	    	.append("-").append(df.format(negative));
		}
		
		if (!sb.toString().equals(""))
			lcMain.put("${lcAmounTolerance}", sb.toString());
		
//		if (lc.getLatestShipmentDate() != null)
//			lcMain.put("${latestShipmentDate}", sdf.format(lc.getLatestShipmentDate()));
		
		if (!StringUtils.isTrimEmpty(lc.getPartialShipmentAllowed())) {
			if (lc.getPartialShipmentAllowed().toLowerCase().equals("yes"))
				lcMain.put("${partialShipmentAllowed}", "Yes Allowed");
			else
				lcMain.put("${partialShipmentAllowed}", "Not Allowed");
		}
		
		if (!StringUtils.isTrimEmpty(lc.getTranshipmentAllowed())) {
			if (lc.getTranshipmentAllowed().toLowerCase().equals("yes"))
				lcMain.put("${partialShipmentAllowed}", "Yes Allowed");
			else
				lcMain.put("${partialShipmentAllowed}", "Not Allowed");
		}

		// 资源
		List<Map<String, String>> lcResourceMapList = new ArrayList<>();
		lcMap.put("lcResourceList", lcResourceMapList);

		if (ObjectUtils.isEmpty(lcResourceList)) 
		{
			return lcMap;
		}
		
		if (lcResourceList.get(0).getResource() != null && lcResourceList.get(0).getResource().getContract() != null) {
			Contract contract = lcResourceList.get(0).getResource().getContract();
			if (contract.getLoadLocation() != null)
				lcMain.put("${loadLocation}", contract.getLoadLocation().getName());
			if (contract.getUnloadLocation() != null)
				lcMain.put("${unloadLocation}", contract.getUnloadLocation().getName());
		}
		
		for (LcResourceMapping lcResource : lcResourceList) {
			if (lcResource.getResource() == null) {
				continue ;
			}
			
			Contractresource resource = lcResource.getResource();
			
			Map<String, String> map = new HashMap<>();
			lcResourceMapList.add(map);
			
			if (resource.getCommodity() != null) {
				map.put("${commodityName}", resource.getCommodity().getName());
				
				if (resource.getCommodity().getCountry() != null)
					map.put("${commodityCountry}", resource.getCommodity().getCountry().getName());
			}
			
			if (lcResource.getQunatity() != null)
				map.put("${resourceQunatity}", df.format(lcResource.getQunatity()));
			
			positive = lcResource.getPositiveTolerance() == null ? 0D : lcResource.getPositiveTolerance().doubleValue();
			negative = lcResource.getNegativeTolerance() == null ? 0D : lcResource.getNegativeTolerance().doubleValue();
			
			sb = new StringBuffer();
			if (positive == negative) {
				if (positive > 0) {
					sb.append("+/-").append(df.format(positive));
				}
			} else {
				if (positive > 0)
		    		sb.append("+").append(df.format(positive));
		    	if (negative > 0)
		    	sb.append(positive > 0 ? "" : "/")
		    	.append("-").append(df.format(negative));
			}
			
			if (!sb.toString().equals(""))
				lcMain.put("${resourceQunatityTolerance}", sb.toString());
			
			sb = new StringBuffer();
//			sb.append(resource.getCurrency().getName())
//			.append(resource.getPriceDetail())
//			.append("/").append(resource.getUint())
//			.append(" ").append(resource.getContract().getIncorterms());
//			
			if (!sb.toString().equals(""))
				map.put("${provisionalPrice}", sb.toString());
		}

		return lcMap;
	}
	
	@SuppressWarnings({ "unchecked", "deprecation" })
	private void fillDoc(ByteArrayInputStream source, ByteArrayOutputStream target, Map<String, Object> map) {
		Map<String, String> mainMap = (Map<String, String>) map.get("main");
		
		// 创建文档对象
		Workbook book = null;

		try {
			if (source == null) {
				NotificationUtil.error("模版解析失败");
				throw new RuntimeException("模版解析失败");
			}

			if (FileUtil.getExtensionName(templateName).equals("xls")) {
				// 针对2003格式文件，需要先创建POI文件系统，然后在读取文档
				POIFSFileSystem poifsFileSystem = new POIFSFileSystem(source);
				book = new HSSFWorkbook(poifsFileSystem);
			} else if (FileUtil.getExtensionName(templateName).equals("xlsx")) {
				// 针对2007格式文件
				book = new XSSFWorkbook(new BufferedInputStream(source));
			} else {
				NotificationUtil.error("文件格式不支持");
				throw new RuntimeException("文件格式不支持");
			}

		} catch (IOException e) {
			e.printStackTrace();
			NotificationUtil.error("模版解析失败");
		}
		
		// 获取文档的第一个工作表
		for (int s = 0; s < book.getNumberOfSheets(); s++) {
			Sheet sheet = book.getSheetAt(s);
			
			Cell blockStartCell = null;
			Cell blockEndCell = null;
			boolean isBlock = false;
			String listMapName = "";
			List<Map<String, String>> listMap = new ArrayList<Map<String, String>>();

			// 可用的最后一行
			int lastRowNum = sheet.getLastRowNum();
			// 遍历每一行数据
			for (int r = 0; r <= lastRowNum; r++) {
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
				for (int c = firstDataNum; c < lastDataNum; c++) {
					// 获取单元各以及所在列的信息
					Cell cell = row.getCell(c);
					// 允许为空
					if (cell == null || cell.getCellType() != Cell.CELL_TYPE_STRING
							|| StringUtils.isTrimEmpty(cell.getStringCellValue())) {
						continue;
					}

					// 替换单元格内容
					String value = cell.getStringCellValue();
					
					if (value.matches("#iterator_start#[a-zA-Z0-9_]+#")) {
						Matcher matcher = Pattern.compile("#iterator_start#[a-zA-Z0-9_]+#").matcher(value);
						
						int count = 0;
						while (matcher.find()) {
							if (count == 0)
							listMapName = matcher.group().split("#")[2];
							else 
								break;
							count ++;
						}
						
						isBlock = true;
						
						value = matcher.replaceAll("");
						cell.setCellValue(value);
						
						listMap = (List<Map<String, String>>) map.get(listMapName);
						if (!ObjectUtils.isEmpty(listMap) && listMap.size() > 1)
							blockStartCell = cell;
					}
					
					if (value.matches("#iterator_end#" + listMapName + "#")) {
						isBlock = false;
						
						Matcher matcher = Pattern.compile("#iterator_end#" + listMapName + "#").matcher(value);
						value = matcher.replaceAll("");
						cell.setCellValue(value);
						
						if (!ObjectUtils.isEmpty(listMap) && listMap.size() > 1)
							blockEndCell = cell;
					}
					
					Map<String, String> tmp = new HashMap<String, String>();
					Matcher matcher = Pattern.compile("\\$\\{[a-zA-Z0-9_]+\\}").matcher(value);
					while (matcher.find()) {
						tmp.put(matcher.group(), matcher.group().replaceAll("[^a-zA-Z0-9_]", ""));
					}

					if (ObjectUtils.isEmpty(tmp)) {
						continue;
					}

					// 写入单元格内容
//					cell.setCellType(Cell.CELL_TYPE_STRING);
					if (isBlock) 
						continue;
					else 
						cell.setCellValue(replaceCell(value, tmp, mainMap));
				}
			}
			
			if (blockStartCell != null && blockEndCell != null) {
				sheet = replaceBlock(book, sheet, blockStartCell, blockEndCell, listMap);
			}
		}

		try {
			book.write(target);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	private String replaceCell(String value, Map<String, String> tmp, Map<String, String> map) {
		for (String key : tmp.keySet()) {
			String variable = tmp.get(key);
			String replace = "";
			// if (contractMain.containsKey(variable)) {
			// replace = contractMain.get(variable);
			// }
			if (map.containsKey(key)) {
				replace = map.get(key);
			}
			Matcher m = Pattern.compile("\\$\\{" + variable + "\\}").matcher(value);
			value = m.replaceAll(replace);
		}
		
		return value;
	}


	private Sheet replaceBlock(Workbook book, Sheet sheet, Cell blockStartCell, Cell blockEndCell, List<Map<String, String>> listMap) {
		if (sheet == null 
				|| blockStartCell == null || blockEndCell == null
				|| ObjectUtils.isEmpty(listMap)) {
			return sheet;
		}
		
		Map<String, String> sourceMap = listMap.get(0);
		listMap.remove(0);
		
		int iteratorIndex = 2;
		
		// 可用的最后一行
		int stratRowNum = blockStartCell.getRowIndex();
		// 可用的最后一行
		int lastRowNum = blockEndCell.getRowIndex();
		
		int iteratorRowNum = blockEndCell.getRowIndex() + 1;
					
		for (Map<String, String> map : listMap) {
			// 空行
			sheet.shiftRows(iteratorRowNum, sheet.getLastRowNum(), 1);
			sheet.createRow(iteratorRowNum);
			iteratorRowNum ++;
			
			for (int r = stratRowNum; r <= lastRowNum; r++) {
				// 获取指定数据行
				Row sourceRow = sheet.getRow(r);
				
				sheet.shiftRows(iteratorRowNum, sheet.getLastRowNum(), 1);
				Row row = sheet.createRow(iteratorRowNum);
				iteratorRowNum ++;
						
				// 允许为空
				if (null == sourceRow)
					continue;
				// 可用的第一个单元格的序号
				int firstDataNum = sourceRow.getFirstCellNum();
				if (r == stratRowNum) {
					firstDataNum = blockStartCell.getColumnIndex();
				}
				// 可用的最后一个单元格的序号
				int lastDataNum = sourceRow.getLastCellNum();
				// 遍历当前行中的每一个（可用）的单元格
				for (int c = firstDataNum; c < lastDataNum; c++) {
					// 获取单元各以及所在列的信息
					Cell sourceCell = sourceRow.getCell(c);
					
					// 复制单元格
					Cell newCell = copyCell(book, sourceCell, row.createCell(sourceCell.getColumnIndex()));
					
					// 允许为空
					if (sourceCell == null || sourceCell.getCellType() != Cell.CELL_TYPE_STRING
							|| StringUtils.isTrimEmpty(sourceCell.getStringCellValue())) {
						continue;
					}
					
					// 替换单元格内容
					String value = sourceCell.getStringCellValue();
					
					Matcher iMmatcher = Pattern.compile("#iterator_index#").matcher(value);
					value = iMmatcher.replaceAll(iteratorIndex + "");
					newCell.setCellValue(value);
					
					Map<String, String> tmp = new HashMap<String, String>();
					Matcher matcher = Pattern.compile("\\$\\{[a-zA-Z0-9_]+\\}").matcher(value);
					while (matcher.find()) {
						tmp.put(matcher.group(), matcher.group().replaceAll("[^a-zA-Z0-9_]", ""));
					}

					if (ObjectUtils.isEmpty(tmp)) {
						continue;
					}

					// 写入单元格内容
//					newCell.setCellType(Cell.CELL_TYPE_STRING);
					newCell.setCellValue(replaceCell(value, tmp, map));
						
				}// for (int c = firstDataNum; c < lastDataNum; c++)
			} // for (int r = stratRowNum; r <= lastRowNum; r++)
			
			iteratorIndex ++;
		} // end for (Map<String, String> map : listMap)
		
		for (int r = stratRowNum; r <= lastRowNum; r++) {
			// 获取指定数据行
			Row sourceRow = sheet.getRow(r);
					
			// 允许为空
			if (null == sourceRow)
				continue;
			// 可用的第一个单元格的序号
			int firstDataNum = sourceRow.getFirstCellNum();
			if (r == stratRowNum) {
				firstDataNum = blockStartCell.getColumnIndex();
			}
			// 可用的最后一个单元格的序号
			int lastDataNum = sourceRow.getLastCellNum();
			// 遍历当前行中的每一个（可用）的单元格
			for (int c = firstDataNum; c < lastDataNum; c++) {
				// 获取单元各以及所在列的信息
				Cell sourceCell = sourceRow.getCell(c);
				
				// 允许为空
				if (sourceCell == null || sourceCell.getCellType() != Cell.CELL_TYPE_STRING
						|| StringUtils.isTrimEmpty(sourceCell.getStringCellValue())) {
					continue;
				}
				
				// 替换单元格内容
				String value = sourceCell.getStringCellValue();
				
				Matcher iMmatcher = Pattern.compile("#iterator_index#").matcher(value);
				value = iMmatcher.replaceAll("1");
				sourceCell.setCellValue(value);
				
				Map<String, String> tmp = new HashMap<String, String>();
				Matcher matcher = Pattern.compile("\\$\\{[a-zA-Z0-9_]+\\}").matcher(value);
				while (matcher.find()) {
					tmp.put(matcher.group(), matcher.group().replaceAll("[^a-zA-Z0-9_]", ""));
				}

				if (ObjectUtils.isEmpty(tmp)) {
					continue;
				}

				// 写入单元格内容
//				sourceCell.setCellType(Cell.CELL_TYPE_STRING);
				sourceCell.setCellValue(replaceCell(value, tmp, sourceMap));
					
			}// for (int c = firstDataNum; c < lastDataNum; c++)
		} // for (int r = stratRowNum; r <= lastRowNum; r++)
		
		return sheet;
	}
	
	/**
	 * 复制单元格
	 * 
	 * @param sourceCell
	 * @param targetCell
	 */
	@SuppressWarnings("deprecation")
	private Cell copyCell(Workbook book, Cell sourceCell, Cell targetCell) {
		// 复制一个单元格样式到目的单元格样式
		CellStyle newstyle = copyCellStyle(sourceCell.getCellStyle(), book.createCellStyle());
		targetCell.setCellStyle(newstyle);

		// 评论
		if (sourceCell.getCellComment() != null) {
			targetCell.setCellComment(sourceCell.getCellComment());
		}

		// 不同数据类型处理
		int cellType = sourceCell.getCellType();
		targetCell.setCellType(cellType);

		if (cellType == Cell.CELL_TYPE_NUMERIC) {
			if (HSSFDateUtil.isCellDateFormatted(sourceCell)) {
				targetCell.setCellValue(sourceCell.getDateCellValue());
			} else {
				targetCell.setCellValue(sourceCell.getNumericCellValue());
			}
		} else if (cellType == Cell.CELL_TYPE_STRING) {
			targetCell.setCellValue(sourceCell.getRichStringCellValue());
		} else if (cellType == Cell.CELL_TYPE_BLANK) {
			// nothing21
		} else if (cellType == Cell.CELL_TYPE_BOOLEAN) {
			targetCell.setCellValue(sourceCell.getBooleanCellValue());
		} else if (cellType == Cell.CELL_TYPE_ERROR) {
			targetCell.setCellErrorValue(sourceCell.getErrorCellValue());
		} else if (cellType == Cell.CELL_TYPE_FORMULA) {
			targetCell.setCellFormula(sourceCell.getCellFormula());
		} else { // nothing29
		}
		
		return targetCell;
	}
	
	/**
	 * 复制一个单元格样式到目的单元格样式
	 * @param fromStyle
	 * @param toStyle
	 */
	@SuppressWarnings("deprecation")
	private CellStyle copyCellStyle(CellStyle fromStyle, CellStyle toStyle) {
		toStyle.setAlignment(fromStyle.getAlignment());
		//边框和边框颜色
		toStyle.setBorderBottom(fromStyle.getBorderBottom());
		toStyle.setBorderLeft(fromStyle.getBorderLeft());
		toStyle.setBorderRight(fromStyle.getBorderRight());
		toStyle.setBorderTop(fromStyle.getBorderTop());
		toStyle.setTopBorderColor(fromStyle.getTopBorderColor());
		toStyle.setBottomBorderColor(fromStyle.getBottomBorderColor());
		toStyle.setRightBorderColor(fromStyle.getRightBorderColor());
		toStyle.setLeftBorderColor(fromStyle.getLeftBorderColor());
		
		//背景和前景
		toStyle.setFillBackgroundColor(fromStyle.getFillBackgroundColor());
		toStyle.setFillForegroundColor(fromStyle.getFillForegroundColor());
		
		toStyle.setDataFormat(fromStyle.getDataFormat());
		toStyle.setFillPattern(fromStyle.getFillPattern());
//		toStyle.setFont(fromStyle.getFont(null));
		toStyle.setHidden(fromStyle.getHidden());
		toStyle.setIndention(fromStyle.getIndention());//首行缩进
		toStyle.setLocked(fromStyle.getLocked());
		toStyle.setRotation(fromStyle.getRotation());//旋转
		toStyle.setVerticalAlignment(fromStyle.getVerticalAlignment());
		toStyle.setWrapText(fromStyle.getWrapText());
		
		return toStyle;
	}
}
