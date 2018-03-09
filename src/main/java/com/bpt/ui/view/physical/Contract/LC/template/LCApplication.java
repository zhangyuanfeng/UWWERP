package com.bpt.ui.view.physical.Contract.LC.template;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.CommodityService;
import com.bpt.service.LCResourceService;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;

@Component
@Scope("prototype")
public class LCApplication {

	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private CommodityService commodityService;
	
	public Map<String, Object> getConfig(Letterofcredit lc) {
		// 查询出合同主项的子项信息
		List<LcResourceMapping> lcResourceList = lcResourceService.findByLetterofcredit(lc);
		return getConfig(lc, lcResourceList);
	}

	public Map<String, Object> getConfig(Letterofcredit lc, List<LcResourceMapping> lcResourceList) {

		// 将信息转换称Map
		Map<String, Object> lcMap = new HashMap<>();

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		DecimalFormat df = new DecimalFormat("#.00");

		// 主项
		Map<String, String> lcMain = new HashMap<>();
		lcMap.put("main", lcMain);

		if (lc.getRequestDate() != null)
			lcMain.put("${requestDate}", sdf.format(lc.getRequestDate()));

		if (lc.getApplicant() != null) {
			lcMain.put("${applicant}", lc.getApplicant().getCompanyName());

			if (!StringUtils.isTrimEmpty(lc.getApplicant().getCompanyAddress()))
				lcMain.put("${applicantAddress}", lc.getApplicant().getCompanyAddress());
		}

		if (lc.getCounterparty() != null) {
			lcMain.put("${counterparty}", lc.getCounterparty().getCompanyName());

			if (!StringUtils.isTrimEmpty(lc.getCounterparty().getCompanyAddress()))
				lcMain.put("${counterpartyAddress}", lc.getCounterparty().getCompanyAddress());
		}

		if (lc.getAdvisingBank() != null)
			lcMain.put("${advisingBank}", lc.getAdvisingBank().getCompanyName());

		if (!StringUtils.isTrimEmpty(lc.getSightUsance()))
			lcMain.put("${sightUsance}", lc.getSightUsance());

		if (lc.getExpiryDate() != null)
			lcMain.put("${expiryDate}", sdf.format(lc.getExpiryDate()));

		if (lc.getPlaceOfExpiry() != null)
			lcMain.put("${placeOfExpiry}", lc.getPlaceOfExpiry().getName());

		if (lc.getLcAmount() != null)
			lcMain.put("${lcAmount}", df.format(lc.getLcAmount()));

		BigDecimal positive = lc.getPositiveTolerance() == null ? new BigDecimal("0") : lc.getPositiveTolerance();
		BigDecimal negative = lc.getNegativeTolerance() == null ? new BigDecimal("0") : lc.getNegativeTolerance();

		StringBuffer sb = new StringBuffer();
		if (positive == negative) {
			if (positive.compareTo( new BigDecimal("0")) > 0) {
				sb.append("+/-").append(df.format(positive));
			}
		} else {
			if (positive.compareTo( new BigDecimal("0")) > 0)
				sb.append("+").append(df.format(positive));
			if (negative.compareTo( new BigDecimal("0")) > 0)
				sb.append(positive.compareTo( new BigDecimal("0")) > 0 ? "" : "/").append("-").append(df.format(negative));
		}

		if (!sb.toString().equals(""))
			lcMain.put("${lcAmounTolerance}", sb.toString());

		if (lc.getLatestShipmentDate() != null)
			lcMain.put("${latestShipmentDate}", sdf.format(lc.getLatestShipmentDate()));

		if (!StringUtils.isTrimEmpty(lc.getPartialShipmentAllowed())) {
			if (lc.getPartialShipmentAllowed().toLowerCase().equals("yes"))
				lcMain.put("${partialShipmentAllowed}", "Yes Allowed");
			else
				lcMain.put("${partialShipmentAllowed}", "Not Allowed");
		}

		if (!StringUtils.isTrimEmpty(lc.getTranshipmentAllowed())) {
			if (lc.getTranshipmentAllowed().toLowerCase().equals("yes"))
				lcMain.put("${partialShipmentAllowed}", "Yes Allowed");
			else
				lcMain.put("${partialShipmentAllowed}", "Not Allowed");
		}

		// 资源
		List<Map<String, String>> lcResourceMapList = new ArrayList<>();
		lcMap.put("lcResourceList", lcResourceMapList);

		if (ObjectUtils.isEmpty(lcResourceList)) {
			return lcMap;
		}

		if (lcResourceList.get(0).getResource() != null && lcResourceList.get(0).getResource().getContract() != null) {
			Contract contract = lcResourceList.get(0).getResource().getContract();
			if (contract.getLoadLocation() != null)
				lcMain.put("${loadLocation}", contract.getLoadLocation().getName());
			if (contract.getUnloadLocation() != null)
				lcMain.put("${unloadLocation}", contract.getUnloadLocation().getName());
		}

		for (LcResourceMapping lcResource : lcResourceList) {
			if (lcResource.getResource() == null) {
				continue;
			}

			Contractresource resource = lcResource.getResource();

			Map<String, String> map = new HashMap<>();
			lcResourceMapList.add(map);
			Commodity commodity = commodityService.findById(resource.getCommodityId());
			if (commodity != null) {
				map.put("${commodityName}", commodity.getName());

				if (commodity.getCountry() != null)
					map.put("${commodityCountry}", commodity.getCountry().getName());
			}

			if (lcResource.getQunatity() != null)
				map.put("${resourceQunatity}", df.format(lcResource.getQunatity()));

			positive = lcResource.getPositiveTolerance() == null ? new BigDecimal("0") : lcResource.getPositiveTolerance();
			negative = lcResource.getNegativeTolerance() == null ? new BigDecimal("0")  : lcResource.getNegativeTolerance();

			sb = new StringBuffer();
			if (positive == negative) {
				if (positive.compareTo(new BigDecimal("0")) > 0) {
					sb.append("+/-").append(df.format(positive)).append("PCT");
				}
			} else {
				if (positive.compareTo(new BigDecimal("0")) > 0)
					sb.append("+").append(df.format(positive));
				if (negative.compareTo(new BigDecimal("0")) > 0)
					sb.append(positive.compareTo(new BigDecimal("0")) > 0 ? "" : "/").append("-").append(df.format(negative));

				sb.append(sb.toString().equals("") ? "" : "PCT");
			}

			if (!sb.toString().equals(""))
				lcMain.put("${resourceQunatityTolerance}", sb.toString());

			sb = new StringBuffer();
			if (lcResource.getAmount() != null) {
				if (resource.getCurrency() != null) {
					sb.append(resource.getCurrency().getName());
				}
				sb.append(df.format(lcResource.getAmount()));

				if (resource.getUint() != null) {
					sb.append("/").append(resource.getUint().getName());
				}
			}
			if (resource.getIncoterms() != null)
				sb.append(sb.toString().equals("") ? "" : " ").append(resource.getIncoterms().getName());

			if (resource.getDischargingPort() != null)
				sb.append(sb.toString().equals("") ? "" : " ").append(resource.getDischargingPort().getName());

			if (!sb.toString().equals(""))
				map.put("${provisionalPrice}", sb.toString());
		}

		return lcMap;
	}
}
