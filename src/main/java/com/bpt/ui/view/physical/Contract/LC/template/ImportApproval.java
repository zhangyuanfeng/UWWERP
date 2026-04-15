package com.bpt.ui.view.physical.Contract.LC.template;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricVariableInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.MarketElement;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.repository.ContractResourcePriceRepository;
import com.bpt.repository.ContractresourceRepository;
import com.bpt.repository.ItemRepository;
import com.bpt.service.ActivityControlService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.MarketElementService;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.SysConst;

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
	@Autowired
	private ActivityControlService activityControlService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractresourcePriceService contractResourcePriceService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private MarketElementService marketElementService;
	
	@Autowired
	private BLResourceMappingService bLResourceMappingService;
	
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
				
				try {
					sb_lcPrice.append(" ").append(getProPrice(resource));
				}catch(Exception e) {
					System.out.println("Exception:"+e.getMessage());
				}
			} else {
				sb_lcPrice.append(0);
				sb_lcPrice.append(currency).append("/").append(uintSettlement);
			}
		}

		lcMain.put("${contractNo}", StringUtils.ObjectToString(contract.getContractId()));

		if (lc.getCounterparty() != null) {
			lcMain.put("${counterparty}", lc.getCounterparty().getCompanyName());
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
		

		String flowName = activityControlService.findByTeamIdAndProcessName(contract.getProfitCenter(),
					"LCConfirm");

		List<HistoricProcessInstance> historicProcessInstances = historyService.createHistoricProcessInstanceQuery()
				// 流程定义名称
				.processDefinitionKey(flowName)
				// 数据类型
				.variableValueEquals("eventType", "LC")
				// 数据主键
				.variableValueEquals("eventId", lc.getId().toString()).list();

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
			}else if(lcMain.get("${NickelTeamMgrApproveOperator}")!=null){
				lcMain.put("${BizDeptMgrApproveOperator}", lcMain.get("${NickelTeamMgrApproveOperator}"));
				lcMain.put("${BizDeptMgrApproveTime}", lcMain.get("${NickelTeamMgrApproveTime}"));
				lcMain.put("${BizDeptMgrApproveResult}", lcMain.get("${NickelTeamMgrApproveResult}"));
				lcMain.put("${BizDeptMgrApproveComment}", lcMain.get("${NickelTeamMgrApproveComment}"));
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
			}else if(lcMain.get("${MOBillApproveOperator}") != null) {
				lcMain.put("${RiskDeptMgrApproveOperator}", lcMain.get("${MOBillApproveOperator}"));
				lcMain.put("${RiskDeptMgrApproveTime}", lcMain.get("${MOBillApproveTime}"));
				lcMain.put("${RiskDeptMgrApproveResult}", lcMain.get("${MOBillApproveResult}"));
				lcMain.put("${RiskDeptMgrApproveComment}", lcMain.get("${MOBillApproveComment}"));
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
	
	
	private String getProPrice(Contractresource resource) {
		
		List<ContractResourcePrice> priceList = contractResourcePriceService.findByContractResourceAndPriceType(resource,ItemEnum.getInstance().PROVISIONAL_PRICE.getItem());
		
		//计算价格公式的QP
		ResourcePriceQp mainQP = null;
		List<PriceIndex> indexList = new Vector();
		for (ContractResourcePrice price : priceList) {
			List<ResourcePriceQp> qpList = price.getResourcePriceQps();
			for (ResourcePriceQp qp : qpList) {
				if (qp.getPriceIndexNameId().getShip() == null) {
					mainQP = qp;
					indexList.add(qp.getPriceIndexNameId());
				}
			}
				
			if (mainQP != null) {
				break;
			}
		}
		
		if(mainQP==null) {
			return "固定价";
		}else {
			String result = " ";
			
			if (mainQP != null) {
				SimpleDateFormat  formate = new SimpleDateFormat("MM/dd");
				
				if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Date_Range) {
						if(mainQP.getStartDay()!=null&&mainQP.getEndDay()!=null) {
						
						
						if(mainQP.getStartDay().compareTo(mainQP.getEndDay())==0) {
							result = result + formate.format(mainQP.getEndDay());
						}else {
							result = result + formate.format(mainQP.getStartDay())+"-"+formate.format(mainQP.getEndDay());
						}
						
						List<MarketElement> elements = new Vector();
						
						for(PriceIndex index :indexList) {
							elements.addAll(marketElementService.findListByElementAndPeriod(index,mainQP.getQpstartDay(), mainQP.getEndDay()));
						}
						
						BigDecimal sum = new BigDecimal("0");
						for (MarketElement b : elements) {
							sum = sum.add(b.getValue());
						}
	
						if (elements.size() == 0) {
							result = result + "没有数据";
						} else {
							result = result + ":"+sum.divide(new BigDecimal(elements.size()),2, RoundingMode.HALF_UP).toString();
						}
					}
					
				} else {
					Date qpEventDate = getQPQPEventDate(mainQP);
					if (qpEventDate != null) {
						Date startDay = null;
						Date endDay = null;
						if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_Month) {
							GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
							gcLast.setTime(qpEventDate);
							gcLast.add(Calendar.MONTH, 0);
							gcLast.set(Calendar.DAY_OF_MONTH, 1);
							startDay = gcLast.getTime();
							gcLast.add(Calendar.MONTH, 1);
							gcLast.add(Calendar.DATE, -1);
							endDay = gcLast.getTime();
						} else if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus1) {
							GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
							gcLast.setTime(qpEventDate);
							gcLast.add(Calendar.MONTH, 1);
							gcLast.set(Calendar.DAY_OF_MONTH, 1);
							startDay = gcLast.getTime();
							gcLast.add(Calendar.MONTH, 1);
							gcLast.add(Calendar.DATE, -1);
							endDay = gcLast.getTime();
						} else if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus2) {
							GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
							gcLast.setTime(qpEventDate);
							gcLast.add(Calendar.MONTH, 2);
							gcLast.set(Calendar.DAY_OF_MONTH, 1);
							startDay = gcLast.getTime();
							gcLast.add(Calendar.MONTH, 1);
							gcLast.add(Calendar.DATE, -1);
							endDay = gcLast.getTime();
						} else if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus3) {
							GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
							gcLast.setTime(qpEventDate);
							gcLast.add(Calendar.MONTH, 3);
							gcLast.set(Calendar.DAY_OF_MONTH, 1);
							startDay = gcLast.getTime();
							gcLast.add(Calendar.MONTH, 1);
							gcLast.add(Calendar.DATE, -1);
							endDay = gcLast.getTime();
						} else if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus4) {
							GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
							gcLast.setTime(qpEventDate);
							gcLast.add(Calendar.MONTH, 4);
							gcLast.set(Calendar.DAY_OF_MONTH, 1);
							startDay = gcLast.getTime();
							gcLast.add(Calendar.MONTH, 1);
							gcLast.add(Calendar.DATE, -1);
							endDay = gcLast.getTime();
						} else if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Index
								|| mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Index
								|| mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Period
								|| mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Period) {
							GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
							gcLast.setTime(qpEventDate);
							gcLast.add(Calendar.DATE, gcLast.get(Calendar.DATE) + (mainQP.getDayAfter()!=null?mainQP.getDayAfter():0));
							endDay = gcLast.getTime();
							gcLast.setTime(qpEventDate);
							gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - (mainQP.getDayBefore()!=null?mainQP.getDayBefore():0));
							startDay = gcLast.getTime();
						} else if (mainQP.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
							GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
							gcLast.setTime(qpEventDate);
							gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - (mainQP.getDayBefore()!=null?mainQP.getDayBefore():0));
							startDay = gcLast.getTime();
							gcLast.setTime(qpEventDate);
							gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - (mainQP.getDayBefore()!=null?mainQP.getDayBefore():0) + 1);
							endDay = gcLast.getTime();
						}
						
						if(startDay.compareTo(endDay)==0) {
							result = result + formate.format(endDay);
						}else {
							result = result + formate.format(startDay)+"-"+formate.format(endDay);
						}
						
						List<MarketElement> elements = new Vector();
						
						for(PriceIndex index :indexList) {
							elements.addAll(marketElementService.findListByElementAndPeriod(index,startDay, endDay));
						}
						
						BigDecimal sum = new BigDecimal("0");
						for (MarketElement b : elements) {
							sum = sum.add(b.getValue());
						}

						if (elements.size() == 0) {
							result = result + " 没有数据";
						} else {
							result = result + ":" + sum.divide(new BigDecimal(elements.size()), 2 , RoundingMode.HALF_UP).toString();
						}
					}else {
						result = result + "没有数据";
					}
				}
			}else {
				result = result + "没有数据";
			}
			
			return result;
		}
	}
	
	private Date getQPQPEventDate(ResourcePriceQp elementData) {
		List<ContractShipmentEvent> contractShipmentEvent = new Vector<>();
		Date LabelValue = null;

		if (elementData.getReferenceEventId() == null) {
			return null;
		}

		if(elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Settlement_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndEventId(elementData.getContractResourcePrice().getContractResource(), 
					itemService.findById(ItemConstants.ITEM_Settlement_event_date));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			}else{
				LabelValue = null;
			}
		}
		
		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Load_Port_Nor_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
					elementData.getContractResourcePrice().getContractResource(),
					itemService.findById(ItemConstants.ITEM_Load_Port_Nor));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			} else if (elementData.getContractResourcePrice().getContractResource().getCounterpartyResource() != null) {
				contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
						elementData.getContractResourcePrice().getContractResource().getCounterpartyResource(),
						itemService.findById(ItemConstants.ITEM_Load_Port_Nor));
				if (contractShipmentEvent.size() > 0) {
					LabelValue = contractShipmentEvent.get(0).getEventTime();
				}
			}
		}

		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Discharge_Port_Nor_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
					elementData.getContractResourcePrice().getContractResource(),
					itemService.findById(ItemConstants.ITEM_Discharge_Port_Nor));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			} else if (elementData.getContractResourcePrice().getContractResource().getCounterpartyResource() != null) {
				contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
						elementData.getContractResourcePrice().getContractResource().getCounterpartyResource(),
						itemService.findById(ItemConstants.ITEM_Discharge_Port_Nor));
				if (contractShipmentEvent.size() > 0) {
					LabelValue = contractShipmentEvent.get(0).getEventTime();
				}else {
					LabelValue = null;
				}
			}else {
				LabelValue = null;
			}
			
			if(LabelValue == null){
				contractShipmentEvent = contractShipmentEventService
						.findByContractresourceAndSubeventType(elementData.getContractResourcePrice().getContractResource(),ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_ETA.getItem());
				if (contractShipmentEvent.size() > 0) {
					LabelValue = contractShipmentEvent.get(0).getEventTime();
					return LabelValue;
				} else if (elementData.getContractResourcePrice().getContractResource().getCounterpartyResource() != null) {
					contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(elementData.getContractResourcePrice().getContractResource(),ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_ETA.getItem());
					if (contractShipmentEvent.size() > 0) {
						LabelValue = contractShipmentEvent.get(0).getEventTime();
						return LabelValue;
					}
				} 
			}
		}

		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_BL_date) {
			List<Ladingbill> bl = bLResourceMappingService.findBLByResource(elementData.getContractResourcePrice().getContractResource());
			if (bl.size() > 0) {
				LabelValue = bl.get(0).getIssueDate();
			} else {
				LabelValue = null;
			}
		}

		if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
			LabelValue = elementData.getContractResourcePrice().getContractResource().getLaycanStartDate();
		}
		return LabelValue;
	}
	
}
