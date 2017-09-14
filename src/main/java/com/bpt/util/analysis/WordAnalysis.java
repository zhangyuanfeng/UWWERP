package com.bpt.util.analysis;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.usermodel.Paragraph;
import org.apache.poi.hwpf.usermodel.Range;
import org.apache.poi.hwpf.usermodel.Table;
import org.apache.poi.hwpf.usermodel.TableCell;
import org.apache.poi.hwpf.usermodel.TableIterator;
import org.apache.poi.hwpf.usermodel.TableRow;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bpt.util.ERPException;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;

public class WordAnalysis {
	
	private final static Logger logger = LoggerFactory.getLogger(WordAnalysis.class);
	
	private List<String> list = new ArrayList<>();
	private List<List<String>> columnList = new ArrayList<>();

	
	public List<String> getList() {
		return list;
	}

	public List<List<String>> getColumnList() {
		return columnList;
	}

	public void process(File word) throws Exception {
		if (!word.exists() || !word.isFile())
			return ;
		
		logger.info("WordAnalysis.process("+ word.getAbsolutePath() +")...start");
		
		try {
			if (word.getName().toLowerCase().endsWith(".docx"))
				readDOCX(word);
			else if (word.getName().toLowerCase().endsWith(".doc"))
				readDOC(word);
			else if (word.getName().toLowerCase().endsWith(".txt"))
				readTXT(word);
			else
				throw new ERPException(word.getAbsolutePath() + " 非Word文件.");
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		logger.info("WordAnalysis.process("+ word.getAbsolutePath() +")...end");
	}
	
	private void readDOCX(File word) throws Exception{
		FileInputStream fis = null;
		XWPFDocument doc = null;
		try {
            fis = new FileInputStream(word);
            doc = new XWPFDocument(fis);
            
            // 获取文件中表格的迭代器
            Iterator<XWPFTable> tables = doc.getTablesIterator();
            while (tables.hasNext()) {
                XWPFTable table = tables.next();
                readTabel(table);
            }
            
            readParagraph(doc.getParagraphs());

            doc.close();
            fis.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
        	if (doc != null) {
        		doc.close();
			}
			if (fis != null) {
				fis.close();
			}
		}
	}
	
	private void readTabel(XWPFTable table) {
		List<XWPFTableRow> rows = table.getRows();
		
		XWPFTableRow top = table.getRow(0);
		int col = top.getTableCells().size();
		
        for (XWPFTableRow row : rows) {
            List<XWPFTableCell> cells = row.getTableCells();
            if (col == 1) {
            	list.add(readCell(cells.get(0).getParagraphs()));
            } else {
            	List<String> column = new ArrayList<>();
            	columnList.add(column);
            	
            	for (XWPFTableCell cell : cells) {
            		column.add(readCell(cell.getParagraphs()));
                }
            }
        }
	}
	
	private String readCell(List<XWPFParagraph> paragraphs) {
		StringBuffer text = new StringBuffer();
		
		for (XWPFParagraph paragraph : paragraphs) {
            List<XWPFRun> runs = paragraph.getRuns();
            for (XWPFRun run : runs) {
            	text.append(run.text());
            }
        }
		
		return text.toString().trim();
	}
	
	private void readParagraph(List<XWPFParagraph> paragraphs) {
		for (XWPFParagraph paragraph : paragraphs) {
			StringBuffer text = new StringBuffer();
		
            List<XWPFRun> runs = paragraph.getRuns();
            for (XWPFRun run : runs) {
            	text.append(run.text());
            }
            
            list.add(text.toString().trim());
        }
	}
	
	private void readTXT(File word) throws Exception {
		BufferedReader reader = null;
		try {
			reader = new BufferedReader(new InputStreamReader(new FileInputStream(word), "GBK"));
			
			String line = null;
			 while((line = reader.readLine()) != null){
				 if (StringUtils.isTrimEmpty(line))
					 continue;
				 list.add(line);
			 }
			 reader.close();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if(reader!=null)
				reader.close();
		}
	}
	
	private void readDOC(File word) throws Exception {
		FileInputStream fis = null;
		HWPFDocument doc = null;
		try {
			fis = new FileInputStream(word);
			doc = new HWPFDocument(fis);
			Range range = doc.getRange();
			// 读表格
			this.readTable(range);
			// 读列表
			this.readList(range);
			// 删除range
			Range r = new Range(2, 5, doc);
			r.delete();// 在内存中进行删除，如果需要保存到文件中需要再把它写回文件

			doc.close();
			fis.close();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (doc != null) {
				doc.close();
			}
			if (fis != null) {
				fis.close();
			}
		}
	}
	
	/**
	 * 读表格 每一个回车符代表一个段落，所以对于表格而言，每一个单元格至少包含一个段落，每行结束都是一个段落。
	 * 
	 * @param range
	 */
	private void readTable(Range range) {
		// 遍历range范围内的table。
		TableIterator tableIter = new TableIterator(range);
		while (tableIter.hasNext()) {
			Table table = tableIter.next();
			int rowNum = table.numRows();
			for (int j = 0; j < rowNum; j++) {
				TableRow row = table.getRow(j);

				List<String> column = new ArrayList<>();
				columnList.add(column);

				int cellNum = row.numCells();
				for (int k = 0; k < cellNum; k++) {
					TableCell cell = row.getCell(k);

					column.add(cell.text().trim());
				}
			}
		}
	}

	/**
	 * 读列表
	 * 
	 * @param range
	 */
	private void readList(Range range) {
		int num = range.numParagraphs();
		for (int i = 0; i < num; i++) {
			Paragraph para = range.getParagraph(i);
			list.add(para.text());
		}
	}
}
