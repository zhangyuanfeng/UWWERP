package com.bpt.ui.view.physical.Contract.LandBilling.template;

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

import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferMapping;
import com.bpt.entity.Commodity;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BLTransferMappingService;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class BLConfirmationReceipt {

	@Autowired	
	private BLResourceMappingService blResourceMappingService;
	@Autowired
    private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private CommodityService commodityService;
	
	public Map<String, Object> getConfig(Contract contract) {
		// 将信息转换称Map
		Map<String, Object> main = new HashMap<>();
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("d MMM yyyy", Locale.ENGLISH);
		
		main.put("${createDate}", dateFormat.format(new Date()));
		
		if (contract != null && contract.getCounterpartyId() != null)
			main.put("${counterparty}", contract.getCounterpartyId().getCompanyName());
		else
			main.put("${counterparty}", "");
		
		main.put("${sendDate}", "");
		

		main.put("${dhlNo}", "");
		
		if (contract.getOperationUserId() != null) {
			String operationUser = StringUtils.ObjectToString(contract.getOperationUserId().getFirstname());
			operationUser += StringUtils.ObjectToString(contract.getOperationUserId().getLastname());
			main.put("${operationUser}", operationUser);
		}
		else
			main.put("${operationUser}", "");
		
		// 设置船信息
        Item eventType = new Item();
        eventType.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
		
		List<BLResourceMapping> mapList = blResourceMappingService.findByContract(contract);
		
		if (ObjectUtils.isEmpty(mapList)) {
			main.put("${blList}", "");
			return main;
		}
		
		List<String[]> blList = new ArrayList<>();
		
		String[] arr = new String[6];
		arr[0] = "1000";
		arr[1] = "2000";
		arr[2] = "2000";
		arr[3] = "2000";
		arr[4] = "1000";
		arr[5] = "1000";
		
		blList.add(arr);
		
		arr = new String[6];
		arr[0] = StringConstants.LADING_BILL_REF;
		arr[1] = StringConstants.RESOURCE_REF;
		arr[2] = StringConstants.COMMODITY;
		arr[3] = StringConstants.Vessel;
		arr[4] = StringConstants.ISSUE_DATE;
		arr[5] = StringConstants.BL_WEIGHT;
		
		blList.add(arr);
		
		SimpleDateFormat sDdateFormat = new SimpleDateFormat("yyyy-MM-dd");
		
		for (BLResourceMapping mapping : mapList) {
			if (mapping.getBl() == null) 
				continue;
			
			arr = new String[6];
			
			arr[0] = mapping.getBl().getBlRef();
			
			Contractresource contractResource = mapping.getContractResource();
			
			if (contractResource == null) {
				arr[1] = "";
				arr[2] = "";
				arr[3] = "";
			} else {
				if(contractResource.getCounterpartyResource()!=null)
					arr[1] = contractResource.getCounterpartyResource().getResourceRef();
				else
					arr[1] = contractResource.getResourceRef();
				arr[2] = "";
				Commodity commodity = commodityService.findById(contractResource.getCommodityId());
				if (commodity != null)
					arr[2] = commodity.getName();
				
				arr[3] = "";
				
				List<ContractShipmentEvent> events = 
	                    contractShipmentEventService.findByContractresourceAndEventId(contractResource, eventType);
	            
	            if (!ObjectUtils.isEmpty(events)) {
	                for (ContractShipmentEvent event : events) {
	                    if (event.getVessel() != null) {
	                    	arr[3] = event.getVessel().getName();
	                        break;
	                    }
	                }
	            }
			}
			
			arr[4] = "";
			if (mapping.getBl().getIssueDate() != null)
				arr[4] = sDdateFormat.format(mapping.getBl().getIssueDate());
			
			arr[5] = NumberUtils.toString(mapping.getBl().getWeight(), true);
			
			blList.add(arr);
		}
		
		main.put("${blList}", blList);
		
		return main;
	}
}
