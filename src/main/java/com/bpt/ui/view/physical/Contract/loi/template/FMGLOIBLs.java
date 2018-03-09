package com.bpt.ui.view.physical.Contract.loi.template;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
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
public class FMGLOIBLs extends LoiTemplate {
	public FMGLOIBLs() {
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
		
		Collections.sort(blList, new Comparator<Ladingbill>(){  
            /*  
             * int compare(Ladingbill bl1, Ladingbill bl2) 返回一个基本类型的整型，  
             * 返回负数表示：bl1 小于bl2，  
             * 返回0 表示：bl1和bl2相等，  
             * 返回正数表示：bl1大于bl2。  
             */  
			public int compare(Ladingbill bl1, Ladingbill bl2) {
				return compareLadingbill(bl1, bl2);
			}
        }); 
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("d-MMM-yyyy", Locale.ENGLISH);
		
		List<String> list = new ArrayList<>();
		
		for (Ladingbill bl : blList) {
			if (list.size() > 0) {
				list.add("");
			}
			
			String commodity = "";
			if (bl.getResource() != null && bl.getResource().getCommodityId() != null)
				commodity = commodityService.findById(bl.getResource().getCommodityId()).getName();
			
			String uint = "";
			if (bl.getResource() != null && bl.getResource().getUint() != null)
				uint = bl.getResource().getUint().getName();
			
			String cargo = "Cargo: 		"
					+ NumberUtils.numberToString(bl.getWeight()) +" "
					+ uint +" (SAID TO WEIGH) "
					+ commodity;
			
			list.add(cargo);
			
			String blStr = "Bill of lading: 	"
					+ "BL NO "+ (StringUtils.isTrimEmpty(bl.getBlRef()) ? bl.getId() : bl.getBlRef()) +" ISSUED "
					+ (bl.getIssueDate() == null ? "" : "ON " + dateFormat.format(bl.getIssueDate())) +" "
					+ (StringUtils.isTrimEmpty(bl.getIssuedPlace()) ? "" : "AT " + bl.getIssuedPlace().toUpperCase());
			
			list.add(blStr);
			
		}
		
		main.put("${blList}", list);
		
		return main;
	}
	
	private int compareLadingbill(Ladingbill bl1, Ladingbill bl2) {
		if (bl1 == null && bl2 == null) {
			return 0;
		}

		if (bl1 == null) {
			return -1;
		}

		if (bl2 == null) {
			return 1;
		}
		
		if (bl1.getBlRef() == null && bl2.getBlRef() == null) {
			return compareId(bl1.getId(), bl2.getId());
		}
		
		if (bl1.getBlRef() == null) {
			return -1;
		}

		if (bl2.getBlRef() == null) {
			return 1;
		}

		int iResult = bl1.getBlRef().compareTo(bl2.getBlRef());
		
		if (iResult == 0) {
			return compareId(bl1.getId(), bl2.getId());
		}
		
		return iResult;
	}
	
	private int compareId(int bl1Id, int bl2Id) {
		if (bl1Id < bl2Id) {
			return -1;
		}
		
		if (bl1Id == bl2Id) {
			return 0;
		}
			
		return -1;	
	}
}
