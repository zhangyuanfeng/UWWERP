package com.bpt.ui.view.physical.Contract.Event.template;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Ship;
import com.bpt.service.CommodityService;

@Component
@Scope("prototype")
public class CertFile {
	@Autowired
	private CommodityService commodityService;
	
	public Map<String, Object> getConfig(Ladingbill lb, Contractresource contractresource, Ship ship) {

		// 将信息转换称Map
		Map<String, Object> map = new HashMap<>();
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		DecimalFormat df = new DecimalFormat("###,###,###.##");

		// 主项
		Map<String, String> main = new HashMap<>();
		map.put("main", main);
		
		if (lb == null) 
			return map;
		Commodity commodity = commodityService.findById(contractresource.getCommodityId());
		if (commodity != null) {
			main.put("${commodityName}", commodity.getName().toUpperCase());
			
			if (commodity.getCountry() != null)
				main.put("${origin}", commodity.getCountry().getName().toUpperCase());
		}
		
		if (ship != null)
			main.put("${vesselName}", ship.getName());
		
		main.put("${blRef}", lb.getBlRef());
		
		if (lb.getIssueDate() != null) {
			SimpleDateFormat dateForamt = new SimpleDateFormat("d MMMM yyyy", Locale.ENGLISH);  
			
			main.put("${issueDate}", dateForamt.format(lb.getIssueDate()).toUpperCase());
		}
		
		if (lb.getWeight() != null)
			main.put("${weight}", df.format(lb.getWeight()));
		
		if (lb.getLoadingPort() != null)
			main.put("${loadingPortName}", lb.getLoadingPort().getName().toUpperCase());
		
		return map;
	}
}
