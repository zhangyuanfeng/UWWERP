package com.bpt.ui.view.physical.Contract.LC.template;

import java.math.BigDecimal;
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
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.CommodityService;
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
	@Autowired
	private CommodityService commodityService;
	
	public Map<String, Object> getConfig(Letterofcredit lc) {
		// 查询出合同主项的子项信息
		List<LcResourceMapping> lcResourceList = lcResourceService.findByLetterofcredit(lc);
		return getConfig(lc, lcResourceList);
	}

	public Map<String, Object> getConfig(Letterofcredit lc, List<LcResourceMapping> lcResourceList) {

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		// 将信息转换称Map
		Map<String, Object> lcMain = new HashMap<>();
		if (ObjectUtils.isEmpty(lcResourceList)) {
			return lcMain;
		}

		List<String> resourceDescList = new ArrayList<>();

		Contract contract = new Contract();

		for (LcResourceMapping lcResource : lcResourceList) {
			if (lcResource.getResource() == null) {
				continue;
			}

			Contractresource resource = lcResource.getResource();

			if (contract.getId() == null) {
				contract = resource.getContract();
			}
			
			if (resourceDescList.size() > 0) {
				String title = "　　";
				resourceDescList.add(title);
			}
			
			// 组装数据
			String title = "Covering Shipment of Goods:";
			resourceDescList.add(title);
			
			String desc = "　　Commodity: " + commodityService.findById(resource.getCommodityId()).getName();
			resourceDescList.add(desc);

			desc= "　　Quantity: "+NumberUtils.toString(lcResource.getQunatity(), true)+"WMT (+/-10pct at seller’s option)";
			resourceDescList.add(desc);

			desc= "　　The Provisional Price: USD "+NumberUtils.toString(lcResource.getProvisionalPrice(), true)+"/DMT CFR Qingdao, China on basis of 56.7 pct Fe";
			resourceDescList.add(desc);
			
			desc= "　　Packing: Iron Ore in Bulk";
			resourceDescList.add(desc);
			
			desc= "　　Origin of Goods: Australia";
			resourceDescList.add(desc);
			
			title= "Specifications:";
			resourceDescList.add(title);
			
			title= "　　Chemical Composition (On Dry Basis)";
			resourceDescList.add(title);
			
			// Chemical Analysis
			setParameterList(ItemConstants.ITEM_COMMODITY_COMPONENT, resource, resourceDescList);
			
			title= "　　Physical size (On Wet Basis)";
			resourceDescList.add(title);
			
			// Chemical Analysis
			setParameterList(ItemConstants.ITEM_COMMODITY_COMPONENT, resource, resourceDescList);
			
			desc= "-------------------------------------------------------------------------------------------------------";
			resourceDescList.add(desc);
			
			desc= "L/C amount calculation for reference only, does not show in the L/C;";
			resourceDescList.add(desc);
			
			desc= "USD "+ NumberUtils.toString(lcResource.getProvisionalPrice(), true) +"/DMT"
					+ " × "+ NumberUtils.toString(lcResource.getQunatity(), true) +"WMT×(1-9%) "
					+ "= USD"+ NumberUtils.toString(lcResource.getAmount(), true);
			resourceDescList.add(desc);
		}
		
		lcMain.put("${resourceDescList}", resourceDescList	);

		if (contract.getCounterpartyId() != null) {
			lcMain.put("${counterparty}", contract.getCounterpartyId().getCompanyName());
		} else {
			lcMain.put("${counterparty}", "");
		}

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

	protected void setParameterList(int componentType, Contractresource contractresource, List<String> resourceDescList) {
		String currentName = "";

		Map<String, List<Map<String, String>>> analysisList = new HashMap<>();

		switch (componentType) {
		case ItemConstants.ITEM_COMMODITY_COMPONENT:
			currentName = "chemical";
			break;
		case ItemConstants.ITEM_PHYSICAL_COMPONENT:
			currentName = "physical";
			break;
/*		case ItemConstants.ITEM_QUANTITY_COMPONENT:
			currentName = "quantityAnalysisList";
			break;
*/		default:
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
/*				StringTokenizer st = new StringTokenizer(componentName, "|");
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
*/			
				continue;	
			}

			if (mark == 0)
				continue;

			String listName = currentName + "_" + blRef;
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

		// 循环计数
		index = 0;
		for (List<BigDecimal> arr : arrList) {
			// name + "#" + componentCode();
			String code = key.get(index);

			if (code == null)
				continue;

			// 获取List<参数类型>
			List<Integer> mrk = mrkList.get(count.get(code));

			if (ObjectUtils.isEmpty(mrk) || arr.size() != mrk.size())
				continue;

			// 计算平均值
			BigDecimal[] value = average(arr, mrk);
			if (ObjectUtils.isEmpty(value) || value.length < 6)
				continue;

			boolean flag = false;
			String desc = "　　"+ key.get(index).split("#")[1] + ": ";
			
			if (value[4].compareTo(new BigDecimal("0")) != 0) {
				flag = true;
				desc += value[4].toString() + "% minimum/ ";
			}
			
			if (value[5].compareTo(new BigDecimal("0")) != 0) {
				flag = true;
				desc += value[5].toString() + "% maximum/ ";
			}
			
			if (value[3].compareTo(new BigDecimal("0")) != 0) {
				flag = true;
				desc += value[3].toString() + "% Typical";
			}
			
			if (flag) {
				resourceDescList.add(desc);
			}

			index ++;
		}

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
