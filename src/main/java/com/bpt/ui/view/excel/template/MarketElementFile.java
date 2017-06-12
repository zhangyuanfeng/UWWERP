package com.bpt.ui.view.excel.template;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.StringTokenizer;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.Ship;
import com.bpt.service.BillLadingService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceOffsetService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.view.physical.Contract.loi.template.ExcelTemplate;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Component
@Scope("prototype")
public class MarketElementFile {
	
	@Autowired
	private PriceIndexService priceComponentService;
	
	public Map<String, Object> getConfig() {
		// 将信息转换称Map
		Map<String, Object> map = new HashMap<>();

		Map<String, List<Map<String, String>>> marketElementList = new HashMap<>();
		map.put("marketElementList", marketElementList);
		
		List<Map<String, String>> marketElementTmpList = new ArrayList<>();
		marketElementList.put("marketElementList", marketElementTmpList);

		Item type = new Item();
		type.setId(ItemConstants.ITEM_Market_Index);
		
		List<PriceIndex> priceIndexList = priceComponentService.findByComponentType(type);
		if (ObjectUtils.isEmpty(priceIndexList)) 
			return map;
		
		for (PriceIndex priceIndex : priceIndexList) {
			// FOB_NB_DMTU, NB_AU_PMI 分别由 FOB_NB_62AU, NB_AU计算得到 屏蔽
			if (priceIndex.getComponentCode().toUpperCase().equals("FOB_NB_DMTU")
					|| priceIndex.getComponentCode().toUpperCase().equals("NB_AU_PMI"))
				continue ;
			
			Map<String, String> tmp = new HashMap<String, String>();
			marketElementTmpList.add(tmp);
			
			tmp.put("${componentCode}", priceIndex.getComponentCode());
			tmp.put("${componentName}", priceIndex.getComponentName());
		}
		
		return map;
	}
}
