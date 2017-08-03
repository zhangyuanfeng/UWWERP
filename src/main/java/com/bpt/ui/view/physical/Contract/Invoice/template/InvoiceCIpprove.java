package com.bpt.ui.view.physical.Contract.Invoice.template;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.Item;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;

@Component
@Scope("prototype")
public class InvoiceCIpprove extends ApproveFile {
	
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	
	public InvoiceCIpprove() {
		super();
	}

	@SuppressWarnings("unchecked")
	public Map<String, Object> getConfig(ContractInvoice invoice) {
		// 将信息转换称Map
		Map<String, Object> map = super.getConfig(invoice);
		if (ObjectUtils.isEmpty(map))
			return map;
		
		Map<String, String> main = new HashMap<>();
		if (!ObjectUtils.isEmpty(map.get("main"))) {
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
				if (contractCost.getCostType() != null)
					type = StringUtils.ObjectToString(contractCost.getCostType().getName());
				
				String currency = "";
				if (contractCost.getCurrency() != null)
					currency = StringUtils.ObjectToString(contractCost.getCurrency().getName());
				
				if (type.equals("Others"))
					type += " Cost";
				
				int cRole = 0;
				if (contractCost.getPaymentRole() != null)
					cRole = contractCost.getPaymentRole().getId().intValue();
				
				String symbol = "";
				if (cRole == ItemEnum.getInstance().PAYMENT_ROLE_AP.getId())
					symbol = "-"; 
				
				tmp.put("${costType}", type);
				
				tmp.put("${costCurrency}", currency);
				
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
		
		BigDecimal invoiceAmount = invoice.getAmount();
		main.put("${invoiceAmount}", NumberUtils.toString(invoiceAmount, "#0.00###"));
		
		return map;
	}
}
