package com.bpt.util.downloader;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpHelper;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class StreamSourceAsWordTemplateImpl implements StreamSourceAsWordTemplate {

	private Map<String, String> map;
	private String templateName;
	@Autowired
	private ApplicationContext context;

	public void initData(Map<String, String> map, String templateName) {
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
	
	public void fillDoc(InputStream soruce, OutputStream target, Map<String, String> map) throws IOException {
		// 通过流来创建文件，扩展型高些
		@SuppressWarnings("resource")
		XWPFDocument doc = new XWPFDocument(soruce);
		// 获取文件中表格的迭代器
		Iterator<XWPFTable> tables = doc.getTablesIterator();
		int i = 0;
		while (tables.hasNext()) {
			XWPFTable table = tables.next();
			if (i == 0) {
				fillTabel(table, map);
			}
			i++;
		}
		// 将处理过的文档写入到输出流中
		doc.write(target);
	}
	
	private void fillTabel(XWPFTable table, Map<String, String> obj) {
		List<XWPFTableRow> rows = table.getRows();
		for (XWPFTableRow row : rows) {
			List<XWPFTableCell> cells = row.getTableCells();
			for (XWPFTableCell cell : cells) {
				// String key = cell.getText();
				// System.out.println("cell :" + key);
				readParagraph(cell, obj);
			}
		}
	}

	private void readParagraph(XWPFTableCell cell, Map<String, String> obj) {
		List<XWPFParagraph> paragraphs = cell.getParagraphs();
		for (XWPFParagraph paragraph : paragraphs) {
			List<XWPFRun> runs = paragraph.getRuns();
			for (XWPFRun run : runs) {
				String key = run.text();
				// System.out.println("key:" + key);
				String value = obj.get(key);
				if (value != null)
					run.setText(value, 0);
			}
		}
	}
}
