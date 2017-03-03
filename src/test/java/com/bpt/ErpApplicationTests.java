package com.bpt;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest
public class ErpApplicationTests {

	@Test
	public void contextLoads() {

	}

	/*public static void main(String[] args) throws Exception {
		Map<String, Object> map = buildData();
		String sourceFileName = "C:\\Users\\dell9010\\Desktop\\Contract.docx";
		String targetFileName = "C:\\Users\\dell9010\\Desktop\\Contract2.docx";

		InputStream soruce = new FileInputStream(new File(sourceFileName));
		OutputStream target = new FileOutputStream(new File(targetFileName));
		fillDoc(soruce, target, map);
	}*/

	private static Map<String, Object> buildData() {
		Map<String, Object> contractMap = new HashMap<>();

		Map<String, String> contractMain = new HashMap<>();
		contractMap.put("contractMain", contractMain);
		contractMain.put("${ContractNo}", "C201702220001");
		contractMain.put("${Role}", "Buyer");
		contractMain.put("${CounterParty}", "RGL");
		contractMain.put("${Operator}", "SongYong");

		List<Map<String, String>> commodityList = new ArrayList<>();
		contractMap.put("commodityList", commodityList);

		Map<String, String> commodityA = new HashMap<>();
		commodityA.put("${ResourceNo}", "R201702220001");
		commodityA.put("${Commodity}", "PBF");
		commodityA.put("${Quantity}", "3000");
		commodityList.add(commodityA);

		Map<String, String> commodityB = new HashMap<>();
		commodityB.put("${ResourceNo}", "R201702220002");
		commodityB.put("${Commodity}", "LWG");
		commodityB.put("${Quantity}", "2500");
		commodityList.add(commodityB);

		return contractMap;
	}

	@SuppressWarnings("unchecked")
	public static void fillDoc(InputStream soruce, OutputStream target, Map<String, Object> map) throws IOException {
		// 通过流来创建文件，扩展型高些
		@SuppressWarnings("resource")
		XWPFDocument doc = new XWPFDocument(soruce);
		// 获取文件中表格的迭代器
		Iterator<XWPFTable> tables = doc.getTablesIterator();
		int i = 0;
		while (tables.hasNext()) {
			XWPFTable table = tables.next();
			if (i == 0) {
				fillTabel(table, (Map<String, String>) map.get("contractMain"));
			} else if (i == 1) {
				fillTable(table, 1, (List<Map<String, String>>) map.get("commodityList"));
			}
			i++;
		}
		// 将处理过的文档写入到输出流中
		doc.write(target);
	}

	private static void fillTabel(XWPFTable table, Map<String, String> obj) {
		List<XWPFTableRow> rows = table.getRows();
		for (XWPFTableRow row : rows) {
			List<XWPFTableCell> cells = row.getTableCells();
			for (XWPFTableCell cell : cells) {
				String key = cell.getText();
				String value = obj.get(key);
				// cell.setText(value);
				if (value != null)
					readParagraph(cell, value);
			}
		}
	}

	private static void readParagraph(XWPFTableCell cell, String value) {
		List<XWPFParagraph> paragraphs = cell.getParagraphs();
		for (XWPFParagraph paragraph : paragraphs) {
			List<XWPFRun> runs = paragraph.getRuns();
			for (XWPFRun run : runs) {
				run.setText(value, 0);
			}
		}
	}

	// 根据行模板及数据对象生成新的行
	private static void fillTable(XWPFTable table, int templateIndex, List<Map<String, String>> objs) {
		if (table == null || objs == null || objs.size() == 0)
			return;
		// 获取模版行
		XWPFTableRow rowTemplate = table.getRow(templateIndex);
		List<XWPFTableCell> cells = rowTemplate.getTableCells();
		// 新生成的行在模版行下面
		int pos = templateIndex;
		for (Map<String, String> obj : objs) {
			// 一个对象生个一行
			XWPFTableRow row = table.insertNewTableRow(++pos);
			// 根据模版行中的参数来设置数值
			for (XWPFTableCell cell : cells) {
				// 获取cell中的变量
				String key = cell.getText();
				// 根据变量到obj中取出对应的值
				String value = obj.get(key);
				// 生成一个cell
				XWPFTableCell tempCell = row.createCell();
				// 将值填入到新生成的cell中
				tempCell.setText(value);
			}
		}
		table.removeRow(templateIndex);
	}

}
