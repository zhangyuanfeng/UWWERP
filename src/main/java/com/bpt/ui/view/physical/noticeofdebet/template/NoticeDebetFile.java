package com.bpt.ui.view.physical.noticeofdebet.template;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.NoticeDebet;
import com.bpt.entity.NoticeDebetDetail;
import com.bpt.entity.Ship;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.NoticeDebetDetailService;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Component
@Scope("prototype")
public class NoticeDebetFile {

	@Autowired
	private NoticeDebetDetailService noticeDebetDetailService;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	
	public Map<String, Object> getConfig(NoticeDebet noticeDebet) {
		// 将信息转换称Map
		Map<String, Object> map = new HashMap<>();
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/d");
		DecimalFormat df = new DecimalFormat("#########.00");

		// 主项
		Map<String, String> main = new HashMap<>();
		map.put("main", main);
		
		if (noticeDebet.getCounterParty() != null) {
			Company counterparty = noticeDebet.getCounterParty();
			main.put("${counterpartyName}", StringUtils.ObjectToString(counterparty.getCompanyName()));
			main.put("${counterpartyAddress}", StringUtils.ObjectToString(counterparty.getCompanyAddress()));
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
			Item eventType = new Item();
			eventType.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
			
			for (NoticeDebetDetail datail : detailList) {
				ContractInvoice invoice = datail.getContractInvoice();
				
				if (invoice == null)
					continue;
				
				Map<String, String> tmp = new HashMap<String, String>();
				invoiceTmpList.add(tmp);
				
				tmp.put("${invoiceRef}", StringUtils.ObjectToString(invoice.getInvoiceRef()));
				
				String resourceRef = "";
				List<ContractInvoiceDetail> invoiceDetailList = contractInvoiceDetailService.findByContractInvoice(invoice);
				if (!ObjectUtils.isEmpty(invoiceDetailList)) {
					ContractCost contractCost = invoiceDetailList.get(0).getContractCost();
					
					if (contractCost != null) {
						if (StringUtils.isTrimEmpty(resourceRef)) {
							if (contractCost.getContractresource() != null)
								resourceRef = 
								StringUtils.ObjectToString(contractCost.getContractresource().getResourceRef());
							else if (contractCost.getContract() != null)
								resourceRef = 
								StringUtils.ObjectToString(contractCost.getContract().getContractId());
						}
					}
				}
				
				tmp.put("${resourceRef}", resourceRef);
				
				String invoiceType = invoice.getInvoiceType() == null ? "" :invoice.getInvoiceType().getName();
				tmp.put("${invoiceType}", StringUtils.ObjectToString(invoiceType));
				
				BigDecimal amount = invoice.getAmount() == null ? new BigDecimal("0") : invoice.getAmount();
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
}
