package com.bpt.ui.view.excel.market;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.MarketElementTmp;
import com.bpt.entity.PriceIndex;
import com.bpt.service.PriceIndexService;
import com.bpt.util.FtpFileReceiver;

@Component
@Scope("prototype")
public class MarketElementPdfHandler {

	@Autowired
	private PriceIndexService priceComponentService;

	public Map<String, List<?>> decodePDFFile(FtpFileReceiver receiver) throws Exception {

		Map<String, List<?>> map = new HashMap<String, List<?>>();

		// 创建要返回的集合
		List<MarketElementTmp> marketElementList = new ArrayList<MarketElementTmp>();
		map.put("marketElementList", marketElementList);

		// 创建要返回的解析提示
		List<String> promptList = new ArrayList<String>();
		map.put("promptList", promptList);

		// 读取文件中的文本内容
		String text = getText(new ByteArrayInputStream(receiver.getFos().toByteArray()));
		// 提取日期
		Date date = null;

		// 提取指数
		List<PriceIndex> priceIndexs = new ArrayList<>();

		// 文件中特定字符串，以此来区分不同日报文件
		String metalBulletin = "METAL BULLETIN IRON ORE INDICES  - DAILY MARKET REPORT";
		String plattsTsi = "SBB STEEL MARKETS DAILY";
		String baltic = "BALTIC EXCHANGE CAPES IZE INDEX";

		//全部转化为大写再比较
		if (text.toUpperCase().contains(metalBulletin)) {
			date = getMetalBulletinDate(text);
			priceIndexs.addAll(priceComponentService.findByComponentDesc("Metal Bulletin"));
		} else if (text.toUpperCase().contains(plattsTsi)) {
			date = getPlattsTsiDate(text);
			priceIndexs.addAll(priceComponentService.findByComponentDesc("PLATTS"));
			priceIndexs.addAll(priceComponentService.findByComponentDesc("TSI"));
		} else if (text.toUpperCase().contains(baltic)) {
			date = getBalticDate(text);
			priceIndexs.addAll(priceComponentService.findByComponentDesc("BALTIC"));
		}

		// 获取路径描述
		List<PdfPathDescription> pdfPathDescriptions = buildPdfPathDescriptions(priceIndexs);

		// 根据路径描述到文本内容中找到所有匹配的参数
		for (PdfPathDescription pdfPathDescription : pdfPathDescriptions) {
			// 声明临时变量
			String temp = text;
			System.out.println(pdfPathDescription.getPriceIndex().getComponentName());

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

					//Pattern p = Pattern.compile("(\\d+(?:\\.\\d+))");
					Pattern p = Pattern.compile("(\\d+(\\.\\d+)?)");
					String sub = sp[pdfPathDescription.getSpaceCount() - 1];
					Matcher m = p.matcher(sub);// skip spaces
					m.find();
					double d = Double.parseDouble(m.group(1));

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
						d = -1.0 * d;
					}
					pdfPathDescription.setValue(d);
				}
			}
			// System.out.println(pdfPathDescription.getPriceIndex().getComponentName()
			// + "|" + pdfPathDescription.getValue());

			marketElementList
					.add(new MarketElementTmp(pdfPathDescription.getPriceIndex(), pdfPathDescription.getValue(), date));

			promptList.add("");
		}

		return map;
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
			if (priceIndex.getPdfPathDescription() == null || priceIndex.getPdfPathDescription().isEmpty()) {
				continue;
			}
			// 获取指标在pdf文件中的路径
			String path = priceIndex.getPdfPathDescription();

			// 解析路径eg:2@pathFather^pathChild
			String[] partys = path.split("@");
			PdfPathDescription pdfPathDescription = new PdfPathDescription();
			pdfPathDescription.setSpaceCount(Integer.valueOf(partys[0]));
			pdfPathDescription.setNodes(partys[1].split("#"));
			pdfPathDescription.setPriceIndex(priceIndex);

			pdfPathDescriptions.add(pdfPathDescription);
		}
		return pdfPathDescriptions;
	}

	private Date getPlattsTsiDate(String text) {

		int index = text.indexOf("/");
		text = text.substring(index + 1);

		index = text.indexOf("/");
		text = text.substring(index + 1);

		index = text.indexOf("\n");
		text = text.substring(1, index);

		text = text.trim();

		SimpleDateFormat formater = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
		Date date = null;
		try {
			date = formater.parse(text);
		} catch (ParseException e) {
			date = new Date();
		}
		return date;

	}

	private Date getMetalBulletinDate(String text) {
		int index = text.indexOf("MARKET COMMENTARY");
		text = text.substring(0, index);

		index = text.lastIndexOf("\n");
		text = text.substring(0, index);

		index = text.lastIndexOf("\n");
		text = text.substring(index, text.length());

		text = text.trim();

		SimpleDateFormat formater = new SimpleDateFormat("dd MMM yyyy", Locale.US);
		Date date = null;
		try {
			date = formater.parse(text);
		} catch (ParseException e) {
			date = new Date();
		}
		return date;
	}

	private Date getBalticDate(String text) {
		int index = text.indexOf(":");
		text = text.substring(index + 1);

		index = text.indexOf("\n");
		text = text.substring(0, index);

		text = text.trim();

		SimpleDateFormat formater = new SimpleDateFormat("dd MMM yyyy", Locale.US);
		Date date = null;
		try {
			date = formater.parse(text);
		} catch (ParseException e) {
			date = new Date();
		}
		return date;
	}

}
