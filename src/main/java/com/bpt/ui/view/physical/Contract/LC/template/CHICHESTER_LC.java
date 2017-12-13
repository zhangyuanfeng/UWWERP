package com.bpt.ui.view.physical.Contract.LC.template;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;

import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricVariableInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.LCResourceService;
import com.bpt.service.ResourceComponentService;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Component
@Scope("prototype")
public class CHICHESTER_LC {


	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private ResourceComponentService resourceComponentService;

	public Map<String, Object> getConfig(Letterofcredit lc) {
		// 查询出合同主项的子项信息
		List<LcResourceMapping> lcResourceList = lcResourceService.findByLetterofcredit(lc);
		return getConfig(lc, lcResourceList);
	}

	public Map<String, Object> getConfig(Letterofcredit lc, List<LcResourceMapping> lcResourceList) {

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		DecimalFormat df = new DecimalFormat("#############.00###");

		// 将信息转换称Map
		Map<String, Object> lcMain = new HashMap<>();
		if (ObjectUtils.isEmpty(lcResourceList)) {
			return lcMain;
		}

		StringBuffer sb_commodity = new StringBuffer();
		StringBuffer sb_qty = new StringBuffer();
		StringBuffer sb_lcPrice = new StringBuffer();

		// 设置船信息
		Item eventType = new Item();
		eventType.setId(ItemConstants.ITEM_VESSEL_NOMINATION);

		Contract contract = new Contract();
		Contractresource contractresource = new Contractresource();

		for (LcResourceMapping lcResource : lcResourceList) {
			if (lcResource.getResource() == null) {
				continue;
			}

			Contractresource resource = lcResource.getResource();

			if (contractresource.getId() == null) {
				contractresource = lcResource.getResource();
			}

			if (contract.getId() == null) {
				contract = resource.getContract();
			}

			String commodityName = "";
			if (resource.getCommodity() != null) {
				commodityName = resource.getCommodity().getShortName();

				sb_commodity.append(sb_commodity.toString().equals("") ? "" : ", ").append(commodityName);
			}

//			String uint = "WMT";
//			if (resource.getUint() != null) {
//				uint = resource.getUint().getName();
//			}

			if (sb_qty.length() > 0)
				sb_qty.append(", ");

			sb_qty.append(NumberUtils.toString(lcResource.getQunatity(), true));
//			sb_qty.append(uint);

//			String currency = "USD";
//			if (resource.getCurrency() != null) {
//				currency = resource.getCurrency().getName();
//			}

			String uintSettlement = "DMT";
			if (resource.getPriceUint() != null) {
				uintSettlement = resource.getPriceUint().getName();
			}

			if (sb_lcPrice.length() > 0)
				sb_lcPrice.append(", ");

			sb_lcPrice.append(NumberUtils.toString(lcResource.getProvisionalPrice(), true));
//			sb_lcPrice.append(currency).append("/").append(uintSettlement);
		}

		lcMain.put("${contractNo}", StringUtils.ObjectToString(contract.getContractId()));

		if (contract.getCounterpartyId() != null) {
			lcMain.put("${counterparty}", contract.getCounterpartyId().getCompanyName());
		} else {
			lcMain.put("${counterparty}", "");
		}

		String lcCurrency = "USD";
		if (lc.getLcCurrency() != null) {
			lcCurrency = lc.getLcCurrency().getName();
		}

		if (lc.getLcAmount() != null) {

			StringBuffer sb = new StringBuffer();

			sb.append(lcCurrency).append(" ");

			sb.append(df.format(lc.getLcAmount())).append(" ");

			BigDecimal positive = lc.getPositiveTolerance() == null ? new BigDecimal("0") : lc.getPositiveTolerance();
			BigDecimal negative = lc.getNegativeTolerance() == null ?  new BigDecimal("0") : lc.getNegativeTolerance();

			if (positive == negative) {
				if (positive.compareTo(new BigDecimal("0")) > 0) {
					sb.append("+/-").append(df.format(positive)).append("%");
				}
			} else {
				if (positive.compareTo(new BigDecimal("0")) > 0)
					sb.append("+").append(df.format(positive));
				if (negative.compareTo(new BigDecimal("0")) > 0)
					sb.append(positive.compareTo(new BigDecimal("0")) > 0 ? "" : "/").append("-").append(df.format(negative));

				if (positive.compareTo(new BigDecimal("0")) > 0 || negative.compareTo(new BigDecimal("0")) > 0)
					sb.append("%");
			}

			lcMain.put("${issuingAmount}", sb.toString());
		} else {
			lcMain.put("${issuingAmount}", "");
		}

		if (!sb_commodity.toString().equals(""))
			lcMain.put("${commodityName}", sb_commodity.toString());
		else
			lcMain.put("${commodityName}", "");

		if (!sb_qty.toString().equals(""))
			lcMain.put("${issuingqunatity}", sb_qty.toString());
		else
			lcMain.put("${issuingqunatity}", "");

		if (!sb_lcPrice.toString().equals(""))
			lcMain.put("${issuingPrice}", sb_lcPrice.toString());
		else
			lcMain.put("${issuingPrice}", "");

		// ERP-407
		// 这个摸版只限于LC Beneficiary CHICHESTER METALS PTY LTD。可以让选择 3种开证方式 1. 固定价  2. 指数价不含二次   3.指数价含二次
		
		if (lc.getExpiryDateDesc() == null) 
			lcMain.put("${expiryDate}", "");
		else {
			if (lc.getExpiryDateDesc().startsWith("DD")) {
				String expiryDateName = lc.getExpiryDateDesc();
				expiryDateName = expiryDateName.substring(2);
				lcMain.put("${expiryDate}", expiryDateName);
			} else
				lcMain.put("${expiryDate}", lc.getExpiryDateDesc());
		} 
		
		if (lc.getLcAmount() == null) {
			lcMain.put("${lcAmount}", "");
		} else {
			lcMain.put("${lcAmount}", NumberUtils.toString(lc.getLcAmount(), true));
		}
		
		if (lc.getLatestShipmentDate() == null) {
			lcMain.put("${latestShipmentDate}", "");
		} else {
			lcMain.put("${latestShipmentDate}", sdf.format(lc.getLatestShipmentDate()));
		}
		
		if (lc.getDocPresentationDays() == null) {
			lcMain.put("${docPresentationDays}", "");
		} else {
			lcMain.put("${docPresentationDays}", lc.getDocPresentationDays());
		}
		
		lcMain.put("${counterpartyRef}", contract.getCounterpartyRef());

		return lcMain;
	}

	protected void setParameterList(int componentType, Contractresource contractresource, Map<String, Object> map,
			Map<String, String> main, String superName) {
		if (map == null)
			return;

		String currentName = "";

		Map<String, List<Map<String, String>>> analysisList = new HashMap<>();

		switch (componentType) {
		case ItemConstants.ITEM_COMMODITY_COMPONENT:
			currentName = "chemicalAnalysisList";
			break;
		case ItemConstants.ITEM_PHYSICAL_COMPONENT:
			currentName = "physicalAnalysisList";
			break;
		case ItemConstants.ITEM_QUANTITY_COMPONENT:
			currentName = "quantityAnalysisList";
			break;
		default:
			return;
		}

		if (contractresource == null || contractresource.getId() == null)
			return;

		Item type = new Item();
		type.setId(componentType);
		List<ResourceComponent> resourceComponentList = resourceComponentService
				.findByContractresourceAndComponentType(contractresource, type);

		if (ObjectUtils.isEmpty(resourceComponentList))
			return;

		// 记录参数值
		List<List<BigDecimal>> arrList = new ArrayList<>();
		// 记录参数类型
		List<List<Integer>> mrkList = new ArrayList<>();
		// Map<code, index>
		Map<String, Integer> count = new HashMap<>();
		// Map<index, code>
		Map<Integer, String> key = new HashMap<>();
		// code的List<参数值>,List<参数类型>在arrList,mrkList的下标
		int index = 0;

		for (ResourceComponent component : resourceComponentList) {
			if (StringUtils.isTrimEmpty(component.getComponentValueStage()))
				continue;

			String blRef = "";
			int mark = 0;
			String componentName = component.getComponentValueStage();
			if (componentName.toLowerCase().equals("contract value")) {
				blRef = "contract";
				mark = 4;
			} else {
				StringTokenizer st = new StringTokenizer(componentName, "|");
				Vector<String> elements = new Vector<>();
				while (st.hasMoreElements()) {
					elements.addElement(st.nextToken().trim());
				}

				if (elements.size() >= 2) {
					blRef = (String) elements.get(0);
					String flag = (String) elements.get(1);
					if (flag.equals("Load")) {
						mark = 1;
					} else if (flag.equals("Disport")) {
						mark = 2;
					} else if (flag.equals("Actual Results")) {
						mark = 3;
					}
				}
			}

			if (mark == 0)
				continue;

			String listName = superName + "_" + currentName + "_" + blRef;
			if (!analysisList.containsKey(listName))
				analysisList.put(listName, new ArrayList<Map<String, String>>());
			
			String name = StringUtils.isTrimEmpty(component.getPriceComponent().getComponentFullName()) ? 
					 component.getPriceComponent().getComponentName() : component.getPriceComponent().getComponentFullName();

			String code = listName + "#" + name;
			BigDecimal value = component.getValue() == null ? new BigDecimal("0") : component.getValue();
			
			index = setList(mark, code, value, arrList, mrkList, index, count, key);

			if (mark == 4) {
				BigDecimal valueMin = component.getMinValue() == null ? new BigDecimal("0") : component.getMinValue();
				index = setList(5, code, valueMin, arrList, mrkList, index, count, key);
				
				BigDecimal valueMax = component.getMaxValue() == null ? new BigDecimal("0") : component.getMaxValue();
				index = setList(6, code, valueMax, arrList, mrkList, index, count, key);
			}
		}

		if (ObjectUtils.isEmpty(arrList) || ObjectUtils.isEmpty(mrkList) || arrList.size() != mrkList.size())
			return;

		if (ObjectUtils.isEmpty(count) || ObjectUtils.isEmpty(key) || count.size() != key.size())
			return;

		if (arrList.size() != count.size())
			return;

		String contractCode = "";
		int contractIndex = 0;

		List<BigDecimal> contractArr = null;
		List<Integer> contractMrk = null;

		// 循环计数
		index = 0;
		for (List<BigDecimal> arr : arrList) {
			// name + "#" + componentCode();
			String code = key.get(index);

			if (code == null)
				continue;

			if (code.split("#").length < 2)
				continue;

			// superName + "_" + currentName + "_" + blRef
			String name = code.split("#")[0];

			if (name.split("_").length < 3)
				continue;

			// 获取List<参数类型>
			List<Integer> mrk = mrkList.get(count.get(code));

			// 记录合同参数code
			contractCode = superName + "_" + currentName + "_contract" + "#" + code.split("#")[1];
			// 记录合同List<参数>的下标
			contractIndex = count.get(contractCode) == null ? -1 : count.get(contractCode);

			// 在记录提单List<参数>加入合同List<参数>
			if (contractIndex != -1 && contractIndex != index) {
				// 获取合同List<参数>
				contractArr = arrList.get(contractIndex);
				contractMrk = mrkList.get(contractIndex);

				// 加入合同List<参数>
				arr.addAll(contractArr);
				mrk.addAll(contractMrk);
			}

			if (ObjectUtils.isEmpty(mrk) || arr.size() != mrk.size())
				continue;

			// 计算平均值
			BigDecimal[] value = average(arr, mrk);
			if (ObjectUtils.isEmpty(value) || value.length < 4)
				continue;

			String componentCode = key.get(index).split("#")[1];

			List<Map<String, String>> list = analysisList.get(name);
			Map<String, String> tmp = new HashMap<String, String>();
			list.add(tmp);

			switch (componentType) {
			case ItemConstants.ITEM_COMMODITY_COMPONENT:
				tmp.put("${chemicalParam}", componentCode);
				tmp.put("${chemicalValueLP}", value[0].toString());
				tmp.put("${chemicalValueCIQ}", value[1].toString());
				tmp.put("${chemicalValueStt}", value[2].toString());
				tmp.put("${chemicalValue}", value[3].toString());
				
				tmp.put("${chemicalValueMin}", 
						value[4].compareTo(new BigDecimal("0")) == 0 ? "" : value[4].toString());
				tmp.put("${chemicalValueMax}", 
						value[5].compareTo(new BigDecimal("0")) == 0 ? "" : value[5].toString());
				break;
			case ItemConstants.ITEM_PHYSICAL_COMPONENT:
				tmp.put("${physicalParam}", componentCode);
				tmp.put("${physicalValueLP}", value[0].toString());
				tmp.put("${physicalValueCIQ}", value[1].toString());
				tmp.put("${physicalValueStt}", value[2].toString());
				tmp.put("${physicalValue}", value[3].toString());
				tmp.put("${physicalValueMin}", 
						value[4].compareTo(new BigDecimal("0")) == 0 ? "" : value[4].toString());
				tmp.put("${physicalValueMax}", 
						value[5].compareTo(new BigDecimal("0")) == 0 ? "" : value[5].toString());
			case ItemConstants.ITEM_QUANTITY_COMPONENT:
				tmp.put("${quantityParam}", componentCode);
				if (componentCode.toLowerCase().equals("dmt")) {
					tmp.put("${quantityDryLP}", value[0].toString());
					tmp.put("${quantityDryCIQ}", value[1].toString());
					tmp.put("${quantityDryStt}", value[2].toString());
					tmp.put("${quantityDry}", value[3].toString());
				} else {
					// WMT MT
					tmp.put("${quantityLP}", value[0].toString());
					tmp.put("${quantityCIQ}", value[1].toString());
					tmp.put("${quantityStt}", value[2].toString());
					tmp.put("${quantity}", value[3].toString());
				}
				break;
			default:
				break;
			}

			index++;
		}

		map.putAll(analysisList);

		return;
	}
	
	private int setList(int mark, String code, BigDecimal value, List<List<BigDecimal>> arrList,
			List<List<Integer>> mrkList, int index, Map<String, Integer> count, Map<Integer, String> key) {
		List<BigDecimal> arr = null;
		List<Integer> mrk = null;
		if (count.containsKey(code)) {
			arr = arrList.get(count.get(code));
			mrk = mrkList.get(count.get(code));
		} else {
			arr = new ArrayList<BigDecimal>();
			arrList.add(arr);
			mrk = new ArrayList<Integer>();
			mrkList.add(mrk);

			count.put(code, index);
			key.put(index, code);

			index++;
		}

		arr.add(value);
		mrk.add(mark);

		return index;
	}
	
	/**
	 * 平均值
	 * 
	 * @param arr
	 * @param mrk
	 * @return
	 */
	protected BigDecimal[] average(List<BigDecimal> arr, List<Integer> mrk) {
		BigDecimal aveLP = new BigDecimal(0);
		BigDecimal aveCIQ = new BigDecimal(0);
		BigDecimal aveStt = new BigDecimal(0);
		BigDecimal ave = new BigDecimal(0);
		BigDecimal aveMin = new BigDecimal(0);
		BigDecimal aveMax = new BigDecimal(0);

		if (ObjectUtils.isEmpty(arr) || ObjectUtils.isEmpty(mrk) || arr.size() != mrk.size())
			return new BigDecimal[] {aveLP, aveCIQ, aveStt, ave, aveMin, aveMax};

		BigDecimal sumLP = new BigDecimal(0);
		int countLP = 0;
		BigDecimal sumCIQ = new BigDecimal(0);
		int countCIQ = 0;
		BigDecimal sumStt = new BigDecimal(0);
		int countStt = 0;
		BigDecimal sum = new BigDecimal(0);
		int count = 0;
		BigDecimal sumMin = new BigDecimal(0);
		int countMin = 0;
		BigDecimal sumMax = new BigDecimal(0);
		int countMax = 0;
		for (int i = 0; i < arr.size(); i++) {
			switch (mrk.get(i)) {
			case 1:
				sumLP = sumLP.add(arr.get(i));
				countLP++;
				break;
			case 2:
				sumCIQ = sumCIQ.add(arr.get(i));
				countCIQ++;
				break;
			case 3:
				sumStt = sumStt.add(arr.get(i));
				countStt++;
				break;
			case 4:
				sum = sum.add(arr.get(i));
				count++;
				break;
			case 5:
				sumMin = sumMin.add(arr.get(i));
				countMin++;
				break;
			case 6:
				sumMax = sumMax.add(arr.get(i));
				countMax++;
				break;
			default:
				break;
			}
		}

		// 精确3位小数
		if (countLP > 0)
			aveLP = sumLP.divide(new BigDecimal(countLP), 3, BigDecimal.ROUND_HALF_UP);
		if (countCIQ > 0)
			aveCIQ = sumCIQ.divide(new BigDecimal(countCIQ), 3, BigDecimal.ROUND_HALF_UP);
		if (countStt > 0)
			aveStt = sumStt.divide(new BigDecimal(countStt), 3, BigDecimal.ROUND_HALF_UP);
		if (count > 0)
			ave = sum.divide(new BigDecimal(count), 3, BigDecimal.ROUND_HALF_UP);
		if (countMin > 0)
			aveMin = sumMin.divide(new BigDecimal(countMin), 3, BigDecimal.ROUND_HALF_UP);
		if (countMax > 0)
			aveMax = sumMax.divide(new BigDecimal(countMax), 3, BigDecimal.ROUND_HALF_UP);

		return new BigDecimal[] {aveLP, aveCIQ, aveStt, ave, aveMin, aveMax};
	}

}
