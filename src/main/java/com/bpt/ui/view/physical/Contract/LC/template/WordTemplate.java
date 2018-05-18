package com.bpt.ui.view.physical.Contract.LC.template;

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

import com.bpt.service.FtpService;
import com.bpt.util.NotificationUtil;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class WordTemplate implements Template {

	private Map<String, String> map;
	private String templateName;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private FtpService ftpService;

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
			ftpService.retrieveFile("Template", templateName, source);
			// 将文件与数据整合
			fillDoc(new ByteArrayInputStream(source.toByteArray()), target, map);
			return new ByteArrayInputStream(target.toByteArray());
		} catch (Exception e) {			
			NotificationUtil.error(e.getMessage());
			return null;
		}

		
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
				String value = obj.get(key);
				if (value != null)
					run.setText(value, 0);
			}
		}
	}
}
