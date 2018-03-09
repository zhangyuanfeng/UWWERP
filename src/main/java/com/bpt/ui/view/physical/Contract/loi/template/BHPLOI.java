package com.bpt.ui.view.physical.Contract.loi.template;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Ladingbill;
import com.bpt.entity.Loi;
import com.bpt.service.CommodityService;
import com.bpt.util.NumberUtils;

@Component
@Scope("prototype")
public class BHPLOI extends LoiTemplate {
	public BHPLOI() {
		super();
	}
	
	@Autowired
	private CommodityService commodityService;
	
	@SuppressWarnings("unchecked")
	public Map<String, Object> getConfig(Loi loi) {
		// 将信息转换称Map
		Map<String, Object> main = super.getConfig(loi);
		if (ObjectUtils.isEmpty(main))
			return main;
		
		List<Ladingbill> blList = (List<Ladingbill>) main.get("blList");
		main.remove("blList");
		
		if (ObjectUtils.isEmpty(blList)) {
			main.put("${blList}", "");
			return main;
		}
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d yyyy", Locale.ENGLISH);
		
		List<String> cargos = new ArrayList<>();
		List<String> bls = new ArrayList<>();
		
		for (Ladingbill bl : blList) {
			String commodity = "";
			if (bl.getResource() != null && bl.getResource().getCommodityId() != null)
				commodity = commodityService.findById(bl.getResource().getCommodityId()).getName();
			
			String uint = "";
			if (bl.getResource() != null && bl.getResource().getUint() != null)
				uint = bl.getResource().getUint().getName();
			
			String cargo = "B/L NO. "+ bl.getBlRef() +": "
					+ commodity +" SAID TO WEIGH "
					+ NumberUtils.numberToString(bl.getWeight()) +" "
					+ uint;
			
			cargos.add(cargo);
			
			String blStr = "B/L NO. "+ bl.getBlRef() +" issued at "
					+ (bl.getLoadingPort() == null ? "" : bl.getLoadingPort().getName()) +" "
					+ (bl.getIssueDate() == null ? "" : "on " + dateFormat.format(bl.getIssueDate()));
			
			bls.add(blStr);
		}
		
		List<String> list = new ArrayList<>();
		main.put("${blList}", list);
		
		list.add("Cargo: ");
		list.addAll(cargos);
		list.add("");
		list.add("Bills of Lading: ");
		list.addAll(bls);
		
		return main;
	}
}
