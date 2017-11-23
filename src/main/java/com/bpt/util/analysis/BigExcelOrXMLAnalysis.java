package com.bpt.util.analysis;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.xssf.eventusermodel.XSSFReader;
import org.apache.poi.xssf.eventusermodel.XSSFReader.SheetIterator;
import org.apache.poi.xssf.model.SharedStringsTable;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;
import org.xml.sax.helpers.XMLReaderFactory;

import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;

public class BigExcelOrXMLAnalysis extends DefaultHandler {
	
	private final static Logger logger = LoggerFactory.getLogger(BigExcelOrXMLAnalysis.class);
	
	private List<List<String>> list = new ArrayList<>();

	public List<List<String>> getList() {
		return list;
	}
	
	/**
	 * 解析一个sheet
	 * 
	 * @param filename
	 * @param sheetId
	 * @throws Exception
	 */
	public void processOneSheet(String filename, int sheetId) throws Exception {
		logger.info("BigExcelOrXMLAnalysis.processOneSheet("+ filename +", "+sheetId+")...start");
		
		OPCPackage pkg = OPCPackage.open(filename);
		XSSFReader r = new XSSFReader(pkg);
		SharedStringsTable sst = r.getSharedStringsTable(); // 打开文件获取文件句柄

		XMLReader parser = fetchSheetParser(sst);
		
		InputStream sheet = r.getSheet("rId"+sheetId); 
		
		InputSource sheetSource = new InputSource(sheet);
		parser.parse(sheetSource);
		sheet.close();
		pkg.close();
		logger.info("BigExcelOrXMLAnalysis.processOneSheet("+ filename +", "+sheetId+")...end");
	}

	/**
	 * 解析一个sheet
	 * 
	 * @param filename
	 * @param sheetName
	 * @throws Exception
	 */
	public void processOneSheet(String filename, String sheetName) throws Exception {
		logger.info("BigExcelOrXMLAnalysis.processOneSheet("+ filename +", "+sheetName+")...start");
		
		OPCPackage pkg = OPCPackage.open(filename);
		XSSFReader r = new XSSFReader(pkg);
		SharedStringsTable sst = r.getSharedStringsTable(); // 打开文件获取文件句柄

		XMLReader parser = fetchSheetParser(sst);

		XSSFReader.SheetIterator sheets = (SheetIterator) r.getSheetsData();
		while (sheets.hasNext()) {
			InputStream sheet = sheets.next();
			if (StringUtils.equals(sheets.getSheetName(), sheetName)) {
				InputSource sheetSource = new InputSource(sheet);
				parser.parse(sheetSource);
				sheet.close();
			}
		}
		pkg.close();
		logger.info("BigExcelOrXMLAnalysis.processOneSheet("+ filename +", "+sheetName+")...end");
	}

	/**
	 * 解析一个sheet
	 * 
	 * @param byteArrayOutputStream
	 * @param sheetName
	 * @throws Exception
	 */
	public void processOneSheet(ByteArrayOutputStream source, String sheetName) throws Exception {
		logger.info("BigExcelOrXMLAnalysis.processOneSheet(ByteArrayOutputStream, "+sheetName+")...start");
		
		OPCPackage pkg = OPCPackage.create(source);
		XSSFReader r = new XSSFReader(pkg);
		SharedStringsTable sst = r.getSharedStringsTable(); // 打开文件获取文件句柄

		XMLReader parser = fetchSheetParser(sst);

		XSSFReader.SheetIterator sheets = (SheetIterator) r.getSheetsData();
		while (sheets.hasNext()) {
			InputStream sheet = sheets.next();
			if (StringUtils.equals(sheets.getSheetName(), sheetName)) {
				InputSource sheetSource = new InputSource(sheet);
				parser.parse(sheetSource);
				sheet.close();
			}
		}
		pkg.close();
		logger.info("BigExcelOrXMLAnalysis.processOneSheet(ByteArrayOutputStream, "+sheetName+")...end");
	}

	/**
	 * 解析多个sheet
	 * 
	 * @param filename
	 * @throws Exception
	 */
	public void processAllSheets(String filename) throws Exception {
		logger.info("BigExcelOrXMLAnalysis.processAllSheets("+filename+")...start");
		
		OPCPackage pkg = OPCPackage.open(filename);
		XSSFReader r = new XSSFReader(pkg);
		SharedStringsTable sst = r.getSharedStringsTable();

		XMLReader parser = fetchSheetParser(sst);

		XSSFReader.SheetIterator sheets = (SheetIterator) r.getSheetsData();
		while (sheets.hasNext()) {
			InputStream sheet = sheets.next();
			InputSource sheetSource = new InputSource(sheet);
			parser.parse(sheetSource);
			sheet.close();
		}
		pkg.close();
		logger.info("BigExcelOrXMLAnalysis.processAllSheets("+filename+")...end");
	}

	public XMLReader fetchSheetParser(SharedStringsTable sst) throws SAXException {
		XMLReader parser = XMLReaderFactory.createXMLReader();
		// 自定义处理
		this.sst = sst;
		parser.setContentHandler(this);

		return parser;
	}

	// 共享字符串表
	private SharedStringsTable sst;
	// 上一次的内容
	private String lastContents;
	private boolean nextIsString;

	private int sheetIndex = -1;
	private List<String> rowlist = new ArrayList<String>();
	// 当前行
	private int curRow = 0;
	// 当前列
	private int curCol = 0;
	private boolean cellFlag;
	// 日期标志
	private boolean dateFlag;
	// 数字标志
	private boolean numberFlag;

	private boolean isTElement;

	private AtomicInteger counter = new AtomicInteger(0);

	public void exist() {
		if (counter.get() == 10) {
			System.exit(0);
		}
	}

	/**
	 * See org.xml.sax.helpers.DefaultHandler javadocs 将excel作为xml来处理 ,类似如下格式
	 * <row> <cell/> <cell/> <cell/> <cell/> </row>
	 * 
	 */

	/**
	 * 处理<cell>
	 */
	public void startElement(String uri, String localName, String name, Attributes attributes) throws SAXException {

		// c => 单元格
		if ("c".equals(name)) {
			// 如果下一个元素是 SST的索引，则将nextIsString标记为true
			String cellType = attributes.getValue("t");
			if (StringUtils.equals(cellType, "s")) {
				nextIsString = true;
			} else {
				nextIsString = false;
			}
			// 日期格式
			String cellDateType = attributes.getValue("s");
			if ("1".equals(cellDateType)) {
				dateFlag = true;
			} else {
				dateFlag = false;
			}
			String cellNumberType = attributes.getValue("s");
			if ("2".equals(cellNumberType)) {
				numberFlag = true;
			} else {
				numberFlag = false;
			}
			
			cellFlag = true;
		} else {
			cellFlag = false;
		}
		
		// 当元素为t时
		if ("t".equals(name)) {
			isTElement = true;
		} else {
			isTElement = false;
		}

		// 置空
		lastContents = "";
	}

	/**
	 * 处理结尾的 </cell>
	 */
	public void endElement(String uri, String localName, String name) throws SAXException {
		// 根据SST的索引值的到单元格的真正要存储的字符串
		// 这时characters()方法可能会被调用多次
		if (nextIsString) {
			try {
				int idx = Integer.parseInt(lastContents);
				// 获取单元格数据
				lastContents = new XSSFRichTextString(sst.getEntryAt(idx)).toString();
			} catch (Exception e) {
				e.printStackTrace();
				
				nextIsString = false;
				cellFlag = false;
			}

			nextIsString = false;
		}

		// t元素也包含字符串
		if (isTElement) {
			String value = lastContents.trim();
			rowlist.add(curCol, value);
			curCol++;
			isTElement = false;
			// v => 单元格的值，如果单元格是字符串则v标签的值为该字符串在SST中的索引
			// 将单元格内容加入rowlist中，在这之前先去掉字符串前后的空白符
		} else if ("v".equals(name)) {
			String value = lastContents.trim();

			// 日期格式处理
			if (dateFlag) {
				Date date = HSSFDateUtil.getJavaDate(Double.valueOf(value));
				value = formateDateToString(date);

				dateFlag = false;
			}
			// 数字类型处理
			if (numberFlag) {
				BigDecimal num = NumberUtils.toBigDecimal(value).setScale(3, BigDecimal.ROUND_HALF_UP);
				value = num.toString();

				numberFlag = false;
			}

			rowlist.add(curCol, value);
			curCol++;
		} else if (cellFlag && StringUtils.isTrimEmpty(lastContents)) {
			rowlist.add(curCol, null);
			curCol++;
		} else if (name.equals("row")) {
			// 如果标签名称为 row ，这说明已到行尾，调用 optRows() 方法
			List<String> tmp = new ArrayList<>();
			tmp.addAll(rowlist);

			list.add(curRow, tmp);
			curRow++;

			rowlist.clear();
			curCol = 0;
		}
		
		cellFlag = false;
	}

	public void characters(char[] ch, int start, int length) throws SAXException {
		lastContents += new String(ch, start, length);
	}

	private String formateDateToString(Date date) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");// 格式化日期
		return sdf.format(date);
	}
}