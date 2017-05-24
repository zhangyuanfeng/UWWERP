package com.bpt.ui.view.physical.Contract.Invoice.template;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.ContractInvoice;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;

@Component
@Scope("prototype")
public class InvoiceFApprove extends ApproveFile {

	public InvoiceFApprove() {
		super();
	}
	
	@SuppressWarnings("unchecked")
	public Map<String, Object> getConfig(ContractInvoice invoice) {
		// 将信息转换称Map
		Map<String, Object> map = super.getConfig(invoice);
		if (ObjectUtils.isEmpty(map))
			return map;
		
		// 主项
		Map<String, String> main = (Map<String, String>) map.get("main");

		Double amount = NumberUtils.parseDouble(main.get("${totalShipmentValue}"));
		
		String quantity = StringUtils.ObjectToString(main.get("${quantityStt}"));
		String quantityDry = StringUtils.ObjectToString(main.get("${quantityDryStt}"));
		String uint = StringUtils.ObjectToString(main.get("${uint}"));
		if (uint.toLowerCase().equals("dmt") && quantityDry.matches("^\\d+(.\\d*)?$") && NumberUtils.parseFloat(quantityDry)!=0) {
			BigDecimal price = new BigDecimal(amount);
			price = price.divide(new BigDecimal(quantityDry), 2, BigDecimal.ROUND_HALF_UP);
			
			main.put("${provisionalPrice}", price.toString());
		} else {
			if (quantity.matches("^\\d+(.\\d*)?$")  && NumberUtils.parseFloat(quantity)!=0) {
				BigDecimal price = new BigDecimal(amount);
				price = price.divide(new BigDecimal(quantity), 2, BigDecimal.ROUND_HALF_UP);
				
				main.put("${provisionalPrice}", price.toString());
			}
		}
		
		Map<String, List<Map<String, String>>> blList = (Map<String, List<Map<String, String>>>) map.get("blList");
		List<Map<String, String>> blTmpList = (List<Map<String, String>>) blList.get("blList");
		
		if (blTmpList.size() == 1) {
			Map<String, String> tmp = blTmpList.get(0);
			if (tmp.get("subiterator_name") != null 
					&& tmp.get("subiterator_name").equals("contract")) {
				map.put("blList_chemicalAnalysisList_contract", new HashMap<String, List<Map<String, String>>>());
				map.put("blList_physicalAnalysisList_contract", new HashMap<String, List<Map<String, String>>>());
				map.put("blList_quantityAnalysisList_contract", new HashMap<String, List<Map<String, String>>>());
			}
		}
		
		return map;
	}
}
