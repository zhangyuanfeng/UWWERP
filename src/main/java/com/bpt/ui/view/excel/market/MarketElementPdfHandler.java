package com.bpt.ui.view.excel.market;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.entity.MarketElementTmp;
import com.bpt.entity.PriceIndex;
import com.bpt.service.PriceIndexService;

@Component
//@Scope("prototype")
public class MarketElementPdfHandler {

	@Autowired
	private PriceIndexService priceComponentService;

	// 文件中特定字符串，以此来区分不同日报文件
	// Metal
	private static final String METAL_BULLETIN_IRON_ORE_INDICES_DAILY_MARKET_REPORT = "FASTMARKETS";
	// SBB
	private static final String SBB_STEEL_MARKETS_DAILY = "SBB STEEL MARKETS DAILY";
	// Fixture
	private static final String BALTIC_EXCHANGE_DAILY_FIXTURE_REPORT = "BALTIC EXCHANGE DAILY FIXTURE REPORT";
	// BCI
	private static final String BALTIC_EXCHANGE_CAPESIZE_INDEX = "BALTIC CAPESIZE INDEX";
	// Cape 4TC
	private static final String BALTIC_EXCHANGE_CAPESIZE_4TC_AVERAGE = "4TC AVERAGE";
	// BEP
	private static final String BALTIC_EXCHANGE_PANAMAX_ASIA = "BALTIC EXCHANGE PANAMAX - AS IA (BEP AS IA)";
	// BPI
	private static final String BALTIC_EXCHANGE_PANAMAX_INDEX_AND_ROUTE_REPORTS = "BALTIC PANAMAX INDEX";
	// BSI
	private static final String BALTIC_EXCHANGE_SUPRAMAX_INDEX_AND_ROUTE_REPORTS = "BALTIC SUPRAMAX INDEX";

	// BES-58
	private static final String BALTIC_EXCHANGE_SUPRAMAX_ASIA_TESS_58 = "BALTIC EXCHANGE SUPRAMAX - AS IA TES S  58";
	// BHSI
	private static final String BALTIC_EXCHANGE_HANDYSIZE_INDEX_AND_ROUTE_REPORTS = "BALTIC HANDYSIZE INDEX";
	//mysteel
	private static final String MYSTEEL_RAW_MATERALS_DAIY = "MYSTEEL";

	public List<MarketElementTmp> decodePDFFile(InputStream inputStream) throws Exception {
		List<MarketElementTmp> marketElementTmps = new ArrayList<>();
		// 读取文件中的文本内容
		String text = getText(inputStream);
		// 提取日期
		Date date = null;
		// 提取指数
		List<PriceIndex> priceIndexs = new ArrayList<>();
		// 全部转化为大写再比较
		
		System.out.print("Text:"+text);
		if (text.contains(METAL_BULLETIN_IRON_ORE_INDICES_DAILY_MARKET_REPORT)) {
			date = getMetalBulletinDate(text);
			priceIndexs.addAll(
					priceComponentService.findByComponentDesc("Metal Bulletin"));
			System.out.println("MB:"+priceIndexs.size());
		} else if (text.contains(SBB_STEEL_MARKETS_DAILY)) {
			date = getPlattsTsiDate(text);
			priceIndexs.addAll(priceComponentService.findByPdfFileName(SBB_STEEL_MARKETS_DAILY));
		} else if (text.contains(BALTIC_EXCHANGE_CAPESIZE_INDEX)) {
			date = getBALTICDate(text);
			priceIndexs.addAll(priceComponentService.findByPdfFileName(BALTIC_EXCHANGE_CAPESIZE_INDEX));
		} else if (text.contains(BALTIC_EXCHANGE_DAILY_FIXTURE_REPORT)) {
			date = getBALTICDate(text);
			priceIndexs.addAll(priceComponentService.findByPdfFileName(BALTIC_EXCHANGE_DAILY_FIXTURE_REPORT));

		} else if (text.contains(BALTIC_EXCHANGE_CAPESIZE_4TC_AVERAGE)) {
			date = getBALTICDate(text);
			priceIndexs.addAll(priceComponentService.findByPdfFileName(BALTIC_EXCHANGE_CAPESIZE_4TC_AVERAGE));
		} else if (text.contains(BALTIC_EXCHANGE_PANAMAX_ASIA)) {
			date = getBALTICDate(text);
			priceIndexs.addAll(priceComponentService.findByPdfFileName(BALTIC_EXCHANGE_PANAMAX_ASIA));
		} else if (text.contains(BALTIC_EXCHANGE_SUPRAMAX_INDEX_AND_ROUTE_REPORTS)) {
			date = getBALTICDate(text);
			priceIndexs
					.addAll(priceComponentService.findByPdfFileName(BALTIC_EXCHANGE_SUPRAMAX_INDEX_AND_ROUTE_REPORTS));
		} else if (text.contains(BALTIC_EXCHANGE_SUPRAMAX_ASIA_TESS_58)) {
			date = getBALTICDate(text);
			priceIndexs.addAll(priceComponentService.findByPdfFileName(BALTIC_EXCHANGE_SUPRAMAX_ASIA_TESS_58));
		} else if (text.contains(BALTIC_EXCHANGE_HANDYSIZE_INDEX_AND_ROUTE_REPORTS)) {
			date = getBALTICDate(text);
			priceIndexs
					.addAll(priceComponentService.findByPdfFileName(BALTIC_EXCHANGE_HANDYSIZE_INDEX_AND_ROUTE_REPORTS));
		} else if (text.contains(BALTIC_EXCHANGE_PANAMAX_INDEX_AND_ROUTE_REPORTS)) {
			date = getBALTICDate(text);
			priceIndexs
					.addAll(priceComponentService.findByPdfFileName(BALTIC_EXCHANGE_PANAMAX_INDEX_AND_ROUTE_REPORTS));
		}else if(text.contains(MYSTEEL_RAW_MATERALS_DAIY)){
			date = getMysteelDate(text);
			priceIndexs
			.addAll(priceComponentService.findByPdfFileName(MYSTEEL_RAW_MATERALS_DAIY));
		}else {
			System.out.println("None:"+priceIndexs.size());
		}

		// 获取路径描述
		List<PdfPathDescription> pdfPathDescriptions = buildPdfPathDescriptions(priceIndexs);
		if (text.contains(BALTIC_EXCHANGE_DAILY_FIXTURE_REPORT)) {

			int index = text.indexOf(BALTIC_EXCHANGE_DAILY_FIXTURE_REPORT);
			text = text.substring(0, index);
			String lineSeparator = System.getProperty("line.separator", "\n");
			text = text.replaceAll(lineSeparator, " ");
			String[] values = text.split(" ");
			for (PdfPathDescription pdfPathDescription : pdfPathDescriptions) {

				PriceIndex element = pdfPathDescription.getPriceIndex();
				try {
					switch (element.getComponentCode()) {
					case "BDI":
						marketElementTmps.add(new MarketElementTmp(element, new BigDecimal(values[0]), date, ""));
						break;
					case "BCI":
						marketElementTmps.add(new MarketElementTmp(element, new BigDecimal(values[1]), date, ""));
						break;
					case "BPI":
						marketElementTmps.add(new MarketElementTmp(element, new BigDecimal(values[3]), date, ""));
						break;
					case "BSI":
						marketElementTmps.add(new MarketElementTmp(element, new BigDecimal(values[4]), date, ""));
						break;
					case "BHSI":
						marketElementTmps.add(new MarketElementTmp(element, new BigDecimal(values[6]), date, ""));
						break;
					}
				} catch (Exception e) {
					marketElementTmps.add(new MarketElementTmp(element, null, date, "Can`t parse the element!"));
				}
			}

		} else {
			BigDecimal defaultValue = new BigDecimal("-1.0");
			// 根据路径描述到文本内容中找到所有匹配的参数
			
			for (PdfPathDescription pdfPathDescription : pdfPathDescriptions) {
				
				PriceIndex element = pdfPathDescription.getPriceIndex();
				
				try {
					// 声明临时变量
					String temp = text;

					String[] nodes = pdfPathDescription.getNodes();

					for (int i = 0; i < nodes.length; i++) {                                              
						// 获取路径中的节点
						String node = nodes[i].toUpperCase();

						// 根据节点不断缩小范围
						int nodeIndex = temp.indexOf(node);
						temp = temp.substring(nodeIndex);

						// 如果是末级节点，则进行取值操作
						if (i == nodes.length - 1) {
							// 找出第一个换行
							int eol = temp.indexOf("\n");

							// 取出不包括节点到换行符之间的内容
							temp = temp.substring(node.length(), eol).trim();
							String[] sp = temp.split("\\s+");

							// Pattern p = Pattern.compile("(\\d+(?:\\.\\d+))");
							Pattern p = Pattern.compile("(\\d+(\\.\\d+)?)");
							String sub = sp[pdfPathDescription.getSpaceCount() - 1];
							Matcher m = p.matcher(sub);// skip spaces
							m.find();
							String data = m.group(1);
							data = data.replaceAll("/mt", "");
							data = data.replaceAll("\\$", "");// 去掉多余的$
							data = data.replaceAll(",", "");// 去掉多余的,
								
							BigDecimal d = new BigDecimal(data);
							
							// check for negative
							boolean negative = false;
							String value = String.valueOf(d);
							value = value.replaceAll("0+?$", "");// 去掉多余的0
							value = value.replaceAll("[.]$", "");// 如最后一位是.则去掉

							
							int index = sub.indexOf(value);
							if (index == 0) {

							} else {
								if (sub.substring(index - 1, index).equalsIgnoreCase("-")) {
									negative = true;
								}
							}
							if (negative) {
								d = defaultValue.multiply(d);
							}
							pdfPathDescription.setValue(d);
						}
					}
					marketElementTmps.add(new MarketElementTmp(element, pdfPathDescription.getValue(), date, ""));
				} catch (Exception e) {
					marketElementTmps.add(new MarketElementTmp(element, null, date, "Can`t parse the element!"));
				}
			}
		}

		return marketElementTmps;
	}

	private String getText(InputStream inputStream) throws IOException {
		PDDocument document = PDDocument.load(inputStream);
		String text = new PDFTextStripper().getText(document);
		document.close();
		return text.toUpperCase();
	}

	private List<PdfPathDescription> buildPdfPathDescriptions(List<PriceIndex> priceIndexs) {
		List<PdfPathDescription> pdfPathDescriptions = new ArrayList<>();
		for (PriceIndex priceIndex : priceIndexs) {
			// 获取指标在pdf文件中的路径
			String path = priceIndex.getPdfPathDescription();

			PdfPathDescription pdfPathDescription = new PdfPathDescription();
			pdfPathDescription.setPriceIndex(priceIndex);
			if (path != null && !path.equals("")) {
				// 解析路径eg:2@pathFather^pathChild
				String[] partys = path.split("@");
				pdfPathDescription.setSpaceCount(Integer.valueOf(partys[0]));
				pdfPathDescription.setNodes(partys[1].split("#"));
			}
			pdfPathDescriptions.add(pdfPathDescription);

		}
		return pdfPathDescriptions;
	}

	private Date getPlattsTsiDate(String text) {

		int index = text.indexOf("/");
		text = text.substring(index + 1);
		index = text.indexOf("/");
//		text = text.substring(index + 1);
//		index = text.indexOf("/");
		text = text.substring(index + 1);
		index = text.indexOf("\n");
		text = text.substring(1, index);
		text = text.replace(" ", "");
		text = text.trim();
		System.out.print("Text3:"+text);
		SimpleDateFormat formater = new SimpleDateFormat("MMMdd,yyyy", Locale.US);
		Date date = null;
		try {
			date = formater.parse(text);
		} catch (ParseException e) {
			date = new Date();
		}
		return date;

	}
	
	private Date getMysteelDate(String text) {

		int index = text.indexOf("MYSTEEL IRON ORE DAILY");
		text = text.substring(0, index);
		index = text.lastIndexOf("\n");
		text = text.substring(0, index);
		index = text.lastIndexOf("\n");
		text = text.substring(index, text.length());
		text = text.trim();
		text = text.replace(" ", "");
		text = text.replace(",", "");
		text = text.trim();
		
		SimpleDateFormat formater = new SimpleDateFormat("MMMMMddyyyy", Locale.US);
		Date date = null;
		try {
			date = formater.parse(text);
		} catch (ParseException e) {
			SimpleDateFormat formater2 = new SimpleDateFormat("MMMddyyyy", Locale.US);
			try {
				date = formater2.parse(text);
			} catch (ParseException e1) {
				System.out.println("Error for "+text);
				date = new Date();
			}
		}
		return date;

	}

	private Date getMetalBulletinDate(String text) {
//		System.out.println(text);
		int index = text.indexOf("MARKET COMMENTARY");
		if(index < 0){
			index = text.indexOf("REPORTED BY METAL BULLETIN EDITORIAL");
		}
		if(index < 0){
			index = text.indexOf("MARKET COMMENTAR");
		}
		if(index < 0){
			index = text.indexOf("METAL BULLETIN WEEKLY IRON ORE INDICES");
		}
		String text2 = text.substring(0, index);
//		int index = 0;
		index = text2.lastIndexOf("\n");
		text2 = text2.substring(0, index);

		index = text2.lastIndexOf("\n");
		text2 = text2.substring(index, text2.length());
		text2 = text2.replace(" ", "");
		text2 = text2.replace("\u00a0", "");
		text2 = text2.trim();

		System.out.println("Date:"+text2);
		
		SimpleDateFormat formater = new SimpleDateFormat("ddMMMyyyy", Locale.US);
		SimpleDateFormat formater2 = new SimpleDateFormat("MMMMyyyy", Locale.US);
		Date date = null;
		try {
			date = formater.parse(text2);
		} catch (ParseException e) {
			GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
			gcLast.setTime(new Date());
			gcLast.add(Calendar.DATE, -1);
			String yesterday = formater2.format(gcLast.getTime());
			text = text.replace(" ", "").toUpperCase();	
			index = text.indexOf(yesterday.toUpperCase());
			if(index > 0){
				text = text.substring(0,index+yesterday.length());
				index = text.lastIndexOf("\n");
				text = text.substring(index, text.length());
				text = text.replace(" ", "");
				text = text.trim();
				try {
					date = formater.parse(text);
				}catch (ParseException e2) {
				}
			}
		}
		if(date == null){
			System.out.println("Defaut Date");
			GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
			gcLast.setTime(new Date());
			gcLast.add(Calendar.DATE, -1);
			date = gcLast.getTime();
		}
		return date;
	}

	private Date getDefaultDate(String text) {
		int index = text.indexOf(":");
		text = text.substring(index + 1);

		index = text.indexOf("\n");
		text = text.substring(0, index);
		text = text.replace(" ", "");
		text = text.trim();
		SimpleDateFormat formater = new SimpleDateFormat("ddMMMyyyy", Locale.US);
		Date date = null;
		try {
			date = formater.parse(text);
		} catch (ParseException e) {
			date = new Date();
		}
		return date;
	}
	
	private Date getBALTICDate(String text) {
		
		int index = text.indexOf("\n");
		text = text.substring(0, index);
		
		index = text.lastIndexOf(" ");
		text = text.substring(index + 1);
		text = text.trim();
		System.out.println("Date:"+text);
		SimpleDateFormat formater = new SimpleDateFormat("dd/MMM/yyyy", Locale.US);
		Date date = null;
		try {
			date = formater.parse(text);
		} catch (ParseException e) {
			date = new Date();
		}
		return date;
	}

}
