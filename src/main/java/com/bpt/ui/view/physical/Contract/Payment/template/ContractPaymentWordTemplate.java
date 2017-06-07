package com.bpt.ui.view.physical.Contract.Payment.template;
 
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
 
import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricVariableInstance;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
 
import com.bpt.configure.FtpHelper;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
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
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.UserMemeberService;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
 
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
    private CompanyService companyService;
    @Autowired
    private ContractShipmentEventService contractShipmentEventService;
    @Autowired
    private UserMemeberService userMemberService;
    @Autowired
    private HistoryService historyService;
 
    public void initData(ContractPayment contractPayment, String templateName) {
        this.contractPayment = contractPayment;
        this.templateName = templateName;
    }
 
    private Map<String, String> buildData() {
 
        // 商品名称
        StringBuffer commodityName = new StringBuffer();
        // 资源编号
        StringBuffer resourceRef = new StringBuffer();
        // 合同编号
        StringBuffer countractRef = new StringBuffer();
        // 发票编号
        StringBuffer invoiceRef = new StringBuffer();
        // 提单日期
        StringBuffer issueDate = new StringBuffer();
        // 重量
        StringBuffer quantity = new StringBuffer();
        
        // 设置船信息
        Item eventType = new Item();
        eventType.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
        Ship ship = null;
 
        DecimalFormat df = new DecimalFormat("####,##0.00####");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        // 获取付款所针对的付款明细
        List<ContractPaymentDetail> contractPaymentDetails = contractPaymentDetailService
                .findByPayment(contractPayment);
 
        for (ContractPaymentDetail contractPaymentDetail : contractPaymentDetails) {
            // 从付款明细中获取发票
            ContractInvoice contractInvoice = contractPaymentDetail.getContractInvoice();
            invoiceRef.append(contractInvoice.getInvoiceRef()).append("/");
 
            // 根据发票查寻发票明细(费用的封装)
            List<ContractInvoiceDetail> contractInvoiceDetails = contractInvoiceDetailService
                    .findByContractInvoice(contractInvoice);
 
            for (ContractInvoiceDetail contractInvoiceDetail : contractInvoiceDetails) {
                // 从发票明细中获取费用
                ContractCost contractCost = contractInvoiceDetail.getContractCost();
                if (contractCost == null) 
                    continue;
                
                // 从费用中获取合同
                Contract contract = contractCost.getContract();
                countractRef.append(contract == null ? "" : contract.getContractId()).append("/");
                
                if (contractCost.getBl() != null) {
                    Ladingbill bl = contractCost.getBl();
                    
                    issueDate.append(bl.getIssueDate() == null ? "" : sdf.format(bl.getIssueDate())).append(" / ");
                    quantity.append(bl.getWeight() == null ? "" : df.format(bl.getWeight())).append(" / ");
                }
 
                // 从费用中获取资源
                Contractresource contractresource = contractCost.getContractresource();
                // 费用可能是对整个合同，也可只是针对合同中某个明细开的
                if (contractresource != null) {
                    resourceRef.append(contractresource == null ? "" : contractresource.getResourceRef()).append(" / ");
                    commodityName.append(contractresource == null ? "" : contractresource.getCommodity().getCnName()).append(" / ");
                    
                    if (ship == null) {
                        List<ContractShipmentEvent> events = 
                                contractShipmentEventService.findByContractresourceAndEventId(contractresource, eventType);
                        
                        if (!ObjectUtils.isEmpty(events)) {
                            for (ContractShipmentEvent event : events) {
                                if (event.getVessel() != null) {
                                    ship = event.getVessel();
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }
 
        deleteChar(countractRef);
        deleteChar(resourceRef);
        deleteChar(commodityName);
        deleteChar(invoiceRef);
        deleteChar(issueDate);
        deleteChar(quantity);
 
        // 将信息转换称Map
        Map<String, String> contractPaymentMap = new HashMap<>();
 
        // 生成的子项信息
        contractPaymentMap.put("${ContractRef}", countractRef.toString());
        contractPaymentMap.put("${ResourceRef}", resourceRef.toString());
        contractPaymentMap.put("${CommodityName}", commodityName.toString());
        contractPaymentMap.put("${InvoiceRef}", invoiceRef.toString());
        contractPaymentMap.put("${LadingDate}", issueDate.toString());
        contractPaymentMap.put("${Quantity}", quantity.toString());
 
        // 主项信息
        contractPaymentMap.put("${PaymentDate}",
                contractPayment.getCreateTime() == null ? "" : contractPayment.getCreateTime().toString());
        
        contractPaymentMap.put("${PaymentTerm}",
                contractPayment.getPaymentTerm() == null ? "" : contractPayment.getPaymentTerm().getName());
        
        contractPaymentMap.put("${LCNO}",
                contractPayment.getLc() == null ? "" : contractPayment.getLc().getLcReference());
        
        if (contractPayment.getLc() == null) {
            contractPaymentMap.put("${BankName}", "");
        } else {
            contractPaymentMap.put("${BankName}", contractPayment.getLc().getIssueBank() == null ? ""
                    : contractPayment.getLc().getIssueBank().getCompanyName());
        }
        
        contractPaymentMap.put("${Currency}",
                contractPayment.getCurrency() == null ? "" : contractPayment.getCurrency().getName());
        
        contractPaymentMap.put("${Amount}",
                contractPayment.getAmount() == null ? "US$ 0.00" : "US$ " + df.format(contractPayment.getAmount()));
        
        // BE-349 公司名称统一为 PSU付款联系单
        contractPaymentMap.put("${CompanyCode}", "PSU");
        
        Company PSU = companyService.findByCode("PSU");
        contractPaymentMap.put("${CompanyName}", PSU == null ? "PSU" : PSU.getCompanyName());
        
        CompanyTeam department = null;
        User requester = contractPayment.getRequester();
        if (requester != null) {
            List<UserMemeber> mList = userMemberService.findByUser(requester);
            
            if (!ObjectUtils.isEmpty(mList)) {
                for (UserMemeber memeber : mList) {
                    if (department == null &&
                            memeber.getTeam() != null && memeber.getTeam().getDepartment() != null) {
                        String name = memeber.getTeam().getDepartment().getName();
                        if (name != null && name.toLowerCase().equals("business department")) {
                            department = memeber.getTeam();
                        }
                    }
                }
            }
        }
        
        contractPaymentMap.put("${CounterPartyName}",
                contractPayment.getCounterparty() == null ? "" : contractPayment.getCounterparty().getCompanyName());
        contractPaymentMap.put("${DueDate}",
                contractPayment.getPaymentDueDate() == null ? "" : sdf.format(contractPayment.getPaymentDueDate()));
        
        contractPaymentMap.put("${DepartmentName}", department == null ? "" : StringUtils.ObjectToString(department.getName()));
        contractPaymentMap.put("${ShipName}", ship == null ? "" : StringUtils.ObjectToString(ship.getName()));
        
        if (contractPayment.getUpdateBy() == null) {
            contractPaymentMap.put("${SubmitOperator}", "");
        } else {
            String SubmitOperator = StringUtils.ObjectToString(contractPayment.getUpdateBy().getFirstname());
            SubmitOperator += StringUtils.ObjectToString(contractPayment.getUpdateBy().getLastname());
            contractPaymentMap.put("${SubmitOperator}", SubmitOperator);
        }
        
        if (contractPayment.getUpdateTime() == null) {
            contractPaymentMap.put("${SubmitTime}", "");
        } else {
            contractPaymentMap.put("${SubmitTime}", sdf.format(contractPayment.getUpdateTime()));
        }
        
        List<HistoricProcessInstance> historicProcessInstances = historyService
                .createHistoricProcessInstanceQuery()
                // 流程定义名称
                .processDefinitionKey("PaymentConfirm")
                // 数据类型
                .variableValueEquals("eventType", "Payment")
                // 数据主键
                .variableValueEquals("eventId", contractPayment.getId().toString()).list();
 
        for (HistoricProcessInstance hpi : historicProcessInstances) {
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
        
        if (contractPaymentMap.get("${TeamLeaderApproveOperator}") == null) {
            contractPaymentMap.put("${TeamLeaderApproveOperator}", "");
            contractPaymentMap.put("${TeamLeaderApproveTime}", "");
            contractPaymentMap.put("${TeamLeaderApproveResult}", "");
            contractPaymentMap.put("${TeamLeaderApproveComment}", "");
        }
        
        if (contractPaymentMap.get("${BizDeptMgrApproveOperator}") == null) {
            contractPaymentMap.put("${BizDeptMgrApproveOperator}", "");
            contractPaymentMap.put("${BizDeptMgrApproveTime}", "");
            contractPaymentMap.put("${BizDeptMgrApproveResult}", "");
            contractPaymentMap.put("${BizDeptMgrApproveComment}", "");
        }
        
        if (contractPaymentMap.get("${RiskDeptMgrApproveOperator}") == null) {
            contractPaymentMap.put("${RiskDeptMgrApproveOperator}", "");
            contractPaymentMap.put("${RiskDeptMgrApproveTime}", "");
            contractPaymentMap.put("${RiskDeptMgrApproveResult}", "");
            contractPaymentMap.put("${RiskDeptMgrApproveComment}", "");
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
                // System.out.println("cell :" + key);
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
                // System.out.println("key:" + key);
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
            System.out.println(e.getMessage());
        }
        return new ByteArrayInputStream(target.toByteArray());
        // return new ByteArrayInputStream(source.toByteArray());
    }
 
}
