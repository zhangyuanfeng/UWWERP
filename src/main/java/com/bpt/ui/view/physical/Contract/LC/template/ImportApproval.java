package com.bpt.ui.view.physical.Contract.LC.template;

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
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.LCResourceService;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;

@Component
@Scope("prototype")
public class ImportApproval {

	@Autowired
	private LCResourceService lcResourceService;
	
	public Map<String, Object> getConfig(Letterofcredit lc) {

		// 查询出合同主项的子项信息
		List<LcResourceMapping> lcResourceList = lcResourceService.findByLetterofcredit(lc);

		// 将信息转换称Map
		Map<String, Object> lcMap = new HashMap<>();
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		DecimalFormat df = new DecimalFormat("#.00");

		// 主项
		Map<String, String> lcMain = new HashMap<>();
		lcMap.put("main", lcMain);
		
		// 资源
		List<Map<String, String>> lcResourceMapList = new ArrayList<>();
		lcMap.put("lcResourceList", lcResourceMapList);

		if (ObjectUtils.isEmpty(lcResourceList)) 
		{
			return lcMap;
		}
		
		Contract contract = null;
		if (lcResourceList.get(0).getResource() != null && lcResourceList.get(0).getResource().getContract() != null) {
			contract = lcResourceList.get(0).getResource().getContract();
		}
		
		lcMain.put("${contractNo}", contract.getContractId());
		
		if (contract.getCounterpartyId() != null)
			lcMain.put("${counterparty}", contract.getCounterpartyId().getCompanyName());
		
		if (lc.getLcAmount() != null) {
			
			StringBuffer sb = new StringBuffer();
			
			if (lc.getLcCurrency() != null)
				sb.append(lc.getLcCurrency().getName()).append(" ");
			
			sb.append(df.format(lc.getLcAmount())).append(" ");
			
			double positive = lc.getPositiveTolerance() == null ? 0D : lc.getPositiveTolerance().doubleValue();
			double negative = lc.getNegativeTolerance() == null ? 0D : lc.getNegativeTolerance().doubleValue();
			
			if (positive == negative) {
				if (positive > 0) {
					sb.append("+/-").append(df.format(positive)).append("%");
				}
			} else {
				if (positive > 0)
		    		sb.append("+").append(df.format(positive));
		    	if (negative > 0)
		    	sb.append(positive > 0 ? "" : "/")
		    	.append("-").append(df.format(negative));
		    	
		    	if (positive > 0 || negative > 0)
		    		sb.append("%");
			}
			
			lcMain.put("${issuingAmount}", sb.toString());
		}
		
		if (contract.getLoadStartDate() != null && contract.getLoadEndDate() != null) {
			StringBuffer sb = new StringBuffer();
			sb.append(sdf.format(contract.getLoadStartDate()))
			.append("-").append(sdf.format(contract.getLoadEndDate()));
			
			lcMain.put("${loadingPeriod}", sb.toString());
		}
		
		if (lc.getIssueBank() != null)
			lcMain.put("${issuingBank}", lc.getIssueBank().getCompanyName());
		
		StringBuffer sb_commodity = new StringBuffer();
		StringBuffer sb_resource = new StringBuffer();
		StringBuffer sb_qty = new StringBuffer();
		StringBuffer sb_price = new StringBuffer();
		
		String commodityName = "";
		for (LcResourceMapping lcResource : lcResourceList) {
			if (lcResource.getResource() == null) {
				continue ;
			}
			
			Contractresource resource = lcResource.getResource();
			
			Map<String, String> map = new HashMap<>();
			lcResourceMapList.add(map);
			
			if (resource.getCommodity() != null) {
				commodityName = resource.getCommodity().getShortName();
				
				sb_commodity.append(sb_commodity.toString().equals("") ? "" : ", ")
				.append(commodityName);
			}
			
			sb_resource.append(sb_resource.toString().equals("") ? "" : ", ")
			.append(resource.getResourceRef());
			
			if (!sb_qty.toString().equals("")) 
				sb_qty.append((char)10);
			
			sb_qty.append(commodityName).append(":");
			
			if (lcResource.getQunatity() != null) {
				sb_qty.append(df.format(lcResource.getQunatity()));
				if (resource.getUint() != null)
					sb_qty.append(resource.getUint().getName());
			} else {
				sb_qty.append(0);
				if (resource.getUint() != null)
					sb_qty.append(resource.getUint().getName());
			}
			
			if (!sb_price.toString().equals("")) 
				sb_price.append((char)10);
			
			sb_price.append(commodityName).append(":");
			
			if (lcResource.getProvisionalPrice() != null) {
				sb_price.append(df.format(lcResource.getProvisionalPrice()));
				if (resource.getUint() != null)
					sb_price.append("/").append(resource.getUint().getName());
			} else {
				sb_price.append(0);
				if (resource.getUint() != null)
					sb_price.append("/").append(resource.getUint().getName());
			}
		}
		
		if (!sb_commodity.toString().equals(""))
			lcMain.put("${commodityName}", sb_commodity.toString());
		
		if (!sb_resource.toString().equals(""))
			lcMain.put("${resourceNo}", sb_resource.toString());
		
		if (!sb_qty.toString().equals(""))
			lcMain.put("${issuingqunatity}", sb_qty.toString());
		
		if (!sb_price.toString().equals(""))
			lcMain.put("${issuingPrice}", sb_price.toString());

		return lcMap;
	}
}
