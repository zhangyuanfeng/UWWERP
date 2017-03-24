package com.bpt.ui.view.physical.Contract.Event.template;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Ship;

@Component
@Scope("prototype")
public class CertOfWeight {

	public Map<String, Object> getConfig(Ladingbill lb, Contractresource contractresource, Ship ship) {

		// 将信息转换称Map
		Map<String, Object> map = new HashMap<>();
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		DecimalFormat df = new DecimalFormat("###,###,###.00");

		// 主项
		Map<String, String> main = new HashMap<>();
		map.put("main", main);
		
		if (lb == null) 
			return map;
		
		if (contractresource.getCommodity() != null)
			main.put("${commodityName}", contractresource.getCommodity().getName());
		
		if (ship != null)
			main.put("${vesselName}", ship.getName());
		
		main.put("${blRef}", lb.getBlRef());
		
		if (lb.getIssueDate() != null) {
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(lb.getIssueDate());
			
			int day = calendar.get(Calendar.DAY_OF_MONTH);
			String monthName = Month.getName(calendar.get(Calendar.MONTH));
			int year = calendar.get(Calendar.YEAR);
			
			main.put("${issueDate}", (day < 10 ? "0" : "") + day + " " + monthName + " " + year);
		}
		
		if (lb.getWeight() != null)
			main.put("${weight}", df.format(lb.getWeight()));
		else 
			main.put("${weight}", "0.00");
		
		if (lb.getLoadingPort() != null)
			main.put("${loadingPortName}", lb.getLoadingPort().getName());
		
		return map;
	}
}
