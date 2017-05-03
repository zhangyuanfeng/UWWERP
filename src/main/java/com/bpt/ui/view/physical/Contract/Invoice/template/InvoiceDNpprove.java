package com.bpt.ui.view.physical.Contract.Invoice.template;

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
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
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
	
	public Map<String, Object> getConfig(ContractInvoice invoice) {
		// 将信息转换称Map
		Map<String, Object> map = new HashMap<>();
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/d");
		DecimalFormat df = new DecimalFormat("#########.00");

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
				
		List<ContractInvoiceDetail> detailList = contractInvoiceDetailService.findByContractInvoice(invoice);
		if (!ObjectUtils.isEmpty(detailList)) {
			Item eventType = new Item();
			eventType.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
			
			for (ContractInvoiceDetail datail : detailList) {
				ContractCost contractCost = datail.getContractCost();
				
				if (contractCost == null)
					continue;
				
				Map<String, String> tmp = new HashMap<String, String>();
				costTmpList.add(tmp);
				
				String costRef = "";
				Ship ship = new Ship();
				
				if (contractCost.getContractresource() != null) {
					costRef = contractCost.getContractresource().getResourceRef();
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
				else if (contractCost.getContract() != null)
					costRef = contractCost.getContract().getContractId();
				
				tmp.put("${costRef}", StringUtils.ObjectToString(costRef));
				
				tmp.put("${vesselName}", StringUtils.ObjectToString(ship.getName()));
				
				String costType = contractCost.getCostType() == null ? "" : contractCost.getCostType().getName();
				tmp.put("${costType}", StringUtils.ObjectToString(costType));
				
				Double amount = datail.getAmount() == null ? 0D : datail.getAmount();
				tmp.put("${amount}", NumberUtils.doubleToString(amount));
			}
		}
		
		Double amount = invoice.getAmount() == null ? 0D : invoice.getAmount();
		main.put("${grossValue}", df.format(amount));
		
		return map;
	}
}
