package com.bpt.ui.view.physical.Contract.Invoice.template;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Ship;
import com.bpt.service.BillLadingService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Component
@Scope("prototype")
public class InvoiceDNpprove {

	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private BillLadingService blService;
	
	public Map<String, Object> getConfig(ContractInvoice invoice) {
		// 将信息转换称Map
		Map<String, Object> map = new HashMap<>();
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/d");
		DecimalFormat df = new DecimalFormat("#############.00");

		// 主项
		Map<String, String> main = new HashMap<>();
		map.put("main", main);
		
		if (invoice.getCounterpartyId() != null) {
			Company counterparty = invoice.getCounterpartyId();
			main.put("${counterpartyName}", StringUtils.ObjectToString(counterparty.getCompanyName()));
			main.put("${counterpartyAddress}", StringUtils.ObjectToString(counterparty.getCompanyAddress()));
		}

		main.put("${invoiceRef}", StringUtils.ObjectToString(invoice.getInvoiceRef()));
		
		if (invoice.getCreateDate() != null)
			main.put("${invoiceDate}", sdf.format(invoice.getCreateDate()));
		
		if (invoice.getCurrency() != null)
			main.put("${currency}", invoice.getCurrency().getName());
		
		// Cost
		Map<String, List<Map<String, String>>> costList = new HashMap<>();
		map.put("costList", costList);
		
		List<Map<String, String>> costTmpList = new ArrayList<>();
		costList.put("costList", costTmpList);
		
		BigDecimal totalAmount = new BigDecimal(0);
				
		List<ContractInvoiceDetail> detailList = contractInvoiceDetailService.findByContractInvoice(invoice);
		if (!ObjectUtils.isEmpty(detailList)) {
			Item eventType = new Item();
			eventType.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
			
			String iRole = "";
			String cRole = "";
			
			for (ContractInvoiceDetail datail : detailList) {
				ContractInvoice contractInvoice = datail.getContractInvoice();
				ContractCost contractCost = datail.getContractCost();
				
				if (contractInvoice == null || contractCost == null)
					continue;
				
				iRole = contractInvoice.getPaymentRole() == null ? "" : contractInvoice.getPaymentRole().getName();
				cRole = contractCost.getPaymentRole() == null ? "" : contractCost.getPaymentRole().getName();
				
				Map<String, String> tmp = new HashMap<String, String>();
				costTmpList.add(tmp);
				
				String contractRef = "";
				if (contractCost.getContract() != null)
					contractRef = contractCost.getContract().getContractId();
				
				String resourceRef = "";
				Ship ship = new Ship();
				
				if (contractCost.getContractresource() != null) {
					resourceRef = contractCost.getContractresource().getResourceRef();
					List<ContractShipmentEvent> events = 
							contractShipmentEventService.findByContractresourceAndEventId(contractCost.getContractresource(), eventType);
					if (!ObjectUtils.isEmpty(events))
						for (ContractShipmentEvent event : events) {
							if (event.getVessel() != null) {
								ship = event.getVessel();
								break;
							}
						}
				}
				
				Ladingbill bl = getBL(contractCost);
				
				tmp.put("${contractRef}", StringUtils.ObjectToString(contractRef));
				
				tmp.put("${resourceRef}", StringUtils.ObjectToString(resourceRef));
				
				tmp.put("${vesselName}", StringUtils.ObjectToString(ship.getName()));
				
				if (bl != null && bl.getIssueDate() != null)
					tmp.put("${issueDate}", sdf.format(bl.getIssueDate()));
				else
					tmp.put("${issueDate}", "");
				
				tmp.put("${invoiceRef}", StringUtils.ObjectToString(contractInvoice.getInvoiceRef()));
				
				String invoiceType = contractInvoice.getInvoiceType() == null ? "" : contractInvoice.getInvoiceType().getName();
				tmp.put("${invoiceType}", StringUtils.ObjectToString(invoiceType));
				
				Double amount = datail.getAmount() == null ? 0D : datail.getAmount();
				tmp.put("${amount}", (iRole.equals(cRole) ? "" : "-") + NumberUtils.doubleToString(amount));
				
				if (iRole.equals(cRole)) {
					totalAmount = totalAmount.add(new BigDecimal(amount)).setScale(2, BigDecimal.ROUND_HALF_UP);
				} else {
					totalAmount = totalAmount.subtract(new BigDecimal(amount)).setScale(2, BigDecimal.ROUND_HALF_UP);
				}
			}
		}
		
		main.put("${grossValue}", df.format(totalAmount.doubleValue()));
		
		return map;
	}
	
	
	private Ladingbill getBL(ContractCost contractCost) {
		if (contractCost.getBl() != null)
			return contractCost.getBl();
		
		String periodName  = "";
		if (!StringUtils.isTrimEmpty(contractCost.getQuantityPeriodName())
				&& !contractCost.getQuantityPeriodName().toLowerCase().equals("contract value")) {
			periodName = contractCost.getQuantityPeriodName();
		}
		
		if (periodName.equals("")
				&& !StringUtils.isTrimEmpty(contractCost.getParameterPeriodName())
				&& !contractCost.getParameterPeriodName().toLowerCase().equals("contract value")) {
			periodName = contractCost.getParameterPeriodName();
		}
		
		StringTokenizer st = new StringTokenizer(periodName, "|"); 	
		Vector<String> elements = new Vector<>();
		while(st.hasMoreElements() ){
		    elements.addElement(st.nextToken().trim());
		}
		
		if(elements.size() > 1) {
			return blService.findByResourceAndBlRef(contractCost.getContractresource(), (String) elements.get(0));
		}
		
		return null;
	}
}
