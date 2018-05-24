package com.bpt.ui.view.physical.Contract.LC.template;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricVariableInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.LCResourceService;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Component
@Scope("prototype")
public class ImportApproval {

	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private HistoryService historyService;
	@Autowired
	private CommodityService commodityService;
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
		StringBuffer sb_resource = new StringBuffer();
		StringBuffer sb_qty = new StringBuffer();
		StringBuffer sb_ship = new StringBuffer();
		StringBuffer sb_price = new StringBuffer();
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
			Commodity commodity = commodityService.findById(resource.getCommodityId());
			if (commodity != null) {
				commodityName = commodity.getShortName();

				sb_commodity.append(sb_commodity.toString().equals("") ? "" : ", ").append(commodityName);
			}

			sb_resource.append(sb_resource.toString().equals("") ? "" : ", ").append(resource.getResourceRef());

			Ship ship = null;
			List<ContractShipmentEvent> events = contractShipmentEventService.findByContractresourceAndEventId(resource,
					eventType);
			if (!ObjectUtils.isEmpty(events)) {
				for (ContractShipmentEvent event : events) {
					if (event.getVessel() != null) {
						ship = event.getVessel();
						break;
					}
				}
			}

			if (ship != null && !StringUtils.isTrimEmpty(ship.getName())) {
				sb_ship.append(sb_ship.toString().equals("") ? "" : ", ").append(ship.getName());
			}

			String uint = "WMT";
			if (resource.getUint() != null) {
				uint = resource.getUint().getName();
			}

			if (!sb_qty.toString().equals(""))
				sb_qty.append((char) 10);

			sb_qty.append(commodityName).append(":");

			if (lcResource.getQunatity() != null) {
				sb_qty.append(df.format(lcResource.getQunatity()));
				sb_qty.append(uint);
			} else {
				sb_qty.append(0);
				sb_qty.append(uint);
			}

			if (resource.getPriceDetail() != null) {
				if (!sb_price.toString().equals(""))
					sb_price.append((char) 10);

				sb_price.append(commodityName).append(":");
				sb_price.append(StringUtils.ObjectToString(resource.getPriceDetail()));
			}

			String currency = "USD";
			if (resource.getCurrency() != null) {
				currency = resource.getCurrency().getName();
			}

			String uintSettlement = "DMT";
			if (resource.getPriceUint() != null) {
				uintSettlement = resource.getPriceUint().getName();
			}

			if (!sb_lcPrice.toString().equals(""))
				sb_lcPrice.append((char) 10);

			sb_lcPrice.append(commodityName).append(":");

			if (lcResource.getProvisionalPrice() != null) {
				sb_lcPrice.append(df.format(lcResource.getProvisionalPrice()));
				sb_lcPrice.append(currency).append("/").append(uintSettlement);
			} else {
				sb_lcPrice.append(0);
				sb_lcPrice.append(currency).append("/").append(uintSettlement);
			}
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

		if (contractresource.getLaycanStartDate() != null && contractresource.getLaycanEndDate() != null) {
			StringBuffer sb = new StringBuffer();
			sb.append(sdf.format(contractresource.getLaycanStartDate())).append("-")
					.append(sdf.format(contractresource.getLaycanEndDate()));

			lcMain.put("${loadingPeriod}", sb.toString());
		} else {
			lcMain.put("${loadingPeriod}", "");
		}

		if (lc.getIssueBank() != null) {
			lcMain.put("${issuingBank}", lc.getIssueBank().getCompanyName());
		} else {
			lcMain.put("${issuingBank}", "");
		}

		if (!sb_commodity.toString().equals(""))
			lcMain.put("${commodityName}", sb_commodity.toString());
		else
			lcMain.put("${commodityName}", "");

		if (!sb_resource.toString().equals(""))
			lcMain.put("${resourceNo}", sb_resource.toString());
		else
			lcMain.put("${resourceNo}", "");

		if (!sb_qty.toString().equals(""))
			lcMain.put("${issuingqunatity}", sb_qty.toString());
		else
			lcMain.put("${issuingqunatity}", "");

		if (!sb_ship.toString().equals(""))
			lcMain.put("${vesselName}", sb_ship.toString());
		else
			lcMain.put("${vesselName}", "");

		if (!sb_lcPrice.toString().equals(""))
			lcMain.put("${purchaserice}", sb_price.toString());
		else
			lcMain.put("${purchaserice}", "");

		if (!sb_lcPrice.toString().equals(""))
			lcMain.put("${issuingPrice}", sb_lcPrice.toString());
		else
			lcMain.put("${issuingPrice}", "");

		if (lc != null && lc.getCreateBy() != null) {
			User operationUser = lc.getCreateBy();
			String SubmitOperator = StringUtils.ObjectToString(operationUser.getLastname());
			SubmitOperator += StringUtils.ObjectToString(operationUser.getFirstname());

			lcMain.put("${SubmitOperator}", SubmitOperator);
		} else {
			lcMain.put("${SubmitOperator}", "");
		}

		List<HistoricProcessInstance> historicProcessInstances = historyService.createHistoricProcessInstanceQuery()
				// 流程定义名称
				.processDefinitionKey("LCConfirm")
				// 数据类型
				.variableValueEquals("eventType", "LC")
				// 数据主键
				.variableValueEquals("eventId", lc.getId().toString()).list();
		
		historicProcessInstances.addAll(historyService.createHistoricProcessInstanceQuery()
		// 流程定义名称
		.processDefinitionKey("BPTLCConfirm")
		// 数据类型
		.variableValueEquals("eventType", "LC")
		// 数据主键
		.variableValueEquals("eventId", lc.getId().toString()).list());

		for (HistoricProcessInstance hpi : historicProcessInstances) {
			List<HistoricTaskInstance> tasks = historyService.createHistoricTaskInstanceQuery()
					.processInstanceId(hpi.getId()).orderByHistoricTaskInstanceEndTime().asc().list();

			if (!lcMain.containsKey("${SubmitTime}")) {
				lcMain.put("${SubmitTime}", sdf.format(hpi.getStartTime()));
			}

			for (HistoricTaskInstance task : tasks) {
				String taskName = task.getName().replaceAll("\\s+", "");

				if (task.getEndTime() != null) {
					lcMain.put("${" + taskName + "Operator}", task.getAssignee());
					lcMain.put("${" + taskName + "Time}", sdf.format(task.getEndTime()));
				}

				List<HistoricVariableInstance> variables = historyService.createHistoricVariableInstanceQuery()
						.taskId(task.getId()).list();

				for (HistoricVariableInstance historicVariableInstance : variables) {
					String value = historicVariableInstance.getValue().toString();

					switch (historicVariableInstance.getVariableName()) {
					case "result":
						lcMain.put("${" + taskName + "Result}", value);
						break;
					case "memo":
						lcMain.put("${" + taskName + "Comment}", value);
						break;
					default:
						break;
					}
				}
			}
		}

		if (lcMain.get("${SubmitTime}") == null) {
			lcMain.put("${SubmitTime}", "");
		}

		if (lcMain.get("${TeamLeaderApproveOperator}") == null) {
			lcMain.put("${TeamLeaderApproveOperator}", "");
			lcMain.put("${TeamLeaderApproveTime}", "");
			lcMain.put("${TeamLeaderApproveResult}", "");
			lcMain.put("${TeamLeaderApproveComment}", "");
		}
		
		if (lcMain.get("${BizDeptMgrApproveOperator}") == null) {
			lcMain.put("${BizDeptMgrApproveOperator}", "");
			lcMain.put("${BizDeptMgrApproveTime}", "");
			lcMain.put("${BizDeptMgrApproveResult}", "");
			lcMain.put("${BizDeptMgrApproveComment}", "");
			
			if(lcMain.get("${BizMgrApproveOperator}") != null){
				lcMain.put("${BizDeptMgrApproveOperator}", lcMain.get("${BizMgrApproveOperator}"));
				lcMain.put("${BizDeptMgrApproveTime}", lcMain.get("${BizMgrApproveTime}"));
				lcMain.put("${BizDeptMgrApproveResult}", lcMain.get("${BizMgrApproveResult}"));
				lcMain.put("${BizDeptMgrApproveComment}", lcMain.get("${BizMgrApproveComment}"));
			} else if(lcMain.get("${MOMgrApproveOperator}")!=null){
				lcMain.put("${BizDeptMgrApproveOperator}", lcMain.get("${MOMgrApproveOperator}"));
				lcMain.put("${BizDeptMgrApproveTime}", lcMain.get("${MOMgrApproveTime}"));
				lcMain.put("${BizDeptMgrApproveResult}", lcMain.get("${MOMgrApproveResult}"));
				lcMain.put("${BizDeptMgrApproveComment}", lcMain.get("${MOMgrApproveComment}"));
			}else if(lcMain.get("${MOContractMgrApproveOperator}")!=null){
				lcMain.put("${BizDeptMgrApproveOperator}", lcMain.get("${MOContractMgrApproveOperator}"));
				lcMain.put("${BizDeptMgrApproveTime}", lcMain.get("${MOContractMgrApproveTime}"));
				lcMain.put("${BizDeptMgrApproveResult}", lcMain.get("${MOContractMgrApproveResult}"));
				lcMain.put("${BizDeptMgrApproveComment}", lcMain.get("${MOContractMgrApproveComment}"));
			}
		}

		if (lcMain.get("${RiskDeptMgrApproveOperator}") == null) {
			lcMain.put("${RiskDeptMgrApproveOperator}", "");
			lcMain.put("${RiskDeptMgrApproveTime}", "");
			lcMain.put("${RiskDeptMgrApproveResult}", "");
			lcMain.put("${RiskDeptMgrApproveComment}", "");
			
			if(lcMain.get("${MOBillMgrApproveOperator}") != null) {
				lcMain.put("${RiskDeptMgrApproveOperator}", lcMain.get("${MOBillMgrApproveOperator}"));
				lcMain.put("${RiskDeptMgrApproveTime}", lcMain.get("${MOBillMgrApproveTime}"));
				lcMain.put("${RiskDeptMgrApproveResult}", lcMain.get("${MOBillMgrApproveResult}"));
				lcMain.put("${RiskDeptMgrApproveComment}", lcMain.get("${MOBillMgrApproveComment}"));
			}
		}

		if (lcMain.get("${FinDeptMgrApproveOperator}") == null) {
			lcMain.put("${FinDeptMgrApproveOperator}", "");
			lcMain.put("${FinDeptMgrApproveTime}", "");
			lcMain.put("${FinDeptMgrApproveResult}", "");
			lcMain.put("${FinDeptMgrApproveComment}", "");
		}

		return lcMain;
	}
}
