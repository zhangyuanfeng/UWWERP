package com.bpt.ui.view.physical.Contract.Invoice.template;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.service.BillLadingService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;

@Component
@Scope("prototype")
public class InvoiceCIpprove extends ApproveFile {
	
	public InvoiceCIpprove() {
		super();
	}

	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private BillLadingService blService;
	
	@SuppressWarnings("unchecked")
	public Map<String, Object> getConfig(ContractInvoice invoice) {
		// 将信息转换称Map
		Map<String, Object> map = super.getConfig(invoice);
		if (ObjectUtils.isEmpty(map))
			return map;
		
		Map<String, String> main = new HashMap<>();
		if (ObjectUtils.isEmpty(map.get("main"))) {
			main = (Map<String, String>) map.get("main");
		}
		
		// Cost
		List<Map<String, String>> costTmpList = new ArrayList<>();
		map.put("costList", costTmpList);
		
		BigDecimal totalAmount = new BigDecimal(0);
				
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
				
				String type = "";
				if (contractCost.getCostType() != null && contractCost.getCostType().getName() != null)
					type = StringUtils.ObjectToString(contractCost.getCostType().getName());
				
				if (type.equals("Others"))
					type += " Cost";
				
				int cRole = 0;
				if (contractCost.getPaymentRole() != null)
					cRole = contractCost.getPaymentRole().getId().intValue();
				
				String symbol = "";
				if (cRole == ItemEnum.getInstance().PAYMENT_ROLE_AP.getId())
					symbol = "-"; 
				
				tmp.put("${costType}", StringUtils.ObjectToString(type));
				
				BigDecimal amount = datail.getAmount() == null ? new BigDecimal("0"): datail.getAmount();
				tmp.put("${amount}", symbol + NumberUtils.toString(amount, "#0.00###"));
				
				if (cRole == ItemEnum.getInstance().PAYMENT_ROLE_AP.getId()) {
					totalAmount = totalAmount.subtract(amount).setScale(2, BigDecimal.ROUND_HALF_UP);
				} else {
					totalAmount = totalAmount.add(amount).setScale(2, BigDecimal.ROUND_HALF_UP);
				}
			}
		}
		
		main.put("${totalAmount}", NumberUtils.toString(totalAmount, "#0.00###"));
		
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
