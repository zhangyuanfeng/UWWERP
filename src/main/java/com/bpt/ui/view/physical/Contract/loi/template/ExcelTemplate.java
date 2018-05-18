package com.bpt.ui.view.physical.Contract.loi.template;

import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Color;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Picture;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.service.FtpService;
import com.bpt.util.FileUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.downloader.WaterRemarkContract;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ExcelTemplate implements Template {

	private Map<String, Object> map;
	private String templateName;
	private String waterRemark;
	private String waterRemarkName;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private FtpService ftpService;
	// 记录行中 和并列
	private List<List<Integer[]>> rowForCombineCellList = new ArrayList<List<Integer[]>>();
	// 记录列中 和并行
	private List<List<Integer[]>> columnForCombineCellList = new ArrayList<List<Integer[]>>();

	public void initData(Map<String, Object> map, String templateName) {
		initData(map, templateName, WaterRemarkContract.OrginalWaterRemark);
	}
	
	public void initData(Map<String, Object> map, String templateName, String waterRemark) {
		this.map = map;
		this.templateName = templateName;
		this.waterRemark = WaterRemarkContract.OrginalWaterRemark;
		this.waterRemarkName = WaterRemarkContract.OrginalPath;
		if (StringUtils.equals(waterRemark, WaterRemarkContract.CopyWaterRemark)) {
			this.waterRemark = WaterRemarkContract.CopyWaterRemark;
			this.waterRemarkName = WaterRemarkContract.CopyPath;
		}
	}

	@Override
	public InputStream getStream() {
		ByteArrayOutputStream source = new ByteArrayOutputStream();
		ByteArrayOutputStream target = new ByteArrayOutputStream();
		
		try {
			// 从FTP服务器读取模板文件
			ftpService.retrieveFile("Template",templateName, source);
			// 将文件与数据整合
			fillDoc(new ByteArrayInputStream(source.toByteArray()), target, map);
			return new ByteArrayInputStream(target.toByteArray());
		} catch (Exception e) {
			
			NotificationUtil.error(e.getMessage());
			return null;			
		}

	}
	
	@SuppressWarnings({ "unchecked", "deprecation" })
	private void fillDoc(ByteArrayInputStream source, ByteArrayOutputStream target, Map<String, Object> map) {
		Map<String, String> mainMap = (Map<String, String>) map.get("main");
		
		// 创建文档对象
		Workbook book = null;
		
		CellStyle style = null;
		Font font= null;
		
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

		style = book.createCellStyle(); // 样式对象   
		font = book.createFont(); //红色字体
		font.setColor(Font.COLOR_RED);
		style.setFont(font);
		
		// 遍历每个一个工作表
		for (int s = 0; s < book.getNumberOfSheets(); s++) {
			Sheet sheet = book.getSheetAt(s);
			
			// 获取初始合并单元格Range
			initCombineCellRangeList(sheet);
			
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
					
					Matcher matcherStrat = Pattern.compile("#iterator_start#[a-zA-Z0-9_]+#").matcher(value);
					int count = 0;
					while (matcherStrat.find()) {
						if (count == 0) {
							String iteratorName = matcherStrat.group().split("#")[2];
							
							Map<String, List<Map<String, String>>> iteratorMap = (Map<String, List<Map<String, String>>>) map.get(iteratorName);
							if (!ObjectUtils.isEmpty(iteratorMap)) {
								List<Map<String, String>> iteratorList = (List<Map<String, String>>) iteratorMap.get(iteratorName);
								
								if (!ObjectUtils.isEmpty(iteratorList)) {
									value = replaceIterator(book, sheet, r, lastRowNum, c, iteratorName, iteratorList);
									if(NumberUtils.isFloatNumber(value)){
										cell.setCellValue(new Double(value));
									}else{
										cell.setCellValue(value);
									}
								}
							}
							
							// 变更 可用的最后一行
							lastRowNum = sheet.getLastRowNum();
						}
						else 
							break;
						
						count ++;
					}
					
					// a-zA-Z0-9_\\.\\s\\+\\-\\>\\<≥≤
					Map<String, String> tmp = new HashMap<String, String>();
					Matcher matcher = Pattern.compile("\\$\\{[^\\$\\{]+\\}").matcher(value);
					while (matcher.find()) {
						// ^a-zA-Z0-9_\\.
						tmp.put(matcher.group(), matcher.group().replaceAll("[\\$\\{\\}]", ""));
					}

					if (ObjectUtils.isEmpty(tmp)) {
						continue;
					}

					// 写入单元格内容
					value = replaceCell(value, tmp, mainMap);
					if(NumberUtils.isFloatNumber(value)){
						cell.setCellValue(new Double(value));
					}else{
						cell.setCellValue(value);
					}
				} // end 遍历当前行中的每一个（可用）的单元格
			} // end 遍历每一行数据
			
			// 替换未知变量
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
					// 写入单元格内容
					cell.setCellValue(clearUnknownVariables(value));
				} // end 遍历当前行中的每一个（可用）的单元格
			} // end 遍历每一行数据
			
			// 合并单元格
			changeCombineCell(sheet);
			
			int waterRemarkWidth = WaterRemarkContract.Orginal_Width;
			if (StringUtils.equals(waterRemark, WaterRemarkContract.CopyWaterRemark)) {
				waterRemarkWidth = WaterRemarkContract.Copy_Width;
			}
			
			int waterRemarkHeight = WaterRemarkContract.Orginal_Height;
			if (StringUtils.equals(waterRemark, WaterRemarkContract.CopyWaterRemark)) {
				waterRemarkWidth = WaterRemarkContract.Copy_Height;
			}
			
			// 为Excel打上水印
			try {
				putWaterRemarkToExcel(book, sheet, 
						WaterRemarkContract.startXCol_Cert, WaterRemarkContract.startYRow_Cert, 
						WaterRemarkContract.betweenXCol_Cert, WaterRemarkContract.betweenYRow_Cert, 
						WaterRemarkContract.XCount_Cert, WaterRemarkContract.YCount_Cert, 
						waterRemarkWidth, waterRemarkHeight);
			} catch (IOException e) {
				e.printStackTrace();
			}
		} // end 遍历每个一个工作表

		try {
			book.write(target);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	private String replaceIterator(Workbook book, Sheet sheet, int rowStart, int oldLastRowNum,
			int currentColumn, String iteratorName, List<Map<String, String>> iteratorList) {
		if (sheet == null || StringUtils.isTrimEmpty(iteratorName)) {
			return "";
		}
		
		if (iteratorList == null) {
			iteratorList = new ArrayList<Map<String, String>>();
		}
		
		String currentValue = "";
		
		Cell entryStartCell = null;
		Cell entryEndCell = null;
		boolean isEntry = false;

		// 可用的最后一行
		int lastRowNum = sheet.getLastRowNum();
		// 可用的最后一Cell
		Cell lastCell = null;
		// 遍历每一行数据
		for (int r = rowStart; r <= lastRowNum; r++) {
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
				
				// 获取Sheet的可用的最后一Cell
				lastCell = cell;
				// 允许为空
				if (cell == null || cell.getCellType() != Cell.CELL_TYPE_STRING
						|| StringUtils.isTrimEmpty(cell.getStringCellValue())) {
					continue;
				}

				// 替换单元格内容
				String value = cell.getStringCellValue();
				
				boolean mark = false;
				
				Matcher matcherStrat = Pattern.compile("#iterator_start#"+iteratorName+"#").matcher(value);
				int count = 0;
				while (matcherStrat.find()) {
					if (count == 0) {
						mark = true;
					}
					else 
						break;
					
					count ++;
				}
				
				if (!isEntry && mark) {
					isEntry = true;
					
					value = matcherStrat.replaceAll("");
					if(NumberUtils.isFloatNumber(value)){
						cell.setCellValue(new Double(value));
					}else{
						cell.setCellValue(value);
					}
					
					entryStartCell = cell;
					
					mark = false;
				}
				
				Matcher matcherEnd = Pattern.compile("#iterator_end#" + iteratorName + "#").matcher(value);
				count = 0;
				while (matcherEnd.find()) {
					if (count == 0) {
						mark = true;
					}
					else 
						break;
					
					count ++;
				}
				
				if (isEntry && mark) {
					isEntry = false;
					
					value = matcherEnd.replaceAll("");
					if(NumberUtils.isFloatNumber(value)){
						cell.setCellValue(new Double(value));
					}else{
						cell.setCellValue(value);
					}
					
					entryEndCell = cell;
					mark = false;
				}
				
				if (r == rowStart && c == currentColumn) {
					currentValue = value;
				}
			}
		}
		
		if (entryStartCell != null) {
			if (entryEndCell != null) {
				return replaceEntry(book, sheet, entryStartCell, entryEndCell, iteratorList, iteratorName, rowStart, currentColumn);
			} else {
				Map<String, String> sourceMap = ObjectUtils.isEmpty(iteratorList) ? new HashMap<String, String>() : iteratorList.get(0);
				
				// 解析source
				return replaceSource(sheet, entryStartCell, lastCell, sourceMap, iteratorName, rowStart, currentColumn);
			}
		} 
		
		return currentValue;
	}
	
	private String replaceEntry(Workbook book, Sheet sheet, Cell blockStartCell, Cell blockEndCell,
			List<Map<String, String>> listMap, String superName, int currentRow, int currentColumn) {
		if (sheet == null 
				|| blockStartCell == null || blockEndCell == null) {
			return "";
		}
		
		Map<String, String> sourceMap = ObjectUtils.isEmpty(listMap) ? new HashMap<String, String>() : listMap.get(0);
		
		if ( ObjectUtils.isEmpty(listMap) || listMap.size() == 1) {
			// 解析source
			return replaceSource(sheet, blockStartCell, blockEndCell, sourceMap, superName, currentRow, currentColumn);
		}

		// 可用的第一行
		int stratRowNum = blockStartCell.getRowIndex();
		// 可用的最后一行
		int lastRowNum = blockEndCell.getRowIndex();
		
		// 复制source，解析target
		if (!ObjectUtils.isEmpty(listMap) && listMap.size() > 1) {
			listMap.remove(0);

			int iteratorIndex = 2;
			int iteratorRowNum = blockEndCell.getRowIndex() + 1;
			// 末行循环复制，新加有效可操作末行
			if (blockEndCell.getRowIndex() == sheet.getLastRowNum()) 
				sheet.createRow(iteratorRowNum);

			
			boolean hasSpaceRow = false;
			// 复制同行,不必添加空行
			if(stratRowNum < lastRowNum) {
				hasSpaceRow = true;
			}
			
			// 子循环标识name
			String subiterator_name = "";
					
			for (Map<String, String> map : listMap) {
				// 复制同行,不必添加空行
				if(hasSpaceRow) {
					// 空行
					sheet.shiftRows(iteratorRowNum, sheet.getLastRowNum(), 1);
					sheet.createRow(iteratorRowNum);
					iteratorRowNum ++;
				}
				
				subiterator_name = map.get("subiterator_name");
				
				// 遍历每一行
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
						
						if (sourceCell == null)
							continue ;
						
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
						
						// 设置自循环名称
						value = setSubIteratorName(superName, subiterator_name, value);
						newCell.setCellValue(value);
						
						Map<String, String> tmp = new HashMap<String, String>();
						Matcher matcher = Pattern.compile("\\$\\{[^\\$\\{]+\\}").matcher(value);
						while (matcher.find()) {
							tmp.put(matcher.group(), matcher.group().replaceAll("[\\$\\{\\}]", ""));
						}

						if (ObjectUtils.isEmpty(tmp)) {
							continue;
						}

						// 写入单元格内容
						value = replaceCell(value, tmp, map);
							
						if(NumberUtils.isFloatNumber(value)){
							newCell.setCellValue(new Double(value));
						}else{
							newCell.setCellValue(value);
						}
					}// end 遍历当前行中的每一个（可用）的单元格 for (int c = firstDataNum; c < lastDataNum; c++)
					
				} // end 遍历每一行 for (int r = stratRowNum; r <= lastRowNum; r++)
				
				iteratorIndex ++;
			} // end for (Map<String, String> map : listMap)
			
			// 复制合并单元格Range
			copyCombineCellRangeList(stratRowNum, lastRowNum, hasSpaceRow, listMap.size(), lastRowNum + 1);
		} // end 复制source，解析target
		
		// 解析source
		return replaceSource(sheet, blockStartCell, blockEndCell, sourceMap, superName, currentRow, currentColumn);
	}
	
	private String replaceSource(Sheet sheet, Cell blockStartCell, Cell blockEndCell,
			Map<String, String> sourceMap, String superName, int currentRow, int currentColumn) {
		if (sheet == null 
				|| blockStartCell == null || blockEndCell == null) {
			return "";
		}
		
		String currentValue = "";
		
		// 可用的第一行
		int stratRowNum = blockStartCell.getRowIndex();
		// 可用的最后一行
		int lastRowNum = blockEndCell.getRowIndex();
		// 遍历每一行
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
			
			// 子循环标识name
			String subiterator_name = sourceMap.get("subiterator_name");
			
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
				if(NumberUtils.isFloatNumber(value)){
					sourceCell.setCellValue(new Double(value));
				}else{
					sourceCell.setCellValue(value);
				}
				
				// 设置自循环名称
				value = setSubIteratorName(superName, subiterator_name, value);
				if(NumberUtils.isFloatNumber(value)){
					sourceCell.setCellValue(new Double(value));
				}else{
					sourceCell.setCellValue(value);
				}
				
				Map<String, String> tmp = new HashMap<String, String>();
				Matcher matcher = Pattern.compile("\\$\\{[^\\$\\{]+\\}").matcher(value);
				while (matcher.find()) {
					tmp.put(matcher.group(), matcher.group().replaceAll("[\\$\\{\\}]", ""));
				}

				if (ObjectUtils.isEmpty(tmp)) {
					continue;
				}

				value = replaceCell(value, tmp, sourceMap);
				
				// 写入单元格内容
				if(NumberUtils.isFloatNumber(value)){
					sourceCell.setCellValue(new Double(value));
				}else{
					sourceCell.setCellValue(value);
				}
				
				if (r == currentRow && c == currentColumn) {
					currentValue = value;
				}
			}// end 遍历当前行中的每一个（可用）的单元格 for (int c = firstDataNum; c < lastDataNum; c++)
		} // end 遍历每一行 for (int r = stratRowNum; r <= lastRowNum; r++)
		
		return currentValue;
	}
	
	// 设置自循环名称
	private String setSubIteratorName(String superName, String subiterator_name, String sourceValue) {
		if (StringUtils.isTrimEmpty(sourceValue) 
				|| StringUtils.isTrimEmpty(superName) || StringUtils.isTrimEmpty(subiterator_name)) {
			return sourceValue;
		}

		Matcher matcherStrat = Pattern.compile("#iterator_start#[a-zA-Z0-9_]+#").matcher(sourceValue);
		int count = 0;
		String iteratorName = "";
		while (matcherStrat.find()) {
			if (count == 0) {
				iteratorName = matcherStrat.group().split("#")[2];
			}
			else 
				break;
			
			count ++;
		}
		
		if (!StringUtils.isTrimEmpty(iteratorName)) {
			return matcherStrat.replaceAll("#iterator_start#"+ superName + "_" + iteratorName + "_" + subiterator_name +"#");
		}
		
		Matcher matcherEnd = Pattern.compile("#iterator_end#[a-zA-Z0-9_]+#").matcher(sourceValue);
		count = 0;
		iteratorName = "";
		while (matcherEnd.find()) {
			if (count == 0) {
				iteratorName = matcherEnd.group().split("#")[2];
			}
			else 
				break;
			
			count ++;
		}
		
		if (!StringUtils.isTrimEmpty(iteratorName)) {
			return matcherEnd.replaceAll("#iterator_end#"+ superName + "_" + iteratorName + "_" + subiterator_name +"#");
		}
		
		return sourceValue;
	}
	
	private String replaceCell(String value, Map<String, String> variables, Map<String, String> map) {
		for (String key : variables.keySet()) {
			if (map.containsKey(key)) {
				String replace = "";
				if (map.containsKey(key)) {
					replace = map.get(key);
				}
				
				String variable = variables.get(key);
				Matcher m = Pattern.compile("\\$\\{" + variable + "\\}").matcher(value);
				value = m.replaceAll(replace);
			}
		}
		
		return value;
	}
	
	/**
	 * 替换未知变量
	 * @param value
	 * @return
	 */
	private String clearUnknownVariables(String value) {
		Matcher matcher = Pattern.compile("\\$\\{[^\\$\\{]+\\}").matcher(value);
		value = matcher.replaceAll("");
		matcher = Pattern.compile("#iterator_start#[a-zA-Z0-9_]+#").matcher(value);
		value = matcher.replaceAll("");
		matcher = Pattern.compile("iterator_index").matcher(value);
		value = matcher.replaceAll("");
		matcher = Pattern.compile("#iterator_end#[a-zA-Z0-9_]+#").matcher(value);
		value = matcher.replaceAll("");
		
		return value;
	}
	
	/**
	 * 复制单元格
	 * 
	 * @param sourceCell
	 * @param targetCell
	 */
	@SuppressWarnings("deprecation")
	private Cell copyCell(Workbook book, Cell sourceCell, Cell targetCell) {
		// 复制源单元格样式到目的单元格样式
		copyCellStyle(book, sourceCell, targetCell);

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
	 * 复制源单元格样式到目的单元格样式 
	 * 
	 * @param sourceCell
	 * @param targetCell
	 */
	private void copyCellStyle(Workbook book, Cell sourceCell, Cell targetCell) {
		CellStyle style = book.createCellStyle();
		// 克隆出一个 style
		style.cloneStyleFrom(sourceCell.getCellStyle());    

		targetCell.setCellStyle(style);
	}
	
	/**
	 * 获取初始合并单元格集合
	 * @param sheet
	 * @param list
	 */
	private List<CellRangeAddress> getCombineCellList(Sheet sheet) {
		List<CellRangeAddress> list = new ArrayList<CellRangeAddress>();
		
		// 获得一个 sheet 中合并单元格的数量
		int sheetmergerCount = sheet.getNumMergedRegions();
		// 遍历合并单元格
		for (int i = 0; i < sheetmergerCount; i++) {
			// 获得合并单元格加入list中
			CellRangeAddress cra = sheet.getMergedRegion(i);
			list.add(cra);
		}
		
		return list;
	}
	
	/**
	 * 获取初始合并单元格Range
	 * @param sheet
	 * @param combineCellList
	 */
	private void initCombineCellRangeList(Sheet sheet) {
		// 获取合并单元格集合
		List<CellRangeAddress> combineCellList = getCombineCellList(sheet);
		
		if (ObjectUtils.isEmpty(combineCellList))
			return ;
		
		// 可用的最后一行
		int lastRowNum = sheet.getLastRowNum();
		// 可用的最后一列
		int lastColumnNum = 0;
		// 遍历每一行数据, 初始化rowForCombineCellList
		for (int r = 0; r <= lastRowNum; r ++) {
			List<Integer[]> rangeCellList = new ArrayList<Integer[]>();
			
			rowForCombineCellList.add(rangeCellList);
			
			// 获取指定数据行
			Row row = sheet.getRow(r);
			// 允许为空
			if (null == row)
				continue;
			
			// 可用的最后一个单元格的序号
			int lastDataNum = row.getLastCellNum();
			if (lastDataNum > lastColumnNum) {
				lastColumnNum = lastDataNum;
			}
		}
		
		// 初始化columnForCombineCellList
		for (int c = 0; c <= lastColumnNum; c ++) {
			List<Integer[]> rangeCellList = new ArrayList<Integer[]>();
			
			columnForCombineCellList.add(rangeCellList);
		}
		
		int firstC = 0;
		int lastC = 0;
		int firstR = 0;
		int lastR = 0;

		for (CellRangeAddress cra : combineCellList) {
			// 获得合并单元格的起始行, 结束行, 起始列, 结束列
			firstR = cra.getFirstRow();
			lastR = cra.getLastRow();
			firstC = cra.getFirstColumn();
			lastC = cra.getLastColumn();
			
			List<Integer[]> rangeCellList = rowForCombineCellList.get(firstR);
			
			Integer[] range = new Integer[]{firstR, lastR, firstC, lastC};
			rangeCellList.add(range);
			
			List<Integer[]> rangeRowList = columnForCombineCellList.get(firstC);
			
			range = new Integer[]{firstR, lastR, firstC, lastC};
			rangeRowList.add(range);
		}
	}
	
	/**
	 * 复制合并单元格Range
	 * @param copyRowStrat
	 * @param copyRowEnd
	 * @param hasSpaceRow
	 * @param copyNum
	 * @param changeRowStart
	 */
	private void copyCombineCellRangeList(int copyRowStrat, int copyRowEnd, boolean hasSpaceRow, int copyNum, int changeRowStart) {
		// 移动间隔
		int interval = copyRowEnd - copyRowStrat + 1;
		if (hasSpaceRow)
			interval += 1;
		
		// 被移动行
		List<List<Integer[]>> move = new ArrayList<List<Integer[]>>();
		for (int r = changeRowStart; r < rowForCombineCellList.size(); r ++) {
			move.add(rowForCombineCellList.get(r));
		}
		
		// 暂时删除 被移动行
		for (int r = move.size() - 1; r >= 0; r --) {
			rowForCombineCellList.remove(changeRowStart + r);
		}
		
		// 插入复制行
		for (int i = 0; i< copyNum; i ++) {
			if (hasSpaceRow)
				rowForCombineCellList.add(new ArrayList<Integer[]>());
			
			for (int r = copyRowStrat + interval * i; 
					r <= copyRowEnd + interval * i && r < rowForCombineCellList.size(); 
					r ++) {
				
				List<Integer[]> newRangeCellList = new ArrayList<Integer[]>();
				rowForCombineCellList.add(newRangeCellList);
				
				List<Integer[]> rangeCellList = rowForCombineCellList.get(r);
				if (ObjectUtils.isEmpty(rangeCellList)) {
					continue ;
				}
				
				for (Integer[] rangeCell : rangeCellList) {
					/*
					 * rangeCell[0]:firstR 
					 * rangeCell[1]:lastR  
					 * rangeCell[2]:firstC  
					 * rangeCell[3]:lastC
					 */
					if (rangeCell.length < 4) {
						continue ;
					}
					
					// 复制单行
					if (copyRowStrat == copyRowEnd) {
						if (rangeCell[1] == copyRowEnd + interval * i) {
							Integer[] newRangeCell = new Integer[4];
							newRangeCellList.add(newRangeCell);
							
							newRangeCell[0] = rangeCell[0] + interval;
							newRangeCell[1] = rangeCell[1] + interval;
							newRangeCell[2] = rangeCell[2];
							newRangeCell[3] = rangeCell[3];
						}else {
							rangeCell[1] += interval;
						}
					} 
					// 复制多行
					else {
						if (rangeCell[0] == copyRowStrat && rangeCell[1] == copyRowEnd + interval * i) {
							rangeCell[1] += interval;
						} else {
							if (rangeCell[1] <= copyRowEnd + interval * i) {
								Integer[] newRangeCell = new Integer[4];
								newRangeCellList.add(newRangeCell);
								
								newRangeCell[0] = rangeCell[0] + interval;
								newRangeCell[1] = rangeCell[1] + interval;
								newRangeCell[2] = rangeCell[2];
								newRangeCell[3] = rangeCell[3];
							} else {
								rangeCell[1] += interval;
							}
						}
					}
				}
			}
		}
		
		if (ObjectUtils.isEmpty(move)) {
			return ;
		}
		
		// 移动行数
		int moveNum = interval * copyNum;
		for (List<Integer[]> rangeCellList : move) {
			rowForCombineCellList.add(rangeCellList);
			if (ObjectUtils.isEmpty(rangeCellList)) {
				continue ;
			}
			
			for (Integer[] rangeCell : rangeCellList) {
				/*
				 * rangeCell[0]:firstR 
				 * rangeCell[1]:lastR  
				 * rangeCell[2]:firstC  
				 * rangeCell[3]:lastC
				 */
				if (rangeCell.length < 4) {
					continue ;
				}
				
				rangeCell[0] += moveNum;
				rangeCell[1] += moveNum;
			}
		}
		
		// 调整
		for (int r = 0; r < copyRowStrat; r ++) {
			List<Integer[]> rangeCellList = rowForCombineCellList.get(r);
			if (ObjectUtils.isEmpty(rangeCellList)) {
				continue ;
			}
			
			for (Integer[] rangeCell : rangeCellList) {
				/*
				 * rangeCell[0]:firstR 
				 * rangeCell[1]:lastR  
				 * rangeCell[2]:firstC  
				 * rangeCell[3]:lastC
				 */
				if (rangeCell.length < 4) {
					continue ;
				}
				
				if (copyRowStrat == copyRowEnd) {
					if (rangeCell[0] < copyRowStrat && rangeCell[1] >= copyRowStrat) {
						rangeCell[1] += moveNum;
					}
				} else {
					if (rangeCell[1] > copyRowStrat) {
						rangeCell[1] += moveNum;
					}
				}
			}
		}
	}
	
	/**
	 * 合并单元格
	 * @param sheet
	 * @param changeRowStart
	 */
	private void changeCombineCell(Sheet sheet) {
		// 拆分所有原有合并单元格
		while (sheet.getNumMergedRegions() > 0) {
			sheet.removeMergedRegion(0) ;
		}
		
		// 合并单元格
		for (int r = 0; r < rowForCombineCellList.size(); r ++) {
			List<Integer[]> rangeCellList = rowForCombineCellList.get(r);
			if (ObjectUtils.isEmpty(rangeCellList)) {
				continue ;
			}
			
			for (Integer[] rangeCell : rangeCellList) {
				if (rangeCell.length < 4) {
					continue ;
				}
				
				sheet.addMergedRegion(new CellRangeAddress(rangeCell[0], rangeCell[1], rangeCell[2], rangeCell[3]));
			}
		}
	}
	
	/**
     * 为Excel打上水印工具函数
     * 请自行确保参数值，以保证水印图片之间不会覆盖。
     * 在计算水印的位置的时候，并没有考虑到单元格合并的情况，请注意
     * @param wb       Excel Workbook
     * @param sheet    需要打水印的Excel
     * @param waterRemarkName  水印地址，classPath，目前只支持png格式的图片，
     *                         因为非png格式的图片打到Excel上后可能会有图片变红的问题，且不容易做出透明效果。
     *                         同时请注意传入的地址格式，应该为类似："\\excelTemplate\\test.png"
     * @param startXCol  水印起始列
     * @param startYRow  水印起始行
     * @param betweenXCol 水印横向之间间隔多少列
     * @param betweenYRow 水印纵向之间间隔多少行
     * @param XCount 横向共有水印多少个
     * @param YCount 纵向共有水印多少个
     * @param waterRemarkWidth 水印图片宽度为多少列
     * @param waterRemarkHeight 水印图片高度为多少行
     * @throws IOException 
     */
    public void putWaterRemarkToExcel(Workbook wb, Sheet sheet, 
    		int startXCol, int startYRow, int betweenXCol, int betweenYRow, int XCount, int YCount,
            int waterRemarkWidth, int waterRemarkHeight) throws IOException {
    	if (waterRemarkName == null)
    		return ;
    	
    	//校验传入的水印图片格式
        if(!waterRemarkName.toLowerCase().endsWith("png")){
            throw new RuntimeException("向Excel上面打印水印，目前支持png格式的图片。");
        }
    	
    	ByteArrayOutputStream source = new ByteArrayOutputStream();
		
		try {
			// 从FTP服务器读取模板文件
			ftpService.retrieveFile("Template", waterRemarkName, source);
		} catch (Exception e) {
			e.printStackTrace();
			
			return ;
		}
		
        //加载图片
        InputStream imageIn = new ByteArrayInputStream(source.toByteArray());
        if(null == imageIn || imageIn.available() < 1){
            throw new RuntimeException("向Excel上面打印水印，读取水印图片失败。");
        }
        
        BufferedImage bufferImg = ImageIO.read(imageIn);
        if(null == bufferImg) {
            throw new RuntimeException("向Excel上面打印水印，读取水印图片失败。");
        }
        
        ByteArrayOutputStream byteArrayOut = new ByteArrayOutputStream();
        ImageIO.write(bufferImg, "png", byteArrayOut);
        
        //开始打水印
        Drawing drawing = sheet.createDrawingPatriarch();
        
        //按照共需打印多少行水印进行循环
        for(int yCount = 0; yCount < YCount; yCount ++){
            //按照每行需要打印多少个水印进行循环
            for(int xCount = 0; xCount < XCount; xCount ++){
                //创建水印图片位置
                int xIndexInteger = startXCol + (xCount * waterRemarkWidth) + (xCount * betweenXCol);
                int yIndexInteger = startYRow + (yCount * waterRemarkHeight) + (yCount * betweenYRow);
                
                /*
                 * 参数定义：
                 * 第一个参数是（x轴的开始节点）；
                 * 第二个参数是（是y轴的开始节点）；
                 * 第三个参数是（是x轴的结束节点）；
                 * 第四个参数是（是y轴的结束节点）；
                 * 第五个参数是（是从Excel的第几列开始插入图片，从0开始计数）；
                 * 第六个参数是（是从excel的第几行开始插入图片，从0开始计数）；
                 * 第七个参数是（图片宽度，共多少列）；
                 * 第8个参数是（图片高度，共多少行）；
                 */
                ClientAnchor anchor = drawing.createAnchor(0, 0, Short.MAX_VALUE, Integer.MAX_VALUE, xIndexInteger, yIndexInteger, waterRemarkWidth, waterRemarkHeight);
                
                Picture pic = drawing.createPicture(anchor, wb.addPicture(byteArrayOut.toByteArray(), Workbook.PICTURE_TYPE_PNG));
                pic.resize();
            }
        }
    }
	
	/**
	 * 当前Cell所在CellRangeAddress
	 * @param cell
	 * @param combineCellList
	 * @return
	 */
	private CellRangeAddress getCellRangeAddress(Sheet sheet, int row, int column) {// 获得一个 sheet 中合并单元格的数量
		int sheetmergerCount = sheet.getNumMergedRegions();
		if (sheetmergerCount == 0)
			return null;
		
		int firstC = 0;
		int lastC = 0;
		int firstR = 0;
		int lastR = 0;
		
		// 遍历合并单元格
		for (int i = 0; i < sheetmergerCount; i++) {
			// 获得合并单元格加入list中
			CellRangeAddress cra = sheet.getMergedRegion(i);
			
			firstC = cra.getFirstColumn();
			lastC = cra.getLastColumn();
			firstR = cra.getFirstRow();
			lastR = cra.getLastRow();

			if (row <= lastC && row >= firstC) {
				if (column <= lastR && column >= firstR) {
					return cra;
				}
			}
		}

		return null;
	}
}
