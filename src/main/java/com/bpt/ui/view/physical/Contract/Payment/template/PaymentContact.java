package com.bpt.ui.view.physical.Contract.Payment.template;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricVariableInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.BankAccount;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.BankAccountService;
import com.bpt.service.BillLadingService;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCResourceService;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class PaymentContact {
	@Autowired
    private ContractPaymentDetailService contractPaymentDetailService;
    @Autowired
    private ContractInvoiceDetailService contractInvoiceDetailService;
    @Autowired
    private BillLadingService billLadingService;
    @Autowired
    private ContractShipmentEventService contractShipmentEventService;
    @Autowired
    private ContractresourceService contractresourceService;
    @Autowired
    private LCResourceService lcResourceService;
    @Autowired
    private HistoryService historyService;
    @Autowired
    private ApplicationConfiguration applicationConfiguration;
    @Autowired
	private ContractStatusService contractStatusService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private BankAccountService bankAccountService;
	
	public Map<String, Object> getConfig(ContractPayment contractPayment) {
		
    	// 将信息转换称Map
        Map<String, Object> contractPaymentMap = new HashMap<>();
        
        // 部门
        StringBuffer departmentName = new StringBuffer();
        // 船名
        StringBuffer shipName = new StringBuffer();
        // 资源编号
        StringBuffer resourceRef = new StringBuffer();
        // 商品名称
        StringBuffer commodityName = new StringBuffer();
        // 付款性质
        // percentage Invoice type Payment method
        List<String> paymentTermList = new ArrayList<>();
        // 发票编号
        StringBuffer invoiceRef = new StringBuffer();
        // 合同编号
        StringBuffer countractRef = new StringBuffer();
        // 提单日期
        StringBuffer issueDate = new StringBuffer();
        // 进口价格
        StringBuffer priceShortForm = new StringBuffer();
        // 重量
        StringBuffer quantity = new StringBuffer();
        // 信用证号
        StringBuffer lcNO = new StringBuffer();
        // 开证行
        StringBuffer bankName = new StringBuffer();
        
        //TT付款信息
        String bankInfo = "";
        
        if(contractPayment.getPaymentTerm().getId().intValue()== 11 || contractPayment.getPaymentTerm().getId().intValue()== 354 ) {
	        if(contractPayment.getCpAccount()!=null) {
	        	bankInfo = contractPayment.getCpAccount().toString();
	        }else if(contractPayment.getCounterparty()!=null){
	        	List<BankAccount> accountList = bankAccountService.findByCompany(contractPayment.getCounterparty());
	        	if(accountList.size() > 0) {
	        		bankInfo = accountList.get(0).toString();
	        	}
	        }
        }
        
        contractPaymentMap.put("${PaymentAccount}",bankInfo);
        
        // 设置船信息
        Item eventType = new Item();
        eventType.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
 
        DecimalFormat df = new DecimalFormat("###,###,###,###,###,##0.00####");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        
        List<HistoricProcessInstance> historicProcessInstances;
        historicProcessInstances = historyService
                .createHistoricProcessInstanceQuery()
                // 数据类型
                .variableValueEquals("eventType", "Payment")
                // 数据主键
                .variableValueEquals("eventId", contractPayment.getId().toString()).list();
        
        for (HistoricProcessInstance hpi : historicProcessInstances) {
          
            List<HistoricTaskInstance> tasks = 
                    historyService
                    .createHistoricTaskInstanceQuery()
                    .processInstanceId(hpi.getId()).orderByHistoricTaskInstanceEndTime().asc()
                    .list();
 
            for (HistoricTaskInstance task : tasks) {
                String taskName = task.getName().replaceAll("\\s+", "");
                
                if(task.getEndTime()!=null){
                    contractPaymentMap.put("${"+ taskName +"Operator}", task.getAssignee());
                	contractPaymentMap.put("${"+ taskName +"Time}", sdf.format(task.getEndTime()));
                }else{
                	continue;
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
						if(!value.contains("Reject")) {
							contractPaymentMap.put("${" + taskName + "Result}", value);
							break;
						}else {
							contractPaymentMap.clear();
							break;
						}
                    case "memo":
                        contractPaymentMap.put("${"+ taskName +"Comment}", value);
                        break;
                    default:
                        break;
                    }
                }
            }
        
            String userName = (String) historyService.createHistoricVariableInstanceQuery()
					.processInstanceId(hpi.getId()).variableName("eventUser").singleResult()
					.getValue();
            
            contractPaymentMap.put("${SubmitOperator}", userName);
            contractPaymentMap.put("${SubmitTime}", sdf.format(hpi.getStartTime()));
        }
        
        if (contractPaymentMap.get("${SubmitOperator}") == null) {
            contractPaymentMap.put("${SubmitOperator}", "");
             contractPaymentMap.put("${SubmitTime}", "");
        }
            
        if (contractPaymentMap.get("${TeamLeaderApproveOperator}") == null && contractPaymentMap.get("${ContractOperatorApproveOperator}") != null){
            contractPaymentMap.put("${TeamLeaderApproveOperator}",contractPaymentMap.get("${ContractOperatorApproveOperator}"));
            contractPaymentMap.put("${TeamLeaderApproveTime}",contractPaymentMap.get("${ContractOperatorApproveTime}"));
            contractPaymentMap.put("${TeamLeaderApproveResult}",contractPaymentMap.get("${ContractOperatorApproveResult}"));
            contractPaymentMap.put("${TeamLeaderApproveComment}",contractPaymentMap.get("${ContractOperatorApproveComment}"));
        }else if (contractPaymentMap.get("${TeamLeaderApproveOperator}") == null) {
            contractPaymentMap.put("${TeamLeaderApproveOperator}","");
            contractPaymentMap.put("${TeamLeaderApproveTime}","");
            contractPaymentMap.put("${TeamLeaderApproveResult}","");
            contractPaymentMap.put("${TeamLeaderApproveComment}","");
        }
        
        if (contractPaymentMap.get("${RiskDeptMgrApproveOperator}") != null) {
             contractPaymentMap.put("${MOBillMgrApproveOperator}", contractPaymentMap.get("${RiskDeptMgrApproveOperator}"));
             contractPaymentMap.put("${MOBillMgrApproveTime}", contractPaymentMap.get("${RiskDeptMgrApproveTime}"));     
             contractPaymentMap.put("${MOBillMgrApproveResult}", contractPaymentMap.get("${RiskDeptMgrApproveResult}"));
             contractPaymentMap.put("${MOBillMgrApproveComment}", contractPaymentMap.get("${RiskDeptMgrApproveComment}"));
        }else if (contractPaymentMap.get("${MOAssistantApproveOperator}") != null) {
          contractPaymentMap.put("${MOBillMgrApproveOperator}", contractPaymentMap.get("${MOAssistantApproveOperator}"));
         contractPaymentMap.put("${MOBillMgrApproveTime}", contractPaymentMap.get("${MOAssistantApproveTime}"));
         contractPaymentMap.put("${MOBillMgrApproveResult}", contractPaymentMap.get("${MOAssistantApproveResult}"));
         contractPaymentMap.put("${MOBillMgrApproveComment}", contractPaymentMap.get("${MOAssistantApproveComment}"));
        }else if (contractPaymentMap.get("${MOBillManagerApproveOperator}") != null) {
            contractPaymentMap.put("${MOBillMgrApproveOperator}", contractPaymentMap.get("${MOBillManagerApproveOperator}"));
            contractPaymentMap.put("${MOBillMgrApproveTime}", contractPaymentMap.get("${MOBillManagerApproveTime}"));
            contractPaymentMap.put("${MOBillMgrApproveResult}", contractPaymentMap.get("${MOBillManagerApproveResult}"));
            contractPaymentMap.put("${MOBillMgrApproveComment}", contractPaymentMap.get("${MOBillManagerApproveComment}"));
        }else if (contractPaymentMap.get("${MOBillMgrApproveOperator}") == null) {
            contractPaymentMap.put("${MOBillMgrApproveOperator}", "");
            contractPaymentMap.put("${MOBillMgrApproveTime}", "");
            contractPaymentMap.put("${MOBillMgrApproveResult}", "");
            contractPaymentMap.put("${MOBillMgrApproveComment}", "");
        }
        
        if (contractPaymentMap.get("${TraderApproveOperator}") != null) {
             contractPaymentMap.put("${BizDeptMgrApproveOperator}", contractPaymentMap.get("${TraderApproveOperator}"));
             contractPaymentMap.put("${BizDeptMgrApproveTime}", contractPaymentMap.get("${TraderApproveTime}"));
             contractPaymentMap.put("${BizDeptMgrApproveResult}", contractPaymentMap.get("${TraderApproveResult}"));
             contractPaymentMap.put("${BizDeptMgrApproveComment}", contractPaymentMap.get("${TraderApproveComment}"));
        }
        
        if (contractPaymentMap.get("${MOContractMgrApproveOperator}") != null) {
            contractPaymentMap.put("${MOMgrApproveOperator}", contractPaymentMap.get("${MOContractMgrApproveOperator}"));
            contractPaymentMap.put("${MOMgrApproveTime}", contractPaymentMap.get("${MOContractMgrApproveTime}"));
            contractPaymentMap.put("${MOMgrApproveResult}", contractPaymentMap.get("${MOContractMgrApproveResult}"));
            contractPaymentMap.put("${MOMgrApproveComment}", contractPaymentMap.get("${MOContractMgrApproveComment}"));
        }else if (contractPaymentMap.get("${MOManagerApproveOperator}") != null) {
            contractPaymentMap.put("${MOMgrApproveOperator}", contractPaymentMap.get("${MOManagerApproveOperator}"));
            contractPaymentMap.put("${MOMgrApproveTime}", contractPaymentMap.get("${MOManagerApproveTime}"));
            contractPaymentMap.put("${MOMgrApproveResult}", contractPaymentMap.get("${MOManagerApproveResult}"));
            contractPaymentMap.put("${MOMgrApproveComment}", contractPaymentMap.get("${MOManagerApproveComment}"));
        }else if (contractPaymentMap.get("${MOMgrApproveOperator}") == null) {
            contractPaymentMap.put("${MOMgrApproveOperator}", "");
            contractPaymentMap.put("${MOMgrApproveTime}", "");
            contractPaymentMap.put("${MOMgrApproveResult}", "");
            contractPaymentMap.put("${MOMgrApproveComment}", "");
        }
        
        if (contractPaymentMap.get("${FinDeptMgrApproveOperator}") == null) {
            contractPaymentMap.put("${FinDeptMgrApproveOperator}", "");
            contractPaymentMap.put("${FinDeptMgrApproveTime}", "");
            contractPaymentMap.put("${FinDeptMgrApproveResult}", "");
            contractPaymentMap.put("${FinDeptMgrApproveComment}", "");
        }

        Set<String> quantityPeriod = new HashSet<String>();
        quantityPeriod.add(StringConstants.Contract_Value);
        quantityPeriod.add(StringConstants.ALL_ACTUAL);
        quantityPeriod.add(StringConstants.ALL_LOAD);
        quantityPeriod.add(StringConstants.ALL_DISPORT_CIQ);
        quantityPeriod.add(StringConstants.ALL_DISPORT_SGS);
        
        List<Contractresource> resourceList = new ArrayList<Contractresource>();
        Map<Integer, List<Ladingbill>> blListMap = new HashMap<Integer, List<Ladingbill>>();
        Set<Integer> contractSet = new HashSet<Integer>();
        
        // 获取付款所针对的付款明细
        List<ContractPaymentDetail> contractPaymentDetails = 
        		contractPaymentDetailService.findByPayment(contractPayment);
        for (ContractPaymentDetail contractPaymentDetail : contractPaymentDetails) {
            // 从付款明细中获取发票
            ContractInvoice contractInvoice = contractPaymentDetail.getContractInvoice();
            if (contractInvoice == null)
            	continue;
            
            Contract contract = null;
            Set<String> paymentTermSet = new HashSet<String>();
            // 根据发票查寻发票明细(费用的封装)
            List<ContractInvoiceDetail> contractInvoiceDetails = 
            		contractInvoiceDetailService.findByContractInvoice(contractInvoice);
            for (ContractInvoiceDetail contractInvoiceDetail : contractInvoiceDetails) {
                // 从发票明细中获取费用
                ContractCost contractCost = contractInvoiceDetail.getContractCost();
                if (contractCost == null) 
                    continue;
                
                if (contractPayment.getPaymentTerm() != null)
                	paymentTermSet.add(contractPayment.getPaymentTerm().getName());
                else if(contractCost.getPaymentTerm() != null)
                	paymentTermSet.add(contractCost.getPaymentTerm().getName());
                
                // 从费用中获取合同
                if (contract == null && contractCost.getContract() != null)
                	contract = contractCost.getContract();
                
                // 从费用中获取资源
                Contractresource contractresource = contractCost.getContractresource();
                if (contractresource == null)
                	continue;
                
                List<Ladingbill> blList = null;
                if (blListMap.containsKey(contractresource.getId()))
                	blList = blListMap.get(contractresource.getId());
                else {
                	resourceList.add(contractresource);
                	
                	blList = new ArrayList<Ladingbill>();
                	blListMap.put(contractresource.getId(), blList);
                }
                
                Ladingbill bl = null;
                if (contractCost.getBl() != null) {
                    bl = contractCost.getBl();
                } else {
                	String[] str_blRef=StringUtils.ObjectToString(contractCost.getQuantityPeriodName()).split("\\|");
                	String blRef = str_blRef[0];
    				
    				if (str_blRef.length == 1 && quantityPeriod.contains(blRef)) {
    					blList.addAll(billLadingService.findByResource(contractresource));
    					
    				} else {
        				bl = billLadingService.findByResourceAndBlRef(contractresource, blRef);
        				contractCost.setBl(bl);
    				}
                }
                
                if (bl != null) {
                	blList.add(bl);
                }
            }
            
            StringBuffer paymentTerm = new StringBuffer();
            paymentTerm.append(NumberUtils.toString(contractInvoice.getPercentage())).append("% ");
            if (contractInvoice.getInvoiceType() != null) {
            	paymentTerm.append(contractInvoice.getInvoiceType().getName()).append(" ");
            }
            if (contract.getPaymentTermId() != null) {
            	paymentTerm.append("under ");
            	
            	if (paymentTermSet.size() == 1) {
            		paymentTerm.append(paymentTermSet.toArray()[0].toString());
            	} else {
            		if (paymentTermSet.contains("LC+TT"))
            			paymentTerm.append("LC+TT");
            		else
            			paymentTerm.append("L/C+TT");
            	}
            }
            
            paymentTermList.add(paymentTerm.toString());
            
            invoiceRef.append(invoiceRef.length() == 0 ? "" : "\r\n")
            .append(contractInvoice.getCounterpartyRef()==null||contractInvoice.getCounterpartyRef().length()==0?contractInvoice.getInvoiceRef():contractInvoice.getCounterpartyRef());
            
            if (contract != null && !contractSet.contains(contract.getId())) {
            	countractRef.append(contract.getContractId()).append("/");
            	
            	contractSet.add(contract.getId());
            	
            	if (contract.getProfitCenter() != null) {
                	departmentName.append(contract.getProfitCenter().getName()).append("/");
                }
            }
        }
		
        deleteChar(countractRef);
        deleteChar(departmentName);
        

		List<ContractStatus> activeStatusList = new ArrayList<>();
		activeStatusList.addAll(contractStatusService.findByActiveResourceFlag("0"));
		activeStatusList.addAll(contractStatusService.findByActiveResourceFlag("1"));
		activeStatusList.addAll(contractStatusService.findByActiveResourceFlag("2"));
		
        // 下家
        List<String> regardAsList = new ArrayList<>();
        Set<String> dateSet = new HashSet<String>();
        Set<String> resourceRefSet = new HashSet<String>();
        Set<String> refSet = new HashSet<String>();
        for (Contractresource contractresource : resourceList) {
        	List<ContractShipmentEvent> events = 
                    contractShipmentEventService.findByContractresourceAndEventId(contractresource, eventType);
            List<Contractresource> cpresourceList = new ArrayList<Contractresource>();
            if(contractresource.getContract().getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER){
            	cpresourceList.addAll(contractresourceService.findByCounterpartyActiveResourceId(contractresource.getId(),activeStatusList));
            }else{
            	cpresourceList.add(contractresource);
            }
        	
            if (!ObjectUtils.isEmpty(events)) {
                for (ContractShipmentEvent event : events) {
                    if (event.getVessel() != null) {
                    	shipName.append(event.getVessel().getName()).append("/");
                        break;
                    }
                }
            }
        	
        	commodityName.append(commodityService.findById(contractresource.getCommodityId()).getCnName()).append("/");
        	
        	if (!StringUtils.isTrimEmpty(contractresource.getPriceDetail())) {
        		priceShortForm.append(contractresource.getPriceDetail()).append("/");
        	}
        	
        	String uint = "WMT";
        	if (contractresource.getUint() != null)
        		uint = contractresource.getUint().getName();
        	
        	List<Ladingbill> blList = blListMap.get(contractresource.getId());
        	if (blList.size() > 0) {
        		quantity.append(quantity.length() == 0 ? "" : "\r\n").append(contractresource.getResourceRef()).append(" ");
        		
        		Set<Integer> blSet = new HashSet<>();
        		String date = "";
        		for (Ladingbill bl : blList) {
        			if (!blSet.contains(bl.getId())) {
        				if (bl.getWeight() != null) {
            				quantity.append(blSet.size() == 0 ? "" : " /").append(df.format(bl.getWeight())).append(uint);
            			}
        				
        				blSet.add(bl.getId());
        			}
        			
        			if (bl.getIssueDate() != null && date.equals(""))
        				date = sdf.format(bl.getIssueDate());
            	}
        		
        		issueDate.append(issueDate.length() == 0 ? "" : " /")
        		.append(contractresource.getResourceRef()).append(" ")
        		.append(date);
        		
        		dateSet.add(date);
        	}
        	
        	Contract contract = contractresource.getContract();
        	if (contract.getRoleId().getId().intValue() == ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getId()) {
        		if(contractresource.getCounterpartyResource()!=null){
	        		if (!refSet.contains(contractresource.getCounterpartyResource().getResourceRef())) {
	        			refSet.add(contractresource.getCounterpartyResource().getResourceRef());
	        			resourceRef.append(contractresource.getCounterpartyResource().getResourceRef()).append("/");
	        		}
        		}
        	} else {
        		if (!refSet.contains(contractresource.getResourceRef())) {
            		refSet.add(contractresource.getResourceRef());
            		resourceRef.append(contractresource.getResourceRef()).append("/");
            	}
        	}
        	
        	Letterofcredit letterofcredit = contractPayment.getLc();
        	if (letterofcredit!=null&&letterofcredit.getStatus() != null
        				&& (letterofcredit.getStatus().getId() == ItemConstants.ITEM_Bank_Issued
        				|| letterofcredit.getStatus().getId() == ItemConstants.ITEM_LC_AMEND
        				|| letterofcredit.getStatus().getId() == ItemConstants.ITEM_LC_AMEND_SUBMIT
        				|| letterofcredit.getStatus().getId() == ItemConstants.ITEM_LC_Submited
        				|| letterofcredit.getStatus().getId() == ItemConstants.ITEM_LC_AMEND_REJECT
        				|| letterofcredit.getStatus().getId() == ItemConstants.ITEM_LC_EXPRIED)
        	) {
            		if (!StringUtils.isTrimEmpty(letterofcredit.getLcReference())) {
            			lcNO.append(letterofcredit.getLcReference()).append("/");
            		}
            		
            		if (letterofcredit.getIssueBank() != null) {
            			bankName.append(letterofcredit.getIssueBank().getCompanyName()).append("/");
            		}
        	}
        	
			
			if(letterofcredit==null) {
				List<LcResourceMapping> mapList = new Vector();
				if(contractresource.getCounterpartyResource() !=null) {
					mapList = lcResourceService.findByResource(contractresource.getCounterpartyResource());
				}else {
					mapList = lcResourceService.findByResource(contractresource);
				}
				
				for (LcResourceMapping map : mapList) {
            		if (map.getLetterofcredit() == null) 
            			continue;
            		
            		Letterofcredit resourceletterofcredit = map.getLetterofcredit();
            		
	        		if (!StringUtils.isTrimEmpty(resourceletterofcredit.getLcReference())) {
	        			lcNO.append(resourceletterofcredit.getLcReference()).append("/");
	        		}
	        		
	        		if (resourceletterofcredit.getIssueBank() != null) {
	        			bankName.append(resourceletterofcredit.getIssueBank().getCompanyName()).append("/");
        		}
				}
			}
			
            for (Contractresource resource : cpresourceList) {
            	if (resource != null) {
            		StringBuffer regardAs = new StringBuffer();
            		
            		String u = "WMT";
                	if (resource.getUint() != null)
                		u = resource.getUint().getName();
                	
            		regardAs.append(regardAs.length() == 0 ? "" : "\r\n")
            		.append(contractresource.getResourceRef()).append(" ");
            		
            		resourceRefSet.add(resource.getResourceRef());
            		
					if (resource.getContract() != null && resource.getContract().getRegardCounterpartyId() != null)
						regardAs.append("销售").append(resource.getContract().getRegardCounterpartyId().getCompanyCode())
								.append(" "+resource.getContract().getContractId()+" ");
            		
            		BigDecimal totalQty = billLadingService.getLoadTotalQty(resource);
            		if(totalQty!=null && totalQty.compareTo(new BigDecimal(0))>0){
            			regardAs.append(NumberUtils.toString(totalQty)).append(u).append(" ");
            		}else{
            			//没有提单量就显示合同量
            			regardAs.append(NumberUtils.toString(resource.getQuantity())).append(u).append(" ");
            		}
            		
            		List<LcResourceMapping> mapList = lcResourceService.findByResource(resource);
            		if (ObjectUtils.isEmpty(mapList)) {
            			regardAs.append("未开证");
            			regardAsList.add(regardAs.toString());
            		} else {
            			boolean issuing = false;
            			for (LcResourceMapping map : mapList) {
                    		if (map.getLetterofcredit() == null) 
                    			continue;
                    		
                    		Letterofcredit resourceletterofcredit = map.getLetterofcredit();
                    		if (resourceletterofcredit.getStatus() != null
                    				&& (resourceletterofcredit.getStatus().getId() == ItemConstants.ITEM_Bank_Issued
                    				|| resourceletterofcredit.getStatus().getId() == ItemConstants.ITEM_LC_AMEND
                    				|| resourceletterofcredit.getStatus().getId() == ItemConstants.ITEM_LC_AMEND_SUBMIT
                    				|| resourceletterofcredit.getStatus().getId() == ItemConstants.ITEM_LC_Submited
                    				|| resourceletterofcredit.getStatus().getId() == ItemConstants.ITEM_LC_AMEND_REJECT
                    				|| resourceletterofcredit.getStatus().getId() == ItemConstants.ITEM_LC_EXPRIED)) {
                    			issuing = true;
                    			break;
                    		}
                    	}
            			
            			regardAs.append(issuing ? "已开证" : "未开证");
            			
            			regardAsList.add(regardAs.toString());
            		}
            		
            		
            	}
            }
            
				if(cpresourceList.size()==0){
					StringBuffer regardAs = new StringBuffer();
					regardAs.append(contractresource.getResourceRef()).append(" 暂无销售");
					regardAsList.add(regardAs.toString());
				}

        }
       
        deleteChar(shipName);
        deleteChar(resourceRef);
        deleteChar(commodityName);
        deleteChar(priceShortForm);
        deleteChar(lcNO);
        deleteChar(bankName);
        
        // BE-349 公司名称统一为 PSU付款联系单
        contractPaymentMap.put("${CompanyCode}", applicationConfiguration.getDefaultIntLE().getCompanyCode());
 
        if(departmentName.toString().contains("FOX")) {
        	 contractPaymentMap.put("${CompanyCode}", "FOX Chem");
        }
        	
        // 部门 Int. BU
        contractPaymentMap.put("${DepartmentName}", departmentName.toString());
        // 日期
        contractPaymentMap.put("${PaymentDate}",
                contractPayment.getCreateTime() == null ? "" : contractPayment.getCreateTime().toString());
        // 船名
        contractPaymentMap.put("${ShipName}", shipName.toString());
        // 资源号
        contractPaymentMap.put("${ResourceRef}", resourceRef.toString());
        // 货物
        contractPaymentMap.put("${CommodityName}", commodityName.toString());
        // 付款性质
        contractPaymentMap.put("${PaymentTerm}", paymentTermList);
        // 发票号
        contractPaymentMap.put("${InvoiceRef}", invoiceRef.toString());
        // 单位全称
        contractPaymentMap.put("${CompanyName}",
                contractPayment.getCounterparty() == null ? "" : contractPayment.getCounterparty().getCompanyName());
        // 信用证号
        contractPaymentMap.put("${LCNO}", lcNO.toString());
        // 开证行
        contractPaymentMap.put("${BankName}", bankName.toString());
        // 提单量
        contractPaymentMap.put("${Quantity}", quantity.toString());
        // 提单日期
        contractPaymentMap.put("${LadingDate}", issueDate.toString());
        if (dateSet.size() == 1) {
        	contractPaymentMap.put("${LadingDate}", (String) dateSet.toArray()[0]);
        }
        // 合同号
        contractPaymentMap.put("${ContractRef}", countractRef.toString());
        //进口价格
        contractPaymentMap.put("${PriceShortForm}", priceShortForm.toString());
        // 币种
        contractPaymentMap.put("${Currency}",
                contractPayment.getCurrency() == null ? "" : contractPayment.getCurrency().getName());
        
        String currency = StringUtils.ObjectToString(contractPaymentMap.get("${Currency}"));
        if (currency.equals("USD") || currency.equals("")) {
        	currency = "US\\$";
        }
        // 金额
        contractPaymentMap.put("${Amount}",
        		currency + " " + (contractPayment.getAmount() == null ? "0.00" : df.format(contractPayment.getAmount())));
        
        // 下家 
        // 如有销售合同显示合同买方“Regard as”,如多个要分别对应销售的资源和买方及相对应的数量
        contractPaymentMap.put("${RegardAs}", regardAsList);
        if (ObjectUtils.isEmpty(regardAsList)) {
        	contractPaymentMap.put("${RegardAs}", "暂无");
        }

        // 最晚付款日
        contractPaymentMap.put("${DueDate}",
                contractPayment.getPaymentDueDate() == null ? "" : sdf.format(contractPayment.getPaymentDueDate()));
        
        // 付款备注
        if(contractPayment.getDetail()!=null){
        	contractPaymentMap.put("${detail}", StringUtils.ObjectToString(contractPayment.getDetail()).replaceAll("\\$", "D"));
        }else{
        	contractPaymentMap.put("${detail}","");
        }
        
        System.out.println("Data:"+contractPaymentMap.toString());
         
        return contractPaymentMap;
    }
	
    private void deleteChar(StringBuffer buffer) {
        if (buffer.length() > 0)
            buffer.deleteCharAt(buffer.length() - 1);
    }
}
