package com.bpt.ui.view.physical.Contract.loi.template;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Loi;
import com.bpt.entity.LoiDetail;
import com.bpt.entity.Ship;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.LoiDetailService;
import com.constant.ItemEnum;

@Component
@Scope("prototype")
public class LoiTemplate {
	@Autowired
	private LoiDetailService loiDetailService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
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
		
		Item nominationEvent = ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem();
		Ship vessel = null;
		
		Set<Integer> idSet = new HashSet<>();
		List<Ladingbill> blList = new Vector<>();
		
		List<LoiDetail> loiDetailList = loiDetailService.findByLoi(loi);
		for (LoiDetail loiDetail : loiDetailList ) {
			if (contractresource == null && loiDetail.getResource() != null) {
				contractresource = loiDetail.getResource();
			}
			
			if (contractresource != null) {
				List<ContractShipmentEvent> shipmentEventList = 
						contractShipmentEventService.findByContractresourceAndEventId(contractresource, nominationEvent);
				if(!ObjectUtils.isEmpty(shipmentEventList)){
					for (ContractShipmentEvent shipmentEvent : shipmentEventList) {
						if (vessel == null && shipmentEvent.getVessel() != null) {
							vessel = shipmentEvent.getVessel();
						}
					}
				}
			}
			
			List<DisportDeclaration> ddList = 
					disportDeclarationService.findByResourceCounterpartyResource(loiDetail.getResource());
			if (!ObjectUtils.isEmpty(ddList)) {
				for(DisportDeclaration dd : ddList) {
					if (dd.getPort() != null) {
						main.put("${disportDeclaration}", dd.getPort().getName());
					}
					
					List<BLDDMapping> blddList = blDDMappingService.findByDisportDeclaration(dd);
					if (!ObjectUtils.isEmpty(ddList)) {
						for(BLDDMapping bldd : blddList) {
							Ladingbill bl = bldd.getBl();
							if(bl != null){
								bl.setResource(loiDetail.getResource());
								
								if (!idSet.contains(bl.getId().intValue())) {
									idSet.add(bl.getId().intValue());
									blList.add(bl);
								}
							}
						}
					}
				}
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
		
		if (main.get("${disportDeclaration}") == null) {
			main.put("${disportDeclaration}", "");
		}
		
		main.put("blList", blList);
		
		return main;
	}
}
