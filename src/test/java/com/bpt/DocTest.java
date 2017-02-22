package com.bpt;

import java.io.File;
import java.io.FileOutputStream;
import java.math.BigInteger;
import java.util.Iterator;
import java.util.List;

import org.apache.poi.POIXMLDocument;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTBookmark;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTMarkupRange;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTP;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTbl;

public class DocTest {

	public static void main(String[] args) throws Exception {

		String path = "C:\\Users\\dell9010\\Desktop\\Contract2.docx";
		OPCPackage pack = POIXMLDocument.openPackage(path);

		XWPFDocument doc = new XWPFDocument(pack);

		// Iterator<XWPFParagraph> iterator = doc.getParagraphsIterator();
		// int i = 0;
		// while (iterator.hasNext()) {
		// XWPFParagraph para = iterator.next();
		// CTP ct = para.getCTP();
		//
		//
		//
		// BigInteger markId = new BigInteger(String.valueOf(++i));
		//
		// CTBookmark bookStart = ct.addNewBookmarkStart();
		// bookStart.setName("mk:" + markId);
		// bookStart.setId(markId);
		//
		// //markId = new BigInteger(String.valueOf(++i));
		// CTMarkupRange bookEnd = ct.addNewBookmarkEnd();
		// bookEnd.setId(markId);
		//
		// for (CTBookmark bm : ct.getBookmarkStartList()) {
		// System.out.println("bm>>>" + bm.getName());
		// }
		// }
		// doc.write(new FileOutputStream(new
		// File("C:\\Users\\dell9010\\Desktop\\Contract2.docx")));

		//
		Iterator<XWPFTable> tabs = doc.getTablesIterator();
		while (tabs.hasNext()) {
			XWPFTable table = tabs.next();
			CTTbl ct = table.getCTTbl();

//			BigInteger markId = new BigInteger(String.valueOf(5));
//
//			CTBookmark bookStart = ct.addNewBookmarkStart();
//			bookStart.setName("table:" + markId);
//			bookStart.setId(markId);
//
//			CTMarkupRange bookEnd = ct.addNewBookmarkEnd();
//			bookEnd.setId(markId);

			System.out.println(ct.getBookmarkStartList().get(0).getName());

		}
		//doc.write(new FileOutputStream(new File("C:\\Users\\dell9010\\Desktop\\Contract2.docx")));
		// doc.close();
		/*
		 * // 段落 Iterator<XWPFParagraph> iterator = doc.getParagraphsIterator();
		 * 
		 * while (iterator.hasNext()) {
		 * System.out.println("XWPFParagraph>>>>>>>>"); XWPFParagraph para =
		 * iterator.next(); List<XWPFRun> runs = para.getRuns(); for (XWPFRun
		 * run : runs) { System.out.println("run>>>>>>>>");
		 * System.out.println(run.toString());
		 * 
		 * System.out.println("run<<<<<<<"); }
		 * 
		 * System.out.println("XWPFParagraph<<<<<<<<"); }
		 */

		/*
		 * Iterator<XWPFTable> iterator2 = doc.getTablesIterator(); XWPFTable
		 * table; List<XWPFTableRow> rows; List<XWPFTableCell> cells;
		 * List<XWPFParagraph> paras; while (iterator2.hasNext()) { table =
		 * iterator2.next(); table.getPart().getPackagePart();
		 * 
		 * System.out.println(table.getCTTbl().getBookmarkStartList().size()+"/"
		 * +table.getCTTbl().getBookmarkEndList().size());
		 * System.out.println(table.getCTTbl().getBookmarkStartArray().length);
		 * }
		 */
		// if(table.getCTTbl().getBookmarkEndList().size()>0){
		// CTMarkupRange bm = table.getCTTbl().getBookmarkEndList().get(0);
		// System.out.println(bm.getDomNode().getNodeName());
		// }
		//

		// System.out.println(table.getCTTbl().getBookmarkEndList().size());
		// if(table.getCTTbl().getBookmarkEndList().size()>0)
		// System.out.println(table.getCTTbl().getBookmarkEndList().get(0).toString());
		// List<CTBookmark> bms= table.getCTTbl().getBookmarkStartList();
		// System.out.println(bms.size());
		// for(CTBookmark bm: bms)
		// System.out.println(bm.getName());
		/*
		 * rows = table.getRows(); for (XWPFTableRow row : rows) { cells =
		 * row.getTableCells(); for (XWPFTableCell cell : cells) { paras =
		 * cell.getParagraphs(); System.out.println(cell.getText());
		 * if(cell.getText().equals("${ResourceNo}")){ System.out.println("ok");
		 * cell.setText("teststsetst"); System.out.println(cell.getText()); } //
		 * System.out.println("ces<<<<<<<<"); // for (XWPFParagraph para :
		 * paras) { // List<XWPFRun> runs = para.getRuns(); // for (XWPFRun run
		 * : runs) { // System.out.println("run>>>>>>>>"); //
		 * System.out.println(run.toString()); // //
		 * System.out.println("run<<<<<<<"); // } // //
		 * System.out.println("ces<<<<<<<<"); // } } }
		 */

	}

}
