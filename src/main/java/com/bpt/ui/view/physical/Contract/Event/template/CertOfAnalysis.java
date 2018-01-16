package com.bpt.ui.view.physical.Contract.Event.template;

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

import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.Ship;
import com.bpt.service.ResourceComponentService;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Component
@Scope("prototype")
public class CertOfAnalysis extends CertFile {
	
	public CertOfAnalysis () {
		super();
	}

	@Autowired
	private ResourceComponentService resourceComponentService;
	
	public Map<String, Object> getConfig(Ladingbill lb, Contractresource contractresource, Ship ship) {

		// 将信息转换称Map
		Map<String, Object> map = super.getConfig(lb, contractresource, ship);
		if (ObjectUtils.isEmpty(map))
			return map;
		
		// Chemical Analysis
		setListConfig(ItemConstants.ITEM_COMMODITY_COMPONENT, lb, map);
		
		// Physical Analysis
		setListConfig(ItemConstants.ITEM_PHYSICAL_COMPONENT, lb, map);
		
		return map;
	}
	
	protected void setListConfig(int componentType, Ladingbill BL, Map<String, Object> map) {
		if (ObjectUtils.isEmpty(map))
			return ;
		
		String currentName = "";
		Map<String, List<Map<String, String>>> analysisList = new HashMap<>();
		
		switch (componentType) {
		case ItemConstants.ITEM_COMMODITY_COMPONENT :
			currentName = "chemicalAnalysisList";
			analysisList.put(currentName,  new ArrayList<Map<String, String>>());
			break;
		case ItemConstants.ITEM_PHYSICAL_COMPONENT :
			currentName = "physicalAnalysisList";
			analysisList.put(currentName,  new ArrayList<Map<String, String>>());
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
		
		List<List<BigDecimal>> arrList = new ArrayList<>();
		Map<String, Integer> count = new HashMap<>();
		Map<Integer, String> key = new HashMap<>();
		int index = 0;
		
		for (ResourceComponent component : resourceComponentList) {
			if (component.getPriceComponent() == null)
				continue;
			
			String componentName = component.getComponentValueStage();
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
			}
			
			if (mark == 0)
				continue;
			
			String code =  StringUtils.isTrimEmpty(component.getPriceComponent().getComponentFullName()) ? 
					 component.getPriceComponent().getComponentName() : component.getPriceComponent().getComponentFullName();
			BigDecimal value = component.getValue() == null ? new BigDecimal("0") : component.getValue();
			
			List<BigDecimal> arr = null;
			if (count.containsKey(code)) {
				arr = arrList.get(count.get(code));
			} else {
				arr = new ArrayList<BigDecimal>();
				arrList.add(arr);
				
				count.put(code, index);
				key.put(index, code);
			}
			
			index ++;
			
			arr.add(value);
		}
		
		if (ObjectUtils.isEmpty(arrList))
			return ;
		
		DecimalFormat df = new DecimalFormat("#########.###");
		
		index = 0;
		for (List<BigDecimal> arr : arrList) {
			String code =  key.get(index);
			
			BigDecimal value = average(arr);
			
			List<Map<String, String>> list = analysisList.get(currentName);
			Map<String, String> tmp = new HashMap<String, String>();
			list.add(tmp);
			
			switch (componentType) {
			case ItemConstants.ITEM_COMMODITY_COMPONENT :
				tmp.put("${chemicalParam}", code);
				tmp.put("${chemicalValue}", df.format(value));
				break;
			case ItemConstants.ITEM_PHYSICAL_COMPONENT :
				tmp.put("${physicalParam}", code);
				tmp.put("${physicalValue}", df.format(value));
			case ItemConstants.ITEM_QUANTITY_COMPONENT :
				break;
			default :
				break ;
			}

			index ++;
		}
		
		map.putAll(analysisList);
		
		return ;
	}
	
	/**
	 * 平均值
	 * @param arr
	 * @return
	 */
	protected BigDecimal average(List<BigDecimal> arr) {
		BigDecimal ave = new BigDecimal(0);
		
		if (ObjectUtils.isEmpty(arr))
			return ave;
		
		BigDecimal sum  = new BigDecimal(0);
		int count = 0;
		for (int i = 0; i < arr.size(); i ++) {
			sum = sum.add(arr.get(i));
			count ++;			
		}
		
		// 精确3位小数
		ave  = sum .divide(new BigDecimal(count ), 3, BigDecimal.ROUND_HALF_UP);

		return ave;
	}
}
