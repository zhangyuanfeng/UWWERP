package com.bpt.ui.view.physical.Contract.Payment.template;
 
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricVariableInstance;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.configure.FtpHelper;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BillLadingService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCResourceService;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
 
@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ContractPaymentWordTemplate implements ContractPaymentTemplate {
 
    private ContractPayment contractPayment;
    private String templateName;
 
    @Autowired
    private ApplicationContext context;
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
    private BLResourceMappingService blResourceMappingService;
    @Autowired
    private LCResourceService lcResourceService;
    @Autowired
    private HistoryService historyService;
    private final Logger logger = LoggerFactory.getLogger(ContractPaymentWordTemplate.class);
    		
    public void initData(ContractPayment contractPayment, String templateName) {
        this.contractPayment = contractPayment;
        this.templateName = templateName;
    }
 
    private Map<String, String> buildData() {
    	// 将信息转换称Map
        Map<String, String> contractPaymentMap = new HashMap<>();
        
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
        StringBuffer paymentTerm = new StringBuffer();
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
        // 下家
        StringBuffer regardAs = new StringBuffer();
        // 信用证号
        StringBuffer lcNO = new StringBuffer();
        // 开证行
        StringBuffer bankName = new StringBuffer();

        
        // 设置船信息
        Item eventType = new Item();
        eventType.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
 
        DecimalFormat df = new DecimalFormat("###,###,###,###,###,##0.00####");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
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
                
                if (contractCost.getPaymentTerm() != null)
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
        			if(str_blRef.length > 0){
        				String blRef = str_blRef[0];
        				
        				if (str_blRef.length == 1 && quantityPeriod.contains(blRef)) {
        					blList.addAll(billLadingService.findByResource(contractresource));
        					
        				} else {
            				bl = billLadingService.findByResourceAndBlRef(contractresource, blRef);
            				contractCost.setBl(bl);
        				}
        			}
                }
                
                if (bl != null) {
                	blList.add(bl);
                }
            }
            
            BigDecimal percentage = new BigDecimal(0);
            if (contractInvoice.getAmount() != null && contractInvoice.getAmount().compareTo(new BigDecimal("0")) != 0 
            		&& contractPaymentDetail.getAmount() != null && contractPaymentDetail.getAmount().compareTo(new BigDecimal("0")) != 0) {
            	percentage = contractPaymentDetail.getAmount().multiply(new BigDecimal(100))
                    	.divide(contractInvoice.getAmount(), 2, BigDecimal.ROUND_HALF_UP);
            	
                if (percentage.compareTo(new BigDecimal(1)) >= 0) {
                	percentage = percentage.setScale(0, BigDecimal.ROUND_HALF_UP);
    			} else if (percentage.compareTo(new BigDecimal(0.1)) >= 0) {
    				percentage = percentage.setScale(1, BigDecimal.ROUND_HALF_UP);
    			} else {
                	percentage = new BigDecimal(0.1).setScale(1, BigDecimal.ROUND_HALF_UP);
    			}
            }
            
            
            paymentTerm.append(paymentTerm.length() == 0 ? "" : "\r\n")
            .append(percentage.toString()).append("% ");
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
            
            invoiceRef.append(invoiceRef.length() == 0 ? "" : "\r\n")
            .append(contractInvoice.getInvoiceRef());
            
            if (contract != null && !contractSet.contains(contract.getId())) {
            	countractRef.append(contract.getContractId()).append("/");
            	
            	contractSet.add(contract.getId());
            	
            	if (contract.getCostCenter() != null) {
                	departmentName.append(contract.getCostCenter().getName()).append("/");
                }
            }
        }
 
        deleteChar(countractRef);
        deleteChar(departmentName);
        
        List<Contractresource> cpresourceList = new ArrayList<Contractresource>();
        
        Set<String> dateSet = new HashSet<String>();
        Set<String> resourceRefSet = new HashSet<String>();
        for (Contractresource contractresource : resourceList) {
        	List<ContractShipmentEvent> events = 
                    contractShipmentEventService.findByContractresourceAndEventId(contractresource, eventType);
            
            if (!ObjectUtils.isEmpty(events)) {
                for (ContractShipmentEvent event : events) {
                    if (event.getVessel() != null) {
                    	shipName.append(event.getVessel().getName()).append("/");
                        break;
                    }
                }
            }
        	
            resourceRef.append(contractresource.getResourceRef()).append("/");
        	commodityName.append(contractresource.getCommodity().getCnName()).append("/");
        	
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
        	
        	List<Contractresource> tmpList = contractresourceService.findByCounterpartyResource(contractresource);
        	for (Contractresource resource : tmpList) {
        		if (resourceRefSet.contains(resource.getResourceRef())) {
        			continue ;
        		}
        		
        		cpresourceList.add(resource);
        		resourceRefSet.add(resource.getResourceRef());
        	}
        	
        	List<LcResourceMapping> mapList = lcResourceService.findByResource(contractresource);
        	for (LcResourceMapping map : mapList) {
        		if (map.getLetterofcredit() == null)
        			continue;
        		
        		Letterofcredit letterofcredit = map.getLetterofcredit();
        		if (letterofcredit.getStatus() != null
        				&& letterofcredit.getStatus().getId() == ItemConstants.ITEM_Bank_Issued) {
            		if (!StringUtils.isTrimEmpty(letterofcredit.getLcReference())) {
            			lcNO.append(letterofcredit.getLcReference()).append("/");
            		}
            		
            		if (letterofcredit.getIssueBank() != null) {
            			bankName.append(letterofcredit.getIssueBank().getCompanyName()).append("/");
            		}
        		}
        	}
        }
        
        deleteChar(shipName);
        deleteChar(resourceRef);
        deleteChar(commodityName);
        deleteChar(priceShortForm);
        deleteChar(lcNO);
        deleteChar(bankName);
        
        for (Contractresource resource : cpresourceList) {
        	if (resource != null) {
        		String u = "WMT";
            	if (resource.getUint() != null)
            		u = resource.getUint().getName();
            	
        		regardAs.append(regardAs.length() == 0 ? "" : "\r\n")
        		.append(resource.getResourceRef()).append(" ");
        		
        		if (resource.getContract() != null 
            			&& resource.getContract().getRegardCounterpartyId() != null)
        			regardAs.append("销售").append(resource.getContract().getRegardCounterpartyId().getCompanyCode()).append(" ");
        		
        		BigDecimal totalQty = blResourceMappingService.getLoadTotalQty(resource);
        		regardAs.append(NumberUtils.toString(totalQty)).append(u).append(" ");
        		
        		List<LcResourceMapping> mapList = lcResourceService.findByResource(resource);
        		if (ObjectUtils.isEmpty(mapList)) {
        			regardAs.append("未开证");
        		} else {
        			boolean issuing = false;
        			for (LcResourceMapping map : mapList) {
                		if (map.getLetterofcredit() == null) 
                			continue;
                		
                		Letterofcredit letterofcredit = map.getLetterofcredit();
                		if (letterofcredit.getStatus() != null
                				&& (letterofcredit.getStatus().getId() == ItemConstants.ITEM_LC_Approved
                				|| letterofcredit.getStatus().getId() == ItemConstants.ITEM_Bank_Issued
                				|| letterofcredit.getStatus().getId() == ItemConstants.ITEM_LC_Submited)) {
                			issuing = true;
                			break;
                		}
                	}
        			
        			regardAs.append(issuing ? "已开证" : "未开证");
        		}
        	}
        }
        
        // BE-349 公司名称统一为 PSU付款联系单
        contractPaymentMap.put("${CompanyCode}", "PSU");
 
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
        contractPaymentMap.put("${PaymentTerm}", paymentTerm.toString());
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
        
        String currency = contractPaymentMap.get("${Currency}");
        if (currency.equals("USD") || currency.equals("")) {
        	currency = "US$";
        }
        // 金额
        contractPaymentMap.put("${Amount}",
        		currency + " " + (contractPayment.getAmount() == null ? "0.00" : df.format(contractPayment.getAmount())));
        
        // 下家 
        // 如有销售合同显示合同买方“Regard as”,如多个要分别对应销售的资源和买方及相对应的数量
        contractPaymentMap.put("${RegardAs}", regardAs.toString());
        if (ObjectUtils.isEmpty(resourceRefSet)) {
        	contractPaymentMap.put("${RegardAs}", "暂无");
        }

        // 最晚付款日
        contractPaymentMap.put("${DueDate}",
                contractPayment.getPaymentDueDate() == null ? "" : sdf.format(contractPayment.getPaymentDueDate()));
        
        List<HistoricProcessInstance> historicProcessInstances = historyService
                .createHistoricProcessInstanceQuery()
                // 流程定义名称
                .processDefinitionKey("PaymentConfirm")
                // 数据类型
                .variableValueEquals("eventType", "Payment")
                // 数据主键
                .variableValueEquals("eventId", contractPayment.getId().toString()).list();
 
        for (HistoricProcessInstance hpi : historicProcessInstances) {
            String userName = (String) historyService.createHistoricVariableInstanceQuery()
					.processInstanceId(hpi.getId()).variableName("eventUser").singleResult()
					.getValue();
            
            contractPaymentMap.put("${SubmitOperator}", userName);
            contractPaymentMap.put("${SubmitTime}", sdf.format(hpi.getStartTime()));
            
            List<HistoricTaskInstance> tasks = 
                    historyService
                    .createHistoricTaskInstanceQuery()
                    .processInstanceId(hpi.getId())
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
                        contractPaymentMap.put("${"+ taskName +"Result}", value);
                        break;
                    case "memo":
                        contractPaymentMap.put("${"+ taskName +"Comment}", value);
                        break;
                    default:
                        break;
                    }
                }
            }
        
        }
        
        if (contractPaymentMap.get("${SubmitOperator}") == null) {
        	contractPaymentMap.put("${SubmitOperator}", "");
        	contractPaymentMap.put("${SubmitTime}", "");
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
       }else if (contractPaymentMap.get("${MOBillMgrApproveOperator}") == null) {
           contractPaymentMap.put("${MOBillMgrApproveOperator}", "");
           contractPaymentMap.put("${MOBillMgrApproveTime}", "");
           contractPaymentMap.put("${MOBillMgrApproveResult}", "");
           contractPaymentMap.put("${MOBillMgrApproveComment}", "");
       }
       
       if (contractPaymentMap.get("${BizDeptMgrApproveOperator}") != null) {
       	 contractPaymentMap.put("${MOMgrApproveOperator}", contractPaymentMap.get("${BizDeptMgrApproveOperator}"));
            contractPaymentMap.put("${MOMgrApproveTime}", contractPaymentMap.get("${BizDeptMgrApproveTime}"));
            contractPaymentMap.put("${MOMgrApproveResult}", contractPaymentMap.get("${BizDeptMgrApproveResult}"));
            contractPaymentMap.put("${MOMgrApproveComment}", contractPaymentMap.get("${MOBillMgrApproveComment}"));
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
 
        return contractPaymentMap;
    }
 
    private void deleteChar(StringBuffer buffer) {
        if (buffer.length() > 0)
            buffer.deleteCharAt(buffer.length() - 1);
    }
 
    public void fillDoc(InputStream soruce, OutputStream target, Map<String, String> map) throws IOException {
        // 通过流来创建文件，扩展型高些
        @SuppressWarnings("resource")
        XWPFDocument doc = new XWPFDocument(soruce);
        // 获取文件中表格的迭代器
        Iterator<XWPFTable> tables = doc.getTablesIterator();
        int i = 0;
        while (tables.hasNext()) {
            XWPFTable table = tables.next();
            if (i == 0) {
                fillTabel(table, map);
            }
            i++;
        }
        // 将处理过的文档写入到输出流中
        doc.write(target);
    }
 
    private void fillTabel(XWPFTable table, Map<String, String> obj) {
        List<XWPFTableRow> rows = table.getRows();
        for (XWPFTableRow row : rows) {
            List<XWPFTableCell> cells = row.getTableCells();
            for (XWPFTableCell cell : cells) {
                // String key = cell.getText();
                readParagraph(cell, obj);
            }
        }
    }
 
    private void readParagraph(XWPFTableCell cell, Map<String, String> obj) {
        List<XWPFParagraph> paragraphs = cell.getParagraphs();
        for (XWPFParagraph paragraph : paragraphs) {
            List<XWPFRun> runs = paragraph.getRuns();
            for (XWPFRun run : runs) {
                String key = run.text();
                String value = obj.get(key);
                if (value != null)
                    run.setText(value, 0);
            }
        }
    }
 
    // 根据行模板及数据对象生成新的行
    private static void fillTable(XWPFTable table, int templateIndex, List<Map<String, String>> objs) {
        if (table == null || objs == null)
            return;
        // 获取模版行
        XWPFTableRow rowTemplate = table.getRow(templateIndex);
        List<XWPFTableCell> cells = rowTemplate.getTableCells();
        // 新生成的行在模版行下面
        int pos = templateIndex;
        for (Map<String, String> obj : objs) {
            // 一个对象生个一行
            XWPFTableRow row = table.insertNewTableRow(++pos);
            // 根据模版行中的参数来设置数值
            for (XWPFTableCell cell : cells) {
                // 获取cell中的变量
                String key = cell.getText();
                // 根据变量到obj中取出对应的值
                String value = obj.get(key);
                // 生成一个cell
                XWPFTableCell tempCell = row.createCell();
                // 将值填入到新生成的cell中
                tempCell.setText(value);
            }
        }
        table.removeRow(templateIndex);
    }
 
    @Override
    public InputStream getStream() {
 
        Map<String, String> map = buildData();
        ByteArrayOutputStream source = new ByteArrayOutputStream();
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        try {
            // 从FTP服务器读取模板文件
            FtpHelper ftpHelper = context.getBean(FtpHelper.class, "/ERP/Template/");
            ftpHelper.retrieveFile(templateName, source);
            // 将文件与数据整合
            fillDoc(new ByteArrayInputStream(source.toByteArray()), target, map);
        } catch (Exception e) {
        	logger.warn(e.getMessage());
        }
        return new ByteArrayInputStream(target.toByteArray());
        // return new ByteArrayInputStream(source.toByteArray());
    }
 
}
