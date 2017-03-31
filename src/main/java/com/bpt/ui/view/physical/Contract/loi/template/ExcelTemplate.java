package com.bpt.ui.view.physical.Contract.loi.template;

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

import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpHelper;
import com.bpt.util.FileUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ExcelTemplate implements Template {

	private Map<String, Object> map;
	private String templateName;
	@Autowired
	private ApplicationContext context;

	public void initData(Map<String, Object> map, String templateName) {
		this.map = map;
		this.templateName = templateName;
	}

	@Override
	public InputStream getStream() {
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
			
			List<Cell> blockStartCellList = new ArrayList<Cell>();
			List<Cell> blockEndCellList = new ArrayList<Cell>();
			List<List<Map<String, String>>> list = new ArrayList<List<Map<String, String>>>();
			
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
					
					boolean mark = false;
					
					Matcher matcherStrat = Pattern.compile("#iterator_start#[a-zA-Z0-9_]+#").matcher(value);
					int count = 0;
					while (matcherStrat.find()) {
						if (count == 0) {
							listMapName = matcherStrat.group().split("#")[2];
							mark = true;
						}
						else 
							break;
						
						count ++;
					}
					
					if (!isBlock && mark) {
						isBlock = true;
						
						value = matcherStrat.replaceAll("");
						cell.setCellValue(value);
						
						listMap = (List<Map<String, String>>) map.get(listMapName);
						blockStartCell = cell;
						
						mark = false;
					}
					
					Matcher matcherEnd = Pattern.compile("#iterator_end#" + listMapName + "#").matcher(value);
					count = 0;
					while (matcherEnd.find()) {
						if (count == 0) {
							mark = true;
						}
						else 
							break;
						
						count ++;
					}
					
					if (isBlock && mark) {
						isBlock = false;
						
						Matcher matcher = Pattern.compile("#iterator_end#[a-zA-Z0-9_]+#").matcher(value);
						value = matcher.replaceAll("");
						cell.setCellValue(value);
						
						blockEndCell = cell;
						
						listMapName = "";
						mark = false;
						
						if (blockStartCell != null && blockEndCell != null) {
							blockStartCellList.add(blockStartCell);
							blockEndCellList.add(blockEndCell);
							list.add(listMap);
							
							blockStartCell = null;
							blockEndCell = null;
						}
						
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
//					cell.setCellType(Cell.CELL_TYPE_STRING);
					if (isBlock) 
						continue;
					else 
						cell.setCellValue(replaceCell(value, tmp, mainMap));
				}
			}
			
			if (!ObjectUtils.isEmpty(blockStartCellList) 
					&& !ObjectUtils.isEmpty(blockEndCellList)
					&& blockStartCellList.size() == blockEndCellList.size()) {
				for (int i = 0; i < blockStartCellList.size(); i ++) {
					sheet = replaceBlock(book, sheet, blockStartCellList.get(i), blockEndCellList.get(i), list.get(i));
				}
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
		
		// 替换未知变量 a-zA-Z0-9_\\.\\s\\+\\-\\>\\<≥≤
		Matcher matcher = Pattern.compile("\\$\\{[^\\$\\{]+\\}").matcher(value);
		value = matcher.replaceAll("");
		
		return value;
	}


	private Sheet replaceBlock(Workbook book, Sheet sheet, Cell blockStartCell, Cell blockEndCell, List<Map<String, String>> listMap) {
		if (sheet == null 
				|| blockStartCell == null || blockEndCell == null) {
			return sheet;
		}
		
		Map<String, String> sourceMap = ObjectUtils.isEmpty(listMap) ? new HashMap<String, String>() : listMap.get(0);
		
		// 可用的第一行
		int stratRowNum = blockStartCell.getRowIndex();
		// 可用的最后一行
		int lastRowNum = blockEndCell.getRowIndex();
		
		if (!ObjectUtils.isEmpty(listMap) && listMap.size() > 1) {
			listMap.remove(0);
			
			// 获取合并单元格集合
			List<CellRangeAddress> combineCellList = getCombineCellList(sheet);
			
			int iteratorIndex = 2;
			int iteratorRowNum = blockEndCell.getRowIndex() + 1;
						
			for (Map<String, String> map : listMap) {
				
				// 复制同行,不必添加空行
				if(stratRowNum < lastRowNum) {
					// 空行
					sheet.shiftRows(iteratorRowNum, sheet.getLastRowNum(), 1);
					sheet.createRow(iteratorRowNum);
					iteratorRowNum ++;
				}
				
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
					
					// 存储合并单元格
					List<CellRangeAddress> cellRangeAddressList = new ArrayList<CellRangeAddress>();
					// 属于存储合并单元格的Cell
					List<Cell> cellList = new ArrayList<Cell>();
					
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
						Matcher matcher = Pattern.compile("\\$\\{[^\\$\\{]+\\}").matcher(value);
						while (matcher.find()) {
							tmp.put(matcher.group(), matcher.group().replaceAll("[\\$\\{\\}]", ""));
						}

						if (ObjectUtils.isEmpty(tmp)) {
							continue;
						}

						// 写入单元格内容
//						newCell.setCellType(Cell.CELL_TYPE_STRING);
						newCell.setCellValue(replaceCell(value, tmp, map));
						
						// 当前sourceCell所在CellRangeAddress
						CellRangeAddress cellRangeAddress = getCellRangeAddress(sourceCell, combineCellList);
						if (cellRangeAddress != null) {
							cellRangeAddressList.add(cellRangeAddress);
							cellList.add(newCell);
						}
							
					}// for (int c = firstDataNum; c < lastDataNum; c++)
					
					// 复制单元格合并
					if (!ObjectUtils.isEmpty(cellRangeAddressList) && !ObjectUtils.isEmpty(cellList)
							&& cellRangeAddressList.size() == cellList.size()) {
						int firstC = 0;
						int lastC = 0;
						int firstR = 0;
						int lastR = 0;
						
						int index = 0;
						for (CellRangeAddress cra : cellRangeAddressList) {
							Cell cell = cellList.get(index);
							
							firstC = cra.getFirstColumn();
							lastC = cra.getLastColumn();
							
							firstR = cell.getRowIndex();
							lastR = cell.getRowIndex() + (cra.getLastRow() - cra.getFirstRow());
							
							sheet.addMergedRegion(new CellRangeAddress(firstR, lastR, firstC, lastC));
							
							index ++;
						}
					}
					
				} // for (int r = stratRowNum; r <= lastRowNum; r++)
				
				iteratorIndex ++;
			} // end for (Map<String, String> map : listMap)
		}
		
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
				Matcher matcher = Pattern.compile("\\$\\{[^\\$\\{]+\\}").matcher(value);
				while (matcher.find()) {
					tmp.put(matcher.group(), matcher.group().replaceAll("[\\$\\{\\}]", ""));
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
	
	/**
	 * 合并单元格集合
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
	 * 当前Cell所在CellRangeAddress
	 * @param cell
	 * @param combineCellList
	 * @return
	 */
	private CellRangeAddress getCellRangeAddress(Cell cell, List<CellRangeAddress> combineCellList) {
		if (ObjectUtils.isEmpty(combineCellList))
			return null;
		
		int firstC = 0;
		int lastC = 0;
		int firstR = 0;
		int lastR = 0;

		for (CellRangeAddress cra : combineCellList) {
			// 获得合并单元格的起始行, 结束行, 起始列, 结束列
			firstC = cra.getFirstColumn();
			lastC = cra.getLastColumn();
			firstR = cra.getFirstRow();
			lastR = cra.getLastRow();

			if (cell.getColumnIndex() <= lastC && cell.getColumnIndex() >= firstC) {
				if (cell.getRowIndex() <= lastR && cell.getRowIndex() >= firstR) {
					return cra;
				}
			}
		}
		
		return null;
	}
}
