package com.bpt.ui.view.physical.Contract.loi.template;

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
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class WordStreamSourceImp implements WordStreamSource {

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
	
	public void fillDoc(InputStream soruce, OutputStream target, Map<String, Object> map) throws IOException {
		// 通过流来创建文件，扩展型高些
		XWPFDocument doc = new XWPFDocument(soruce);
		// 获取文件中表格的迭代器
		Iterator<XWPFTable> tables = doc.getTablesIterator();
		int i = 0;
		while (tables.hasNext()) {
			XWPFTable table = tables.next();
			if (i == 0) {
				fillTabel(doc, table, map);
			}
			i++;
		}
		
		fillParagraph(doc, doc.getParagraphs(), map);
		
		// 将处理过的文档写入到输出流中
		doc.write(target);
	}
	
	private void fillTabel(XWPFDocument doc, XWPFTable table, Map<String, Object> obj) {
		List<XWPFTableRow> rows = table.getRows();
		for (XWPFTableRow row : rows) {
			List<XWPFTableCell> cells = row.getTableCells();
			for (XWPFTableCell cell : cells) {
				// String key = cell.getText();
				// System.out.println("cell :" + key);
				fillParagraph(doc, cell.getParagraphs(), obj);
			}
		}
	}

	@SuppressWarnings("unchecked")
	private void fillParagraph(XWPFDocument doc, List<XWPFParagraph> paragraphs, Map<String, Object> obj) {
		for (XWPFParagraph paragraph : paragraphs) {
			boolean mrk = false;
			XWPFRun styleR = null;
			List<String> list = null;
			
			List<XWPFRun> runs = paragraph.getRuns();
			for (XWPFRun run : runs) {
				String key = run.text();
				// System.out.println("key:" + key);
				Object value = obj.get(key);
				if (value != null) {
					if (value instanceof String) {
						run.setText((String) value, 0);
					} else if (value instanceof List) {
						if (!ObjectUtils.isEmpty(value)) {
							mrk = true;
							styleR = run;
							list = (List<String>) value;
						} else {
							run.setText("", 0);
						}
					}
				}
			}
			
			if (mrk) {
				for (int i = 0; i < list.size(); i ++) {
					if (i == 0) {
						styleR.setText(list.get(i));
						continue ;
					}
					
					XWPFParagraph newP =  doc.createParagraph();
					paragraphs.add(newP);
					
					if (StringUtils.isTrimEmpty(list.get(i))) 
						continue;
					
					newP.setAlignment(paragraph.getAlignment());
					
					XWPFRun newR = newP.createRun();
					newR.setText(list.get(i));
					
					newR.setFontFamily(styleR.getFontFamily());
					newR.setFontSize(styleR.getFontSize());
				}
				
				mrk = false;
				styleR = null;
				list = null;
			}
		}
	}
}
