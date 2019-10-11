package com.bpt.ui.view.physical.noticeofdebet.template;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.NoticeDebet;
import com.bpt.entity.NoticeDebetDetail;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.NoticeDebetDetailService;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;

@Component
@Scope("prototype")
public class NoticeDebetFile {

	@Autowired
	private NoticeDebetDetailService noticeDebetDetailService;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;

	public Map<String, Object> getConfig(NoticeDebet noticeDebet) {
		// 灏嗕俊鎭浆鎹㈢ОMap
		Map<String, Object> map = new HashMap<>();

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/d");
		DecimalFormat df = new DecimalFormat("#########.00");

		// 涓婚」
		Map<String, String> main = new HashMap<>();
		map.put("main", main);

		if (noticeDebet.getCounterParty() != null) {
			Company counterparty = noticeDebet.getCounterParty();
			main.put("${counterpartyName}", StringUtils.ObjectToString(counterparty.getCompanyName()).toUpperCase());
			main.put("${counterpartyAddress}", StringUtils.ObjectToString(counterparty.getCompanyAddress()).toUpperCase());
		}

		main.put("${debetNoticeRef}", StringUtils.ObjectToString(noticeDebet.getDebetNoticeRef()));

		if (noticeDebet.getNoticeDate() != null)
			main.put("${noticeDate}", sdf.format(noticeDebet.getNoticeDate()));

		// Invoice
		Map<String, List<Map<String, String>>> invoiceList = new HashMap<>();
		map.put("invoiceList", invoiceList);

		List<Map<String, String>> invoiceTmpList = new ArrayList<>();
		invoiceList.put("invoiceList", invoiceTmpList);

		String currency = "";
		List<NoticeDebetDetail> detailList = noticeDebetDetailService.findByNoticeDebet(noticeDebet);
		if (!ObjectUtils.isEmpty(detailList)) {
			Item eventType = ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem();

			for (NoticeDebetDetail datail : detailList) {
				ContractInvoice invoice = datail.getContractInvoice();

				if (invoice == null)
					continue;

				Map<String, String> tmp = new HashMap<String, String>();
				invoiceTmpList.add(tmp);

				tmp.put("${invoiceRef}", StringUtils.ObjectToString(invoice.getInvoiceRef()));

				String resourceRef = "";
				String vslName = "";
				List<ContractInvoiceDetail> invoiceDetailList = contractInvoiceDetailService
						.findByContractInvoice(invoice);
				if (!ObjectUtils.isEmpty(invoiceDetailList)) {
					ContractCost contractCost = invoiceDetailList.get(0).getContractCost();

					if (contractCost != null) {
						if (StringUtils.isTrimEmpty(resourceRef)) {
							if (contractCost.getContractresource() != null) {
								resourceRef = StringUtils
										.ObjectToString(contractCost.getContractresource().getResourceRef());

								List<ContractShipmentEvent> events = contractShipmentEventService
										.findByContractresourceAndEventId(contractCost.getContractresource(),
												eventType);

								if (!ObjectUtils.isEmpty(events)) {
									for (ContractShipmentEvent event : events) {
										if (event.getVessel() != null) {
											vslName = event.getVessel().getName();
										}
									}
								}
							} else if (contractCost.getContract() != null)
								resourceRef = StringUtils.ObjectToString(contractCost.getContract().getContractId());
						}
					}
				}

				tmp.put("${supplierInvoice}", StringUtils.ObjectToString(invoice.getSupplierInvoiceNumber()));
				tmp.put("${MVName}", vslName.toUpperCase());
				tmp.put("${resourceRef}", resourceRef);

				// Cost Type List
				String costType = new String();
				for (ContractInvoiceDetail contractInvoiceDetail : invoiceDetailList) {
					costType += contractInvoiceDetail.getContractCost().getCostType().getName();
					costType += "/";
				}
				if (costType.length() > 0)
					costType = costType.substring(0, costType.length() - 1);
				tmp.put("${costType}", StringUtils.ObjectToString(costType));

				//如果是DN,CN,CI发票显示Cost Type
				String invoiceType = invoice.getInvoiceType() == null ? "" : invoice.getInvoiceType().getName();
				if(invoiceType.equalsIgnoreCase("Debit Note")||invoiceType.equalsIgnoreCase("Credit Note")||invoiceType.equalsIgnoreCase("Commercial Invoice")){
					invoiceType = costType;
				}
				tmp.put("${invoiceType}", StringUtils.ObjectToString(invoiceType));

				BigDecimal amount = invoice.getAmount() == null ? new BigDecimal("0") : invoice.getAmount();
				if(invoice.getPaymentRole().getId().intValue() == ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem().getId().intValue()){
					amount = amount.multiply(new BigDecimal("-1"));
				}
				tmp.put("${invoiceAmount}", df.format(amount));

				if (currency.equals(""))
					if (invoice.getCurrency() != null)
						currency = StringUtils.ObjectToString(invoice.getCurrency().getName());
			}
		}

		main.put("${currency}", currency);

		BigDecimal amount = noticeDebet.getAmount() == null ? new BigDecimal("0") : noticeDebet.getAmount();
		main.put("${amount}", df.format(amount));

		return map;
	}
	
	private String formatTxt(String txt) {
		if (StringUtils.isTrimEmpty(txt))
			return "-";
		
		String sPattern = "^-(\\d+,)*\\d+(\\.\\d*)?$";
		
		if (Pattern.matches(sPattern, txt)) {
			return "(" + txt.substring(1) + ")";
		}
		
		return txt;
	}
}