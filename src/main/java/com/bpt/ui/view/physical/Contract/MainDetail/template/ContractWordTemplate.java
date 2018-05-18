package com.bpt.ui.view.physical.Contract.MainDetail.template;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FtpService;
import com.bpt.util.NotificationUtil;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ContractWordTemplate implements ContractTemplate {

	private Contract contract;
	private String templateName;

	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private CommodityService commodityService;
	
	private final Logger logger = LoggerFactory.getLogger(ContractWordTemplate.class);

	public ContractWordTemplate() {
	}

	public void initData(Contract contract, String templateName) {
		this.contract = contract;
		this.templateName = templateName;
	}

	private Map<String, Object> buildData() {
		// 查询出合同主项的子项信息
		List<Contractresource> contractResources = contractresourceService.findByContract(contract);

		// 将信息转换称Map
		Map<String, Object> contractMap = new HashMap<>();

		// 主项
		Map<String, String> contractMain = new HashMap<>();
		contractMap.put("contractMain", contractMain);
		contractMain.put("${ContractNo}", contract.getContractId());
		contractMain.put("${Role}", contract.getRoleId().getName());
		contractMain.put("${CounterParty}", contract.getCounterpartyId().getCompanyName());
		contractMain.put("${Operator}",
				contract.getOperationUserId().getLastname() + contract.getOperationUserId().getFirstname());

		// 资源
		List<Map<String, String>> commodityList = new ArrayList<>();
		contractMap.put("commodityList", commodityList);

		for (Contractresource resource : contractResources) {
			Map<String, String> commodity = new HashMap<>();
			commodityList.add(commodity);
			commodity.put("${ResourceNo}", resource.getResourceRef());
			commodity.put("${Commodity}", commodityService.findById(resource.getCommodityId()).getName());
			commodity.put("${Quantity}", resource.getQuantity().toString());
		}

		return contractMap;
	}

	@SuppressWarnings("unchecked")
	public void fillDoc(InputStream soruce, OutputStream target, Map<String, Object> map) throws IOException {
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

	private void fillTabel(XWPFTable table, Map<String, String> obj) {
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

	private void readParagraph(XWPFTableCell cell, String value) {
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
		if (table == null || objs == null)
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

	@Override
	public InputStream getStream() {

		Map<String, Object> map = buildData();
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

}
