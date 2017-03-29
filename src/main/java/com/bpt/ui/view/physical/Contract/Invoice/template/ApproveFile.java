package com.bpt.ui.view.physical.Contract.Invoice.template;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.Ship;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceOffsetService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ResourceComponentService;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Component
@Scope("prototype")
public class ApproveFile {
	
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private BLResourceMappingService blResourceMappingService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private ContractInvoiceOffsetService contractInvoiceOffsetService;
	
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
		
		Contractresource contractresource = new Contractresource();
		List<ContractInvoiceDetail> detailList = contractInvoiceDetailService.findByContractInvoice(invoice);
		if (!ObjectUtils.isEmpty(detailList)) {
			if (detailList.get(0).getContractCost() != null)
				contractresource = detailList.get(0).getContractCost().getContractresource();
		}
		
		// 设置船信息
		Item eventType = new Item();
		eventType.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
		List<ContractShipmentEvent> events = 
				contractShipmentEventService.findByContractresourceAndEventId(contractresource, eventType);
		Ship ship = new Ship();
		for (ContractShipmentEvent event : events) {
			if (event.getVessel() != null) {
				ship = event.getVessel();
				break;
			}
		}
		
		main.put("${vesselName}", StringUtils.ObjectToString(ship.getName()));
		
		if (contractresource.getContract() != null) {
			main.put("${contractRef}", StringUtils.ObjectToString(contractresource.getContract().getContractId()));
		}
		
		if (invoice.getLc() != null)
			main.put("${lcRef}", StringUtils.ObjectToString(invoice.getLc().getLcReference()));
		
		Ladingbill BL = new Ladingbill();
		List<Ladingbill> blList = blResourceMappingService.findBLByResource(contractresource);
		if (!ObjectUtils.isEmpty(blList))
			BL = blList.get(0);
		
		main.put("${blRef}", StringUtils.ObjectToString(BL.getBlRef()));
		
		if (BL.getIssueDate() != null) {
			SimpleDateFormat d = new SimpleDateFormat("d MMM yyyy", Locale.ENGLISH);
			main.put("${blDate}", d.format(BL.getIssueDate()));
		}
		
		if (BL.getLoadingPort() != null)
			main.put("${loadingPort}", StringUtils.ObjectToString(BL.getLoadingPort().getName()));
		
		if (BL.getDischargePort() != null)
			main.put("${dischargePort}", StringUtils.ObjectToString(BL.getDischargePort().getName()));
		
		Commodity commodity = new Commodity();
		if (contractresource.getCommodity() != null)
			commodity =  contractresource.getCommodity();
		
		main.put("${commodityName}", StringUtils.ObjectToString(commodity.getName()));
		
		if (commodity.getCountry() != null)
			main.put("${origin}", StringUtils.ObjectToString(commodity.getCountry().getName()));
		
		// Chemical Analysis
		setListConfig(ItemConstants.ITEM_COMMODITY_COMPONENT, BL, map, main);
		
		// Physical Analysis
		setListConfig(ItemConstants.ITEM_PHYSICAL_COMPONENT, BL, map, main);
		
		// Quantity Analysis
		setListConfig(ItemConstants.ITEM_QUANTITY_COMPONENT, BL, map, main);

		if (invoice.getCurrency() != null)
			main.put("${currency}", invoice.getCurrency().getName());
		else if (contractresource.getCurrency() != null)
			main.put("${currency}", contractresource.getCurrency().getName());
		
		main.put("${provisionalPrice}", "");
		
		if (contractresource.getUint() != null)
			main.put("${uint}", contractresource.getUint().getName());
		
		if (contractresource.getIncoterms() != null) {
			switch (contractresource.getIncoterms().getName()) {
			case "FOB" :
				main.put("${incoterms}", contractresource.getIncoterms().getName());
				break;
			case "CFR" :
				main.put("${incoterms}", contractresource.getIncoterms().getName() + " " + map.get("${dischargePort}"));
				break;
			case "CIF" :
				main.put("${incoterms}", contractresource.getIncoterms().getName() + " " + map.get("${dischargePort}"));
				break;
			default :
				break ;
			}
		}
		
		Double amount = invoice.getAmount() == null ? 0D : invoice.getAmount();
		main.put("${grossValue}", df.format(amount));
		
		String quantity = StringUtils.ObjectToString(main.get("${quantity}"));
		if (quantity.matches("^\\d+(.\\d*)?$")) {
			BigDecimal price = new BigDecimal(amount);
			price = price.divide(new BigDecimal(quantity), 2, BigDecimal.ROUND_HALF_UP);
			
			main.put("${provisionalPrice}", price.toString());
		}
		
		// Offset Invoice
		List<Map<String, String>> offsetInvoiceList = new ArrayList<>();
		map.put("offsetInvoiceList", offsetInvoiceList);
		
		BigDecimal balanceAmount = new BigDecimal(0);
		if (quantity.matches("^\\d+(.\\d*)?$"))
			balanceAmount = new BigDecimal(quantity);
		
		List<ContractInvoiceOffset> offsetList = contractInvoiceOffsetService.findByContractInvoice(invoice);
		if (!ObjectUtils.isEmpty(offsetList))
			return map;
				
		for (ContractInvoiceOffset offset :offsetList) {
			if (offset.getLinkContractInvoice() == null)
				continue ;
			
			ContractInvoice link = offset.getLinkContractInvoice();
			
			String type = link.getInvoiceType() == null ? "" : "Less " + link.getInvoiceType();
			Double amountLess = link.getAmount() == null ? 0D : link.getAmount();
			
			Map<String, String> tmp = new HashMap<String, String>();
			offsetInvoiceList.add(tmp);
			
			tmp.put("${offsetInvoiceRef}", type + StringUtils.ObjectToString(link.getInvoiceRef()));
			tmp.put("${offsetInvoiceValue}", df.format(amountLess));
			
			balanceAmount = balanceAmount.subtract(new BigDecimal(amountLess));
		}
		
		main.put("${balanceAmount}", balanceAmount.toString());
		
		return map;
	}
	
	protected void setListConfig(int componentType, Ladingbill BL, Map<String, Object> map, Map<String, String> main) {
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
		
		if (BL == null || BL.getId() == null) 
			return ;
		
		Item type = new Item();
		type.setId(componentType);
		List<ResourceComponent> resourceComponentList = resourceComponentService.findByBlAndComponentType(BL, type);
		
		if (ObjectUtils.isEmpty(resourceComponentList))
			return ;
		
		List<List<Double>> arrList = new ArrayList<>();
		List<List<Integer>> mrkList = new ArrayList<>();
		Map<String, Integer> count = new HashMap<>();
		Map<Integer, String> key = new HashMap<>();
		int index = 0;
		
		for (ResourceComponent component : resourceComponentList) {
			if (component.getPriceComponent() == null)
				continue;
			
			String componentName = component.getComponentName();
			StringTokenizer st = new StringTokenizer(componentName, "|"); 	
    		Vector<String> elements = new Vector<>();
    		while( st.hasMoreElements() ){
    		    elements.addElement(st.nextToken().trim());
    		}
			
			int mark = 0;
			
			if(elements.size() >= 3) {
				String flag = (String) elements.get(1);
				if(flag.equals("Load")){
					mark = 1;
				}
				
				if(flag.equals("Disport")){	
					mark = 2;
				}
			}
			
			if(elements.size() == 2){
				mark = 3;
			}
			
			if (mark == 0)
				continue;
			
			String code =  component.getPriceComponent().getComponentCode();
			double value = component.getValue() == null ? 0D : component.getValue().doubleValue();
			
			List<Double> arr = null;
			List<Integer> mrk = null;
			if (count.containsKey(code)) {
				arr = arrList.get(count.get(code));
				mrk = mrkList.get(count.get(code));
			} else {
				arr = new ArrayList<Double>();
				arrList.add(arr);
				mrk = new ArrayList<Integer>();
				mrkList.add(mrk);
				
				count.put(code, index);
				key.put(index, code);
			}
			
			index ++;
			
			arr.add(value);
			mrk.add(mark);
		}
		
		if (ObjectUtils.isEmpty(arrList) || ObjectUtils.isEmpty(mrkList) || arrList.size() != mrkList.size())
			return ;
		
		DecimalFormat df = new DecimalFormat("#########.000");
		
		index = 0;
		for (List<Double> arr : arrList) {
			String code =  key.get(index);
			List<Integer> mrk = mrkList.get(count.get(code));
			
			if (ObjectUtils.isEmpty(mrk) || arr.size() != mrk.size()) 
				continue;
			
			BigDecimal[] value = average(arr, mrk);
			if (ObjectUtils.isEmpty(value) || value.length < 3)
				continue;
			
			Map<String, String> tmp = new HashMap<String, String>();
			analysisList.add(tmp);
			
			switch (componentType) {
			case ItemConstants.ITEM_COMMODITY_COMPONENT :
				tmp.put("${chemicalParam}", code);
				tmp.put("${chemicalValue}", value[0].toString());
				tmp.put("${chemicalValueCIQ}", value[1].toString());
				tmp.put("${chemicalValueStt}", value[2].toString());
				if (code.toLowerCase().equals("moisture"))
					main.put("${Moisture}", value[0].toString());
				break;
			case ItemConstants.ITEM_PHYSICAL_COMPONENT :
				tmp.put("${physicalParam}", code);
				tmp.put("${physicalValue}", value[0].toString());
				tmp.put("${physicalValueCIQ}", value[1].toString());
				tmp.put("${physicalValueStt}", value[2].toString());
			case ItemConstants.ITEM_QUANTITY_COMPONENT :
				if (code.toLowerCase().equals("wmt")) {
					main.put("${quantity}", value[0].toString());
					main.put("${quantityCIQ}", value[1].toString());
					main.put("${quantityStt}", value[2].toString());
				} else if (code.toLowerCase().equals("dmt")) {
					main.put("${quantityDry}", value[0].toString());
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
	 * @param mrk
	 * @return
	 */
	protected BigDecimal[] average(List<Double> arr, List<Integer> mrk) {
		BigDecimal aveLP = new BigDecimal(0);
		BigDecimal aveCIQ = new BigDecimal(0);
		BigDecimal aveStt = new BigDecimal(0);
		
		if (ObjectUtils.isEmpty(arr) || ObjectUtils.isEmpty(mrk) || arr.size() != mrk.size())
			return new BigDecimal[]{aveLP, aveCIQ, aveStt};
		
		BigDecimal sumLP = new BigDecimal(0);
		int countLP  = 0;
		BigDecimal sumCIQ = new BigDecimal(0);
		int countCIQ  = 0;
		BigDecimal sumStt = new BigDecimal(0);
		int countStt  = 0;
		for (int i = 0; i < arr.size(); i ++) {
			switch (mrk.get(i)) {
			case 1 :
				sumLP = sumLP.add(new BigDecimal(arr.get(i)));
				countLP ++;
				break;
			case 2 :
				sumCIQ = sumCIQ.add(new BigDecimal(arr.get(i)));
				countCIQ ++;
				break;
			case 3 :
				sumStt = sumStt.add(new BigDecimal(arr.get(i)));
				countStt ++;
				break;
			default :
				break ;
			}
			
		}
		
		// 精确3位小数
		aveLP = sumLP.divide(new BigDecimal(countLP), 3, BigDecimal.ROUND_HALF_UP);
		aveCIQ = sumCIQ.divide(new BigDecimal(countCIQ), 3, BigDecimal.ROUND_HALF_UP);
		aveStt = sumStt.divide(new BigDecimal(countStt), 3, BigDecimal.ROUND_HALF_UP);

		return new BigDecimal[]{aveLP, aveCIQ, aveStt};
	}
}
