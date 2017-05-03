package com.bpt.ui.view.physical.Contract.loi.template;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Loi;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LoiService;
import com.bpt.util.ObjectUtils;

@Component
@Scope("prototype")
public class IssueContactSheet {

	@Autowired
	private LoiService loiService;
	@Autowired
	private ContractresourceService contractresourceService;
	
	public Map<String, Object> getConfig(Loi loi) {

		// 查询出合同主项的子项信息
		List<Contractresource> resourceList = contractresourceService.findByContract(loi.getContract());

		// 将信息转换称Map
		Map<String, Object> loiMap = new HashMap<>();
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		DecimalFormat df = new DecimalFormat("#.00");

		// 主项
		Map<String, String> loiMain = new HashMap<>();
		loiMap.put("main", loiMain);
		
		// 资源
		Map<String, List<Map<String, String>>> resourceMapList = new HashMap<>();
		loiMap.put("resourceList", resourceMapList);
		
		List<Map<String, String>> resourceTmpList = new ArrayList<>();
		resourceMapList.put("resourceList", resourceTmpList);
		
		if (ObjectUtils.isEmpty(resourceList)) 
		{
			return loiMap;
		}
		
		Contract contract = null;
		if (loi.getContract() != null) {
			contract = loi.getContract();
		}
		
		loiMain.put("${contractNo}", contract.getContractId());
		
		if (contract.getCounterpartyId() != null)
			loiMain.put("${counterparty}", contract.getCounterpartyId().getCompanyName());
		
		
		if (contract.getLoadStartDate() != null && contract.getLoadEndDate() != null) {
			StringBuffer sb = new StringBuffer();
			sb.append(sdf.format(contract.getLoadStartDate()))
			.append("-").append(sdf.format(contract.getLoadEndDate()));
			
			loiMain.put("${loadingPeriod}", sb.toString());
		}
		
		StringBuffer sb_commodity = new StringBuffer();
		
		String commodityName = "";
		for (Contractresource resource : resourceList) {
			
			Map<String, String> map = new HashMap<>();
			resourceTmpList.add(map);
			
			if (resource.getCommodity() != null) {
				commodityName = resource.getCommodity().getShortName();
				
				sb_commodity.append(sb_commodity.toString().equals("") ? "" : ", ")
				.append(commodityName);
			}
		}
		
		if (!sb_commodity.toString().equals(""))
			loiMain.put("${commodityName}", sb_commodity.toString());

		return loiMap;
	}
}
