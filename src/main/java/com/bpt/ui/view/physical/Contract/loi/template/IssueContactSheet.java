package com.bpt.ui.view.physical.Contract.loi.template;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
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

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Company;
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
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyService;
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
	private CompanyService companyService;
    @Autowired
    private HistoryService historyService;
    @Autowired
    private ApplicationConfiguration applicationConfiguration;
	@Autowired
	private CommodityService commodityService;
	public Map<String, String> getConfig(Loi loi) {
		// 将信息转换称Map
		Map<String, String> loiMain = new HashMap<>();
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/d");
		DecimalFormat df = new DecimalFormat("#################0.00###");
		
		if (loi == null) {
			return loiMain;
		}
		
		Contract contract = loi.getContract();
		if (contract != null) {
			loiMain.put("${contractNo}", contract.getContractId());
		} else {
			loiMain.put("${contractNo}", "");
		}
		
		Contractresource resource = new Contractresource();// loi.getResource();
		if (resource != null) {
			loiMain.put("${commodity}", commodityService.findById(resource.getCommodityId()).getName());
		} else {
			resource = new Contractresource();
			resource.setId(0);
			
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
		
		Port disport = new Port();// loi.getDisport();
		if (disport != null) {
			loiMain.put("${disport}", StringUtils.ObjectToString(disport.getName()));
		} else {
			loiMain.put("${disport}", "");
		}
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("d MMM yyyy", Locale.ENGLISH);
		
		if (disport != null) {
			List<DisportDeclaration> ddList = 
					disportDeclarationService.findByResourceCounterpartyResourceAndPortName(resource, disport.getName());
			
			for(DisportDeclaration dd:ddList) {
				StringBuffer blAmount = new StringBuffer();
				
				List<BLDDMapping> blddList = blDDMappingService.findByDisportDeclaration(dd);
				for(BLDDMapping bldd : blddList){
					Ladingbill bl = bldd.getBl();
					if(bl != null){
						if (bl.getIssueDate() != null) {
							loiMain.put("${blDate}", dateFormat.format(bl.getIssueDate()));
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
								loiMain.put("${lcParty}", sellContract.getShipCounterpartyId().getCompanyName());
							} else {
								loiMain.put("${lcParty}", "");
							}
							
							List<LcResourceMapping> lcResourceMappings = lcResourceService.findByResource(sellResource);
							for(LcResourceMapping lcMap:lcResourceMappings){
								if(lcMap.getLetterofcredit().getStatus() != null
										&& lcMap.getLetterofcredit().getStatus().getId() != ItemConstants.ITEM_LC_BANK_Cancel 
										&& lcMap.getLetterofcredit().getStatus().getId() != ItemConstants.ITEM_LC_BANK_REJECT){
									loiMain.put("${lcStatus}", lcMap.getLetterofcredit().getStatus().getName());
								} else {
									loiMain.put("${lcStatus}", "");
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
		}
		
		if (loiMain.get("${blDate}") == null)
			loiMain.put("${blDate}", "");
		if (loiMain.get("${blAmount}") == null)
			loiMain.put("${blAmount}", "");
		if (loiMain.get("${disportAgent}") == null)
			loiMain.put("${disportAgent}", "");
		if (loiMain.get("${agentNominator}") == null)
			loiMain.put("${agentNominator}", "");
		if (loiMain.get("${contractParty}") == null)
			loiMain.put("${contractParty}", "");
		if (loiMain.get("${lcParty}") == null)
			loiMain.put("${lcParty}", "");
		if (loiMain.get("${lcStatus}") == null)
			loiMain.put("${lcStatus}", "未开证");
		
		Company PSU = applicationConfiguration.getDefaultIntLE();
		
		if(loi.getIssuer() != null){
			loiMain.put("${issuer}", "");// loi.getIssuer().getCompanyName());
		}else{
			loiMain.put("${issuer}", "");
		}
		
		if(loi.getDeliver() != null){
			loiMain.put("${deliver}", PSU.getCompanyName());// loi.getDeliver().getCompanyName());
		}else{
			loiMain.put("${deliver}", PSU.getCompanyName());
		}
		
		if(loi.getImportIssuer() != null){
			loiMain.put("${importIssuer}", loi.getImportIssuer().getCompanyName());
		}else{
			loiMain.put("${importIssuer}", PSU.getCompanyName());
		}
		
		if(loi.getImportDeliver() != null){
			loiMain.put("${importDeliver}", loi.getImportDeliver().getCompanyName());
		}else{
			loiMain.put("${importDeliver}", "");
		}
		
		loiMain.put("${remark}", StringUtils.ObjectToString(loi.getRemark()));
		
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
            
            loiMain.put("${SubmitOperator}", userName);
            loiMain.put("${SubmitTime}", sdf.format(hpi.getStartTime()));
            
            List<HistoricTaskInstance> tasks = 
                    historyService
                    .createHistoricTaskInstanceQuery()
                    .processInstanceId(hpi.getId())
                    .list();
 
            for (HistoricTaskInstance task : tasks) {
                String taskName = task.getName().replaceAll("\\s+", "");
                
                if(task.getEndTime()!=null){
                    loiMain.put("${"+ taskName +"Operator}", task.getAssignee());
                	loiMain.put("${"+ taskName +"Time}", sdf.format(task.getEndTime()));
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
                        loiMain.put("${"+ taskName +"Result}", value);
                        break;
                    case "memo":
                        loiMain.put("${"+ taskName +"Comment}", value);
                        break;
                    default:
                        break;
                    }
                }
            }
        
        }
        
        if (loiMain.get("${SubmitOperator}") == null) {
        	loiMain.put("${SubmitOperator}", "");
        	 loiMain.put("${SubmitTime}", "");
        }
        
        if (loiMain.get("${TeamLeaderApproveOperator}") == null) {
            loiMain.put("${TeamLeaderApproveOperator}", "");
            loiMain.put("${TeamLeaderApproveTime}", "");
            loiMain.put("${TeamLeaderApproveResult}", "");
            loiMain.put("${TeamLeaderApproveComment}", "");
        }
        
        if (loiMain.get("${BizDeptMgrApproveOperator}") == null) {
            loiMain.put("${BizDeptMgrApproveOperator}", "");
            loiMain.put("${BizDeptMgrApproveTime}", "");
            loiMain.put("${BizDeptMgrApproveResult}", "");
            loiMain.put("${BizDeptMgrApproveComment}", "");
        }
        
        if (loiMain.get("${RiskDeptMgrApproveOperator}") == null) {
            loiMain.put("${RiskDeptMgrApproveOperator}", "");
            loiMain.put("${RiskDeptMgrApproveTime}", "");
            loiMain.put("${RiskDeptMgrApproveResult}", "");
            loiMain.put("${RiskDeptMgrApproveComment}", "");
        }
        
        if (loiMain.get("${FinDeptMgrApproveOperator}") == null) {
            loiMain.put("${FinDeptMgrApproveOperator}", "");
            loiMain.put("${FinDeptMgrApproveTime}", "");
            loiMain.put("${FinDeptMgrApproveResult}", "");
            loiMain.put("${FinDeptMgrApproveComment}", "");
        }

		return loiMain;
	}
}