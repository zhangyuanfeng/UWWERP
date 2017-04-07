package com.bpt.ui.view.physical.Contract.Invoice.template;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ResourceComponentService;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Component
@Scope("prototype")
public class InvoiceADApprove extends ApproveFile {

	public InvoiceADApprove() {
		super();
	}
	
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	
	@SuppressWarnings("unchecked")
	public Map<String, Object> getConfig(ContractInvoice invoice) {

		// 将信息转换称Map
		Map<String, Object> map = super.getConfig(invoice);
		if (ObjectUtils.isEmpty(map))
			return map;
		
		Map<String, String> main = (Map<String, String>) map.get("main");
		if (ObjectUtils.isEmpty(map))
			return map;
		
		Contractresource contractresource = new Contractresource();
		List<ContractInvoiceDetail> detailList = contractInvoiceDetailService.findByContractInvoice(invoice);
		if (!ObjectUtils.isEmpty(detailList)) {
			for (ContractInvoiceDetail detail : detailList) {
				if (detail.getContractCost() == null)
					continue ;
				
				if (contractresource.getId() == null
						&& detail.getContractCost().getContractresource() != null)
					contractresource = detail.getContractCost().getContractresource();
			}
		}
		
		// Chemical Analysis
		setListConfig(ItemConstants.ITEM_COMMODITY_COMPONENT, contractresource, map, main);
		
		// Physical Analysis
		setListConfig(ItemConstants.ITEM_PHYSICAL_COMPONENT, contractresource, map, main);
		
		// Quantity Analysis
		setListConfig(ItemConstants.ITEM_QUANTITY_COMPONENT, contractresource, map, main);

		Double amount = invoice.getAmount() == null ? 0D : invoice.getAmount();
		
		String quantity = StringUtils.ObjectToString(main.get("${quantity}"));
		String quantityDry = StringUtils.ObjectToString(main.get("${quantityDry}"));
		String uint = StringUtils.ObjectToString(main.get("${uint}"));
		if (uint.toLowerCase().equals("dmt") && quantityDry.matches("^\\d+(.\\d*)?$")) {
			BigDecimal price = new BigDecimal(amount);
			price = price.divide(new BigDecimal(quantityDry), 2, BigDecimal.ROUND_HALF_UP);
			
			main.put("${provisionalPrice}", price.toString());
		} else {
			if (quantity.matches("^\\d+(.\\d*)?$")) {
				BigDecimal price = new BigDecimal(amount);
				price = price.divide(new BigDecimal(quantity), 2, BigDecimal.ROUND_HALF_UP);
				
				main.put("${provisionalPrice}", price.toString());
			}
		}
		
		return map;
	}
	
	protected void setListConfig(int componentType, Contractresource contractresource, Map<String, Object> map, Map<String, String> main) {
		if (ObjectUtils.isEmpty(map))
			return ;
		
		List<Map<String, String>> analysisList = new ArrayList<>();
		
		switch (componentType) {
		case ItemConstants.ITEM_COMMODITY_COMPONENT :
			map.put("chemicalAnalysisList", analysisList);
			break;
		case ItemConstants.ITEM_PHYSICAL_COMPONENT :
			map.put("physicalAnalysisList", analysisList);
			break;
		case ItemConstants.ITEM_QUANTITY_COMPONENT :
			break;
		default :
			return ;
		}
		
		if (contractresource == null || contractresource.getId() == null) 
			return ;
		
		Item type = new Item();
		type.setId(componentType);
		List<ResourceComponent> resourceComponentList = 
				resourceComponentService.findByContractresourceAndComponentType(contractresource, type);
		
		if (ObjectUtils.isEmpty(resourceComponentList))
			return ;
		
		List<List<Double>> arrList = new ArrayList<>();
		Map<String, Integer> count = new HashMap<>();
		Map<Integer, String> key = new HashMap<>();
		int index = 0;
		
		for (ResourceComponent component : resourceComponentList) {
			if (component.getPriceComponent() == null)
				continue;
			
			String componentName = component.getComponentName();
			
			if (StringUtils.isTrimEmpty(componentName) || !componentName.toLowerCase().equals("contract value"))
				continue;
			
			String code =  component.getPriceComponent().getComponentCode();
			double value = component.getValue() == null ? 0D : component.getValue().doubleValue();
			
			List<Double> arr = null;
			if (count.containsKey(code)) {
				arr = arrList.get(count.get(code));
			} else {
				arr = new ArrayList<Double>();
				arrList.add(arr);
				
				count.put(code, index);
				key.put(index, code);
				
				index ++;
			}
			
			arr.add(value);
		}
		
		if (ObjectUtils.isEmpty(arrList))
			return ;
		
		DecimalFormat df = new DecimalFormat("#########.000");
		
		index = 0;
		for (List<Double> arr : arrList) {
			String code =  key.get(index);
			
			BigDecimal value = average(arr);
			
			Map<String, String> tmp = new HashMap<String, String>();
			analysisList.add(tmp);
			
			switch (componentType) {
			case ItemConstants.ITEM_COMMODITY_COMPONENT :
				tmp.put("${chemicalParam}", code);
				tmp.put("${chemicalValue}", value.toString());
				if (code.toLowerCase().equals("moisture"))
					main.put("${Moisture}", value.toString());
				break;
			case ItemConstants.ITEM_PHYSICAL_COMPONENT :
				tmp.put("${physicalParam}", code);
				tmp.put("${physicalValue}", value.toString());
			case ItemConstants.ITEM_QUANTITY_COMPONENT :
				if (code.toLowerCase().equals("wmt")) {
					main.put("${quantity}", value.toString());
				} else if (code.toLowerCase().equals("dmt")) {
					main.put("${quantityDry}", value.toString());
				} 
				break;
			default :
				break ;
			}

			index ++;
		}
		
		return ;
	}
	
	/**
	 * 平均值
	 * @param arr
	 * @return
	 */
	protected BigDecimal average(List<Double> arr) {
		BigDecimal ave = new BigDecimal(0);
		
		if (ObjectUtils.isEmpty(arr))
			return ave;
		
		BigDecimal sum  = new BigDecimal(0);
		for (Double d : arr) {
			sum = sum.add(new BigDecimal(d));
		}
		
		// 精确3位小数
		ave  = sum .divide(new BigDecimal(arr.size()), 3, BigDecimal.ROUND_HALF_UP);

		return ave;
	}
}
