package com.bpt.ui.view.physical.Contract.loi.template;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricVariableInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Loi;
import com.bpt.entity.Port;
import com.bpt.entity.Ship;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.LCResourceService;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Component
@Scope("prototype")
public class IssueContactSheet {

	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private DisportDeclarationService disportDeclarationService;
	@Autowired
	private BLDDMappingService blDDMappingService;
	@Autowired
	private LCResourceService lcResourceService;
    @Autowired
    private HistoryService historyService;
	
	public Map<String, Object> getConfig(Loi loi) {
		// 将信息转换称Map
		Map<String, Object> loiMap = new HashMap<>();
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/d");
		DecimalFormat df = new DecimalFormat("#################0.00###");

		// 主项
		Map<String, String> loiMain = new HashMap<>();
		loiMap.put("main", loiMain);
		
		if (loi == null) {
			return loiMap;
		}
		
		Contract contract = loi.getContract();
		if (contract != null) {
			loiMain.put("${contractNo}", contract.getContractId());
		} else {
			loiMain.put("${contractNo}", "");
		}
		
		Contractresource resource = loi.getResource();
		if (resource != null) {
			loiMain.put("${commodity}", resource.getCommodity().getName());
		} else {
			loiMain.put("${commodity}", "");
		}
		
		String uint = "WMT";
		if (resource.getUint() != null) {
			uint = resource.getUint().getName();
		}
		
		Item vnEvent = new Item();
		vnEvent.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
		List<ContractShipmentEvent> mvList = contractShipmentEventService.findByContractresourceAndEventId(resource, vnEvent);
		Ship vessel = null;
		if(!ObjectUtils.isEmpty(mvList)){
			for (ContractShipmentEvent shipmentEvent : mvList) {
				if (shipmentEvent.getVessel() != null && vessel == null) {
					vessel = shipmentEvent.getVessel();
				}
			}
		}
		
		if (vessel != null) {
			loiMain.put("${vessel}", StringUtils.ObjectToString(vessel.getName()));
		} else {
			loiMain.put("${vessel}", "");
		}
		
		Item movementEvent = new Item();
		movementEvent.setId(ItemConstants.ITEM_VESSEL_MOVEMENT);
		mvList = contractShipmentEventService.findByContractresourceAndEventId(resource, movementEvent);
		if(!ObjectUtils.isEmpty(mvList)){
			loiMain.put("${vesselMovement}", mvList.get(0).getDetail()+" "+sdf.format(mvList.get(0).getEventTime()));
		} else {
			loiMain.put("${vesselMovement}", "");
		}
		
		Port disport = loi.getDisport();
		if (disport != null) {
			loiMain.put("${disport}", StringUtils.ObjectToString(disport.getName()));
		} else {
			loiMain.put("${disport}", "");
		}
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("d MMM yyyy", Locale.ENGLISH);
		
		List<DisportDeclaration> ddList = 
				disportDeclarationService.findByResourceCounterpartyResourceAndPortName(resource, disport.getName());
		for(DisportDeclaration dd:ddList) {
			StringBuffer blAmount = new StringBuffer();
			
			List<BLDDMapping> blddList = blDDMappingService.findByDisportDeclaration(dd);
			for(BLDDMapping bldd : blddList){
				Ladingbill bl = bldd.getBl();
				if(bl != null){
					if (bl.getIssueDate() != null) {
						loiMain.put("${blDate}", StringUtils.ObjectToString(dateFormat.format(bl.getIssueDate())));
					} else {
						loiMain.put("${blDate}", "");
					}
					
					if (bldd.getDisportDeclaration() != null && bldd.getDisportDeclaration().getResource() != null) {
						Contractresource sellResource = bldd.getDisportDeclaration().getResource();
						Contract sellContract = sellResource.getContract();
						if (sellContract.getCounterpartyId() != null) {
							loiMain.put("${contractParty}", sellContract.getCounterpartyId().getCompanyName());
						} else {
							loiMain.put("${contractParty}", "");
						}
						
						if (sellContract.getShipCounterpartyId() != null) {
							loiMain.put("${{lcParty}", sellContract.getShipCounterpartyId().getCompanyName());
						} else {
							loiMain.put("${{lcParty}", "");
						}
						
						List<LcResourceMapping> lcResourceMappings = lcResourceService.findByResource(sellResource);
						
						for(LcResourceMapping lcMap:lcResourceMappings){
							if(lcMap.getLetterofcredit().getStatus().getId()!=ItemConstants.ITEM_LC_BANK_Cancel 
									&& lcMap.getLetterofcredit().getStatus().getId()!=ItemConstants.ITEM_LC_BANK_REJECT){
								if (lcMap.getLetterofcredit() != null 
										&& lcMap.getLetterofcredit().getStatus() != null) {
									loiMain.put("${lcStatus}", lcMap.getLetterofcredit().getStatus().getName());
								} else {
									loiMain.put("${lcStatus}", "");
								}
							}
						}
					}
				}
				
				blAmount.append(df.format(bldd.getAmount())).append(uint).append("/");
			}
			
			if(!StringUtils.isTrimEmpty(blAmount.toString())){
				String amout = blAmount.toString();
				loiMain.put("${blAmount}", amout.substring(0, amout.length() - 1));
			} else {
				loiMain.put("${blAmount}", "");
			}
			
			if (dd.getDisportAgent() != null) {
				loiMain.put("${disportAgent}", dd.getDisportAgent().getCompanyName());
			} else {
				loiMain.put("${disportAgent}", "");
			}
			
			if (dd.getAgentNominator() != null) {
				loiMain.put("${agentNominator}", dd.getAgentNominator().getCompanyName());
			} else {
				loiMain.put("${agentNominator}", "");
			}
		}
		
		if(loi.getIssuer() != null){
			loiMain.put("${issuer}", loi.getIssuer().getCompanyName());
		}else{
			loiMain.put("${issuer}", "");
		}
		
		if(loi.getDeliver() != null){
			loiMain.put("${deliver}", loi.getDeliver().getCompanyName());
		}else{
			loiMain.put("${deliver}", "");
		}
		
		if(loi.getImportIssuer() != null){
			loiMain.put("${importIssuer}", loi.getImportIssuer().getCompanyName());
		}else{
			loiMain.put("${importIssuer}", "");
		}
		
		if(loi.getImportDeliver() != null){
			loiMain.put("${importDeliver}", loi.getImportDeliver().getCompanyName());
		}else{
			loiMain.put("${importDeliver}", "");
		}
		
		if(loi.getRemark() != null){
			loiMain.put("${remark}", loi.getRemark());
		}else{
			loiMain.put("${remark}", "");
		}
		
		List<HistoricProcessInstance> historicProcessInstances = historyService
                .createHistoricProcessInstanceQuery()
                // 流程定义名称
                .processDefinitionKey("LOIConfirm")
                // 数据类型
                .variableValueEquals("eventType", "LOI")
                // 数据主键
                .variableValueEquals("eventId", loi.getId().toString()).list();
 
        for (HistoricProcessInstance hpi : historicProcessInstances) {
            String userName = (String) historyService.createHistoricVariableInstanceQuery()
					.processInstanceId(hpi.getId()).variableName("eventUser").singleResult()
					.getValue();
            
            loiMap.put("${SubmitOperator}", userName);
            loiMap.put("${SubmitTime}", sdf.format(hpi.getStartTime()));
            
            List<HistoricTaskInstance> tasks = 
                    historyService
                    .createHistoricTaskInstanceQuery()
                    .processInstanceId(hpi.getId())
                    .list();
 
            for (HistoricTaskInstance task : tasks) {
                String taskName = task.getName().replaceAll("\\s+", "");
                
                if(task.getEndTime()!=null){
                    loiMap.put("${"+ taskName +"Operator}", task.getAssignee());
                	loiMap.put("${"+ taskName +"Time}", sdf.format(task.getEndTime()));
                }
                
                List<HistoricVariableInstance> variables = 
                        historyService
                        .createHistoricVariableInstanceQuery()
                        .taskId(task.getId())
                        .list();
                
                for (HistoricVariableInstance historicVariableInstance : variables) {
                    String value = historicVariableInstance.getValue().toString();
 
                    switch (historicVariableInstance.getVariableName()) {
                    case "result":
                        loiMap.put("${"+ taskName +"Result}", value);
                        break;
                    case "memo":
                        loiMap.put("${"+ taskName +"Comment}", value);
                        break;
                    default:
                        break;
                    }
                }
            }
        
        }
        
        if (loiMap.get("${SubmitOperator}") == null) {
        	loiMap.put("${SubmitOperator}", "");
        	 loiMap.put("${SubmitTime}", "");
        }
        
        if (loiMap.get("${TeamLeaderApproveOperator}") == null) {
            loiMap.put("${TeamLeaderApproveOperator}", "");
            loiMap.put("${TeamLeaderApproveTime}", "");
            loiMap.put("${TeamLeaderApproveResult}", "");
            loiMap.put("${TeamLeaderApproveComment}", "");
        }
        
        if (loiMap.get("${BizDeptMgrApproveOperator}") == null) {
            loiMap.put("${BizDeptMgrApproveOperator}", "");
            loiMap.put("${BizDeptMgrApproveTime}", "");
            loiMap.put("${BizDeptMgrApproveResult}", "");
            loiMap.put("${BizDeptMgrApproveComment}", "");
        }
        
        if (loiMap.get("${RiskDeptMgrApproveOperator}") == null) {
            loiMap.put("${RiskDeptMgrApproveOperator}", "");
            loiMap.put("${RiskDeptMgrApproveTime}", "");
            loiMap.put("${RiskDeptMgrApproveResult}", "");
            loiMap.put("${RiskDeptMgrApproveComment}", "");
        }
        
        if (loiMap.get("${FinDeptMgrApproveOperator}") == null) {
            loiMap.put("${FinDeptMgrApproveOperator}", "");
            loiMap.put("${FinDeptMgrApproveTime}", "");
            loiMap.put("${FinDeptMgrApproveResult}", "");
            loiMap.put("${FinDeptMgrApproveComment}", "");
        }

		return loiMap;
	}
}