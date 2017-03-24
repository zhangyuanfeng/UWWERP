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

import com.bpt.entity.Ladingbill;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.ResourceComponentService;

@Component
@Scope("prototype")
public class CertOfAnalysis {

	@Autowired
	private ResourceComponentService resourceComponentService;
	
	public Map<String, Object> getConfig(Ladingbill lb) {

		// 将信息转换称Map
		Map<String, Object> map = new HashMap<>();
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		DecimalFormat df = new DecimalFormat("###,###,###.00");

		// 主项
		Map<String, String> main = new HashMap<>();
		map.put("main", main);
		
		if (lb == null) 
			return map;
		
		if (lb.getResource() != null && lb.getResource().getCommodity() != null)
			main.put("${commodityName}", lb.getResource().getCommodity().getName());
		
		if (lb.getVessel() != null)
			main.put("${vesselName}", lb.getVessel().getName());
		
		main.put("${blRef}", lb.getBlRef());
		
		if (lb.getIssueDate() != null) {
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(lb.getIssueDate());
			
			int day = calendar.get(Calendar.DAY_OF_MONTH);
			String monthName = Month.getName(calendar.get(Calendar.MONTH));
			int year = calendar.get(Calendar.YEAR);
			
			main.put("${issueDate}", (day < 10 ? "0" : "") + day + "" + monthName + " " + year);
		}
		
		if (lb.getWeight() != null)
			main.put("${weight}", df.format(lb.getWeight()));
		else 
			main.put("${weight}", "0.00");
		
		if (lb.getLoadingPort() != null)
			main.put("${loadingPortName}", lb.getLoadingPort().getName());
		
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
