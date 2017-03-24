package com.bpt.ui.view.physical.Contract.Event.template;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.Ship;
import com.bpt.service.ResourceComponentService;

@Component
@Scope("prototype")
public class CertOfAnalysis extends CertOfWeight {
	
	public CertOfAnalysis () {
		super();
	}

	@Autowired
	private ResourceComponentService resourceComponentService;
	
	@SuppressWarnings("unchecked")
	public Map<String, Object> getConfig(Ladingbill lb, Contractresource contractresource, Ship ship) {

		// 将信息转换称Map
		Map<String, Object> map = super.getConfig(lb, contractresource, ship);
		
		DecimalFormat df = new DecimalFormat("###,###,###.00");
		
		Map<String, String> main = (Map<String, String>) map.get("main");
		// 查询composition
		List<ResourceComponent> resourceComponentList = resourceComponentService.findByBlAndNullDd(lb);
		if (ObjectUtils.isEmpty(resourceComponentList))
			return map;
		
		for (ResourceComponent component : resourceComponentList) {
			if (component.getPriceComponent() == null)
				continue;
			
			double value = component.getValue() == null ? 0D : component.getValue().doubleValue();
			
			main.put("${"+ component.getPriceComponent().getComponentCode() +"}", df.format(value));
		}
		
		return map;
	}
}
