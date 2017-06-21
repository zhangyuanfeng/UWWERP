package com.bpt.ui.view.physical.Contract.loi.template;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Loi;

@Component
@Scope("prototype")
public class IssueContactExcelSheet {
	@Autowired
	private IssueContactSheet issueContactSheet;
	
	public Map<String, Object> getConfig(Loi loi) {
		// 将信息转换称Map
		Map<String, Object> map = new HashMap<>();
		
		Map<String, String> loiMain = issueContactSheet.getConfig(loi);
		
		map.put("main", loiMain);
		
		return map;
	}
}