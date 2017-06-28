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
		
		List<Map<String, String>> list = new ArrayList<Map<String, String>>();
		Map<String, List<Map<String, String>>> blList = (Map<String, List<Map<String, String>>>) map.get("blList");
		if (!ObjectUtils.isEmpty(blList)) {
			List<Map<String, String>> blTmpList = (List<Map<String, String>>) blList.get("blList");
			if (!ObjectUtils.isEmpty(blList)) {
				if (blTmpList.size() == 1) {
					Map<String, String> tmp = blTmpList.get(0);
					if (tmp.get("subiterator_name") != null 
							&& tmp.get("subiterator_name").equals("contract")) {
						map.put("blList_chemicalAnalysisList_contract", new HashMap<String, List<Map<String, String>>>());
						map.put("blList_physicalAnalysisList_contract", new HashMap<String, List<Map<String, String>>>());
						map.put("blList_quantityAnalysisList_contract", new HashMap<String, List<Map<String, String>>>());
					
						return map;
					}
				}
				
				for (Map<String, String> tmp : blTmpList) {
					String blRef = tmp.get("${blRef}");
					
					Map<String, List<Map<String, String>>> quantityMap = 
							(Map<String, List<Map<String, String>>>) map.get("blList_quantityAnalysisList_" + blRef);
					if (!ObjectUtils.isEmpty(quantityMap)) {
						List<Map<String, String>> quantityList = 
								(List<Map<String, String>>) quantityMap.get("blList_quantityAnalysisList_" + blRef);
						if (!ObjectUtils.isEmpty(quantityList)) {
							list.addAll(quantityList);
						}
					}
				}
			}
		}
		
		BigDecimal quantity = new BigDecimal(0);
		BigDecimal quantityDry = new BigDecimal(0);
		if (!ObjectUtils.isEmpty(list)) {
			for (Map<String, String> tmp : list) {
				String quantityParam = StringUtils.ObjectToString(tmp.get("${quantityParam}"));
				if (quantityParam.toLowerCase().equals("dmt"))
					quantity = quantity
					.add(new BigDecimal(tmp.get("${quantityDryStt}")))
					.setScale(3, BigDecimal.ROUND_HALF_UP);
				else
					quantityDry = quantityDry
					.add(new BigDecimal(tmp.get("${quantityStt}")))
					.setScale(3, BigDecimal.ROUND_HALF_UP);
			}
		}
		
		main.put("${quantityStt}", quantity.toString());
		main.put("${quantityDryStt}", quantityDry.toString());
		
//		String uint = StringUtils.ObjectToString(main.get("${priceUint}"));
//		if (uint.toLowerCase().equals("dmt")) {
			if (quantityDry.compareTo(new BigDecimal(0)) > 0) {
				BigDecimal price = new BigDecimal(amount);
				price = price.divide(quantityDry, 2, BigDecimal.ROUND_HALF_UP);
				
				main.put("${unitPrice}", price.toString());
			}
//		} else {
//			if (quantity.compareTo(new BigDecimal(0)) > 0) {
//				BigDecimal price = new BigDecimal(amount);
//				price = price.divide(quantity, 2, BigDecimal.ROUND_HALF_UP);
//				
//				main.put("${unitPrice}", price.toString());
//			}
//		}
		
		return map;
	}
}
