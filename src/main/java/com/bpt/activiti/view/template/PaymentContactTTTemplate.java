package com.bpt.activiti.view.template;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.User;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.UserMemeberService;
import com.constant.ItemConstants;
import com.vaadin.server.StreamResource.StreamSource;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class PaymentContactTTTemplate implements StreamSource {

	private ContractPayment contractPayment;
	private String templateName;

	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private BLResourceMappingService bLResourceMappingService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private CompanyTeamService companyTeamService;
	@Autowired
	private UserMemeberService userMemeberService;

	public void initData(ContractPayment contractPayment, String templateName) {
		this.contractPayment = contractPayment;
		this.templateName = templateName;
	}

	private Map<String, String> buildData() {

		// 商品名称
		StringBuffer commodityName = new StringBuffer();
		// 资源编号
		StringBuffer resourceRef = new StringBuffer();
		// 合同编号
		StringBuffer countractRef = new StringBuffer();
		// 发票编号
		StringBuffer invoiceRef = new StringBuffer();
		// 提单日期
		StringBuffer blDate = new StringBuffer();
		// 船名
		StringBuffer shipName = new StringBuffer();

		Set<String> invoiceRefSet = new java.util.HashSet<>();
		Set<String> resourceRefSet = new java.util.HashSet<>();
		Set<String> contractRefSet = new java.util.HashSet<>();
		Set<String> commodityNameSet = new java.util.HashSet<>();
		Set<String> blDateSet = new java.util.HashSet<>();
		Set<String> shipNameSet = new java.util.HashSet<>();

		SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd");
		// 获取付款所针对的付款明细
		List<ContractPaymentDetail> contractPaymentDetails = contractPaymentDetailService
				.findByPayment(contractPayment);

		for (ContractPaymentDetail contractPaymentDetail : contractPaymentDetails) {
			// 从付款明细中获取发票
			ContractInvoice contractInvoice = contractPaymentDetail.getContractInvoice();
			invoiceRefSet.add(contractInvoice.getInvoiceRef());

			// 根据发票查寻发票明细(费用的封装)
			List<ContractInvoiceDetail> contractInvoiceDetails = contractInvoiceDetailService
					.findByContractInvoice(contractInvoice);

			for (ContractInvoiceDetail contractInvoiceDetail : contractInvoiceDetails) {
				// 从发票明细中获取费用
				ContractCost contractCost = contractInvoiceDetail.getContractCost();
				// 从费用中获取合同
				Contract contract = contractCost.getContract();
				contractRefSet.add(contract.getContractId());

				// 从费用中获取资源
				Contractresource contractresource = contractCost.getContractresource();
				// 费用可能是对整个合同，也可只是针对合同中某个明细开的
				if (contractresource != null) {
					resourceRefSet.add(contractresource.getResourceRef());
					commodityNameSet.add(contractresource.getCommodity().getName());

					// 根据资源查找资源的提单
					List<Ladingbill> ladingbills = bLResourceMappingService.findBLByResource(contractresource);
					for (Ladingbill bl : ladingbills) {
						blDateSet.add(formater.format(bl.getIssueDate()));
					}

					// 根据资源查找资源的报船事件
					Item eventType = new Item();
					eventType.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
					List<ContractShipmentEvent> events = contractShipmentEventService
							.findByContractresourceAndEventId(contractresource, eventType);
					for (ContractShipmentEvent event : events) {
						shipNameSet.add(event.getVessel().getName());
					}
				}
			}
		}

		for (String invoiceRefStr : invoiceRefSet) {
			invoiceRef.append(invoiceRefStr).append("/");
		}
		deleteChar(invoiceRef);

		for (String resourceRefStr : resourceRefSet) {
			resourceRef.append(resourceRefStr).append("/");
		}
		deleteChar(resourceRef);

		for (String contractRefStr : contractRefSet) {
			countractRef.append(contractRefStr).append("/");
		}
		deleteChar(countractRef);

		for (String commodityNameStr : commodityNameSet) {
			commodityName.append(commodityNameStr).append("/");
		}
		deleteChar(commodityName);

		for (String blDateStr : blDateSet) {
			blDate.append(blDateStr).append("/");
		}
		deleteChar(blDate);

		for (String shipNameStr : shipNameSet) {
			shipName.append(shipNameStr).append("/");
		}
		deleteChar(shipName);

		// 将信息转换称Map
		Map<String, String> contractPaymentMap = new HashMap<>();

		// 生成的子项信息
		contractPaymentMap.put("${ContractRef}", countractRef.toString());
		contractPaymentMap.put("${ResourceRef}", resourceRef.toString());
		contractPaymentMap.put("${CommodityName}", commodityName.toString());
		contractPaymentMap.put("${InvoiceRef}", invoiceRef.toString());
		contractPaymentMap.put("${BillLadingDate}", blDate.toString());
		contractPaymentMap.put("${ShipName}", shipName.toString());

		// 主项信息
		contractPaymentMap.put("${PaymentDate}",
				contractPayment.getPaymentDate() == null ? "" : contractPayment.getPaymentDate().toString());
		contractPaymentMap.put("${PaymentTerm}",
				contractPayment.getPaymentTerm() == null ? "" : contractPayment.getPaymentTerm().getName());
		contractPaymentMap.put("${LCNO}",
				contractPayment.getLc() == null ? "" : contractPayment.getLc().getLcReference());
		contractPaymentMap.put("${AccountNo}",
				contractPayment.getBankAccount() == null ? "" : contractPayment.getBankAccount().getAccountNo());
		contractPaymentMap.put("${BankName}", contractPayment.getBankAccount() == null ? ""
				: contractPayment.getBankAccount().getBank().getCompanyName());
		contractPaymentMap.put("${Currency}",
				contractPayment.getCurrency() == null ? "" : contractPayment.getCurrency().getName());
		contractPaymentMap.put("${Amount}",
				contractPayment.getAmount() == null ? "" : contractPayment.getAmount().toString());
		contractPaymentMap.put("${CounterPartyCode}",
				contractPayment.getCounterparty() == null ? "" : contractPayment.getCounterparty().getCompanyCode());
		contractPaymentMap.put("${CounterPartyName}",
				contractPayment.getCounterparty() == null ? "" : contractPayment.getCounterparty().getCompanyName());
		// 取值尚未明确的字段
		contractPaymentMap.put("${Department}",
				contractPayment.getRequester() == null ? "" : getDepartment(contractPayment.getRequester()));

		return contractPaymentMap;
	}

	private String getDepartment(User user) {
		return "";
	}

	private void deleteChar(StringBuffer buffer) {
		if (buffer.length() > 0)
			buffer.deleteCharAt(buffer.length() - 1);
	}

	private void fillDoc(InputStream soruce, OutputStream target, Map<String, String> map) throws IOException {
		// 通过流来创建文件，扩展型高些
		@SuppressWarnings("resource")
		XWPFDocument doc = new XWPFDocument(soruce);

		// 获取文件中表格的迭代器
		Iterator<XWPFTable> tables = doc.getTablesIterator();
		while (tables.hasNext()) {
			XWPFTable table = tables.next();
			fillTabel(table, map);
		}

		// 普通段落
		List<XWPFParagraph> xWPFParagraphs = doc.getParagraphs();
		readParagraph(xWPFParagraphs, map);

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
				readXWPFTableCell(cell, obj);
			}
		}
	}

	private void readXWPFTableCell(XWPFTableCell cell, Map<String, String> obj) {
		List<XWPFParagraph> paragraphs = cell.getParagraphs();
		// readParagraph(paragraphs, obj);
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

	private void readParagraph(List<XWPFParagraph> paragraphs, Map<String, String> obj) {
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

	@Override
	public InputStream getStream() {

		Map<String, String> map = buildData();
		ByteArrayOutputStream source = new ByteArrayOutputStream();
		ByteArrayOutputStream target = new ByteArrayOutputStream();
		try {
			// 从FTP服务器读取模板文件
			FtpHelper ftpHelper = context.getBean(FtpHelper.class, "/ERP/Template/");
			ftpHelper.retrieveFile(templateName, source);
			// 将文件与数据整合
			fillDoc(new ByteArrayInputStream(source.toByteArray()), target, map);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return new ByteArrayInputStream(target.toByteArray());
	}

}
