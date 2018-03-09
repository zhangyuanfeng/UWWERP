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
import com.bpt.util.StringUtils;

@Component
@Scope("prototype")
public class FMGLOIBL extends LoiTemplate {
	public FMGLOIBL() {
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
			main.put("${weight}", "");
			main.put("${uint}", "");
			main.put("${commodity}", "");
			
			main.put("${blRef}", "");
			main.put("${issueDate}", "");
			main.put("${loadingPort}", "");
		} else {
			SimpleDateFormat dateFormat = new SimpleDateFormat("d-MMM-yyyy", Locale.ENGLISH);
			
			for (Ladingbill bl : blList) {
				main.put("${weight}", NumberUtils.numberToString(bl.getWeight()));
				
				if (bl.getResource() != null && bl.getResource().getUint() != null)
					main.put("${uint}", bl.getResource().getUint().getName());
				else
					main.put("${uint}", "");
				
				if (bl.getResource() != null && bl.getResource().getCommodityId() != null)
					main.put("${commodity}", commodityService.findById(bl.getResource().getCommodityId()).getName());
				else
					main.put("${commodity}", "");
				
				main.put("${blRef}", bl.getBlRef());
				
				main.put("${issueDate}", bl.getIssueDate() == null ? "" : dateFormat.format(bl.getIssueDate()));
				main.put("${issuedPlace}", StringUtils.ObjectToString(bl.getIssuedPlace()).toUpperCase());
			}
		}
		
		return main;
	}
}
