package com.bpt.ui.view.physical.Contract.loi.template;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.apache.xmlbeans.XmlCursor;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTbl;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblWidth;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpHelper;
import com.bpt.util.ObjectUtils;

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
							List<String> list = (List<String>) value;
							run.setText("", 0);
							
							XWPFTable table = insertNewTable(doc, run, list.size(), 1);
							// 样式
							CTTblPr tablePr = getTableCTTblPr(table); 
							// 宽度
							tablePr.getTblW().setType(STTblWidth.DXA);
							tablePr.getTblW().setW(new BigInteger("9000"));
							// 无边框
							tablePr.unsetTblBorders();
							
							if (table != null) {
								for (int i = 0; i < list.size(); i ++) {
									XWPFTableRow row = table.getRow(i);
									XWPFTableCell cell = row.getCell(0);
									
									XWPFParagraph newP = cell.addParagraph();
									newP.getCTP().setPPr(paragraph.getCTP().getPPr());
									
									XWPFRun newR = newP.createRun();
									newR.setText(list.get(i), 0);
									
									newR.setFontFamily(run.getFontFamily());
									newR.setFontSize(run.getFontSize());
								}
							}
						} else {
							run.setText("", 0);
						}
					}
				}
			}
		}
	}
	
	/**
	 * 在某个段落起始处插入表格
	 * 
	 * @param run
	 * @param row
	 * @param col
	 * @return
	 */
	public XWPFTable insertNewTable(XWPFDocument doc, XWPFRun run, int row, int col) {
		XmlCursor cursor = ((XWPFParagraph) run.getParent()).getCTP().newCursor();
		if (isCursorInBody(cursor)) {
			String uri = CTTbl.type.getName().getNamespaceURI();
			String localPart = "tbl";
			cursor.beginElement(localPart, uri);
			cursor.toParent();

			CTTbl t = (CTTbl) cursor.getObject();
			
			XWPFTable newT = new XWPFTable(t, doc, row, col);
			XmlCursor tableCursor = t.newCursor();
			
			try {
				cursor.toCursor(tableCursor);
				cursor.toEndToken();
				return newT;
			} finally {
				tableCursor.dispose();
			}
		}
		
		return null;
	}

	private boolean isCursorInBody(XmlCursor cursor) {
		XmlCursor verify = cursor.newCursor();
		verify.toParent();
		try {
			return true;// (verify.getObject() == this.getDocument().getBody());
		} finally {
			verify.dispose();
		}
	}
	
    /** 
     * @Description: 得到Table的CTTblPr,不存在则新建 
     */  
    public CTTblPr getTableCTTblPr(XWPFTable table) {  
        CTTbl ttbl = table.getCTTbl();  
        CTTblPr tblPr = ttbl.getTblPr() == null ? ttbl.addNewTblPr() : ttbl  
                .getTblPr();  
        return tblPr;  
    }
}
