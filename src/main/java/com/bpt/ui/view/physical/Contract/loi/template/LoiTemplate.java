package com.bpt.ui.view.physical.Contract.loi.template;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Loi;
import com.bpt.entity.LoiDetail;
import com.bpt.entity.Port;
import com.bpt.entity.Ship;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.LoiDetailService;

@Component
@Scope("prototype")
public class LoiTemplate {
	@Autowired
	private LoiDetailService loiDetailService;
	@Autowired
	private DisportDeclarationService disportDeclarationService;
	@Autowired
	private BLDDMappingService blDDMappingService;
	
	public Map<String, Object> getConfig(Loi loi) {
		// 将信息转换称Map
		Map<String, Object> main = new HashMap<>();
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("d MMM yyyy", Locale.ENGLISH);
		
		main.put("${date}", dateFormat.format(new Date()));
		
		Contractresource contractresource = null;
		Ship vessel = null;
		
		List<Ladingbill> blList = new ArrayList<>();
		
		List<LoiDetail> loiDetailList = loiDetailService.findByLoi(loi);
		for (LoiDetail loiDetail : loiDetailList ) {
			if (contractresource == null && loiDetail.getResource() != null) {
				contractresource = loiDetail.getResource();
			}
			if (vessel == null && loiDetail.getVessel() != null) {
				vessel = loiDetail.getVessel();
			}
			
			Port disport = loiDetail.getDisport();
			
			List<DisportDeclaration> ddList = 
					disportDeclarationService.findByResourceCounterpartyResource(contractresource);
			if (!ObjectUtils.isEmpty(ddList)) {
				for(DisportDeclaration dd : ddList) {
					if (dd.getPort() != null) {
						main.put("${disportDeclaration} ", dd.getPort().getName());
					} else {
						main.put("${disportDeclaration} ", "");
					}
					
					List<BLDDMapping> blddList = blDDMappingService.findByDisportDeclaration(dd);
					if (!ObjectUtils.isEmpty(ddList)) {
						for(BLDDMapping bldd : blddList) {
							Ladingbill bl = bldd.getBl();
							if(bl != null){
								blList.add(bl);
							}
						}
					}
				}
			} else {
				main.put("${disportDeclaration} ", "");
			}
		}
		
		if (vessel != null) {
			main.put("${vessel}", vessel.getName());
		} else {
			main.put("${vessel}", "");
		}
		if (contractresource != null) {
			if (contractresource.getLoadPort() != null)
				main.put("${loadport}", contractresource.getLoadPort().getName());
			else
				main.put("${loadport}", "");
			
			if (contractresource.getDischargingPort() != null)
				main.put("${disport}", contractresource.getDischargingPort().getName());
			else
				main.put("${disport}", "");
		} else {
			main.put("${loadport}", "");
			main.put("${disport}", "");
		}
		
		main.put("${blList}", blList);
		
		return main;
	}
}
