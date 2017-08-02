package com.bpt.ui.view.physical.Contract.loi.template;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Ladingbill;
import com.bpt.entity.Loi;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;

@Component
@Scope("prototype")
public class FMGLOIBLs extends LoiTemplate {
	public FMGLOIBLs() {
		super();
	}
	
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
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("d-MMM-yyyy", Locale.ENGLISH);
		
		List<String> list = new ArrayList<>();
		
		for (Ladingbill bl : blList) {
			if (list.size() > 0) {
				list.add("");
			}
			
			String commodity = "";
			if (bl.getResource() != null && bl.getResource().getCommodity() != null)
				commodity = bl.getResource().getCommodity().getName();
			
			String uint = "";
			if (bl.getResource() != null && bl.getResource().getUint() != null)
				uint = bl.getResource().getUint().getName();
			
			String cargo = "Cargo: 		"
					+ NumberUtils.numberToString(bl.getWeight()) +" "
					+ uint +" (SAID TO WEIGH) "
					+ commodity;
			
			list.add(cargo);
			
			String blStr = "Bill of lading: 	"
					+ "BL NO "+ bl.getBlRef() +" ISSUED "
					+ (bl.getIssueDate() == null ? "" : "ON " + dateFormat.format(bl.getIssueDate())) +" "
					+ (StringUtils.isTrimEmpty(bl.getIssuedPlace()) ? "" : "AT " + bl.getIssuedPlace().toUpperCase());
			
			list.add(blStr);
			
		}
		
		main.put("${blList}", list);
		
		return main;
	}
}
