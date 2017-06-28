package com.bpt.activiti.listener;

import java.util.Date;
import java.util.List;

import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.el.FixedValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.Loi;
import com.bpt.service.CompanyDepartmentService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LCService;
import com.bpt.service.LoiService;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;

/**
 * 指定组任务办理人
 * 
 * @author ZHEN.L
 * 
 */

@Component
public class GetCandidateListinerImpl implements TaskListener {

	private static final long serialVersionUID = -3323445775884905692L;

	@Autowired
	private CompanyTeamService companyTeamService;

	@Autowired
	private CompanyDepartmentService companyDepartmentService;
	
    @Autowired
    public LCService lcService;
    
    @Autowired
    public LoiService loiService;
    
    @Autowired
    public LCResourceService lcResourceService;
    
    @Autowired
    public ContractPaymentDetailService contractPaymentDetailService;
    
    @Autowired
    public ContractInvoiceDetailService contractInvoiceDetailService;
    
	@Autowired
	public ContractPaymentService contractPaymentService;

	@Autowired
	public ContractService contractService;

	private FixedValue department;

	private FixedValue role;

	public void notify(DelegateTask delegateTask) {
		
    	String costId = (String) delegateTask.getVariable("eventId");
    	
    	String costType = (String) delegateTask.getVariable("eventType");

		String value = (String) delegateTask.getVariable("costCenter");
		
		CompanyTeam departmentValue = new CompanyTeam();
		
    	if(costType.equals("Contract")){
    		Contract contract = contractService.findById(NumberUtils.parseInt(costId));
	        if(contract !=null){
	        	departmentValue = contract.getProfitCenter();
	        }
    	}
    	
    	if(costType.equals("LOI")){
    		Loi loi = loiService.findById(NumberUtils.parseInt(costId));
	        if(loi !=null){
	        	departmentValue = loi.getContract().getProfitCenter();
	        }
    	}
    	
    	if(costType.equals("LC")){
    		Letterofcredit LC = lcService.findById(NumberUtils.parseInt(costId));
	        if(LC !=null){
	        	List<LcResourceMapping> lcmappingList = lcResourceService.findByLetterofcredit(LC);
	        	if(lcmappingList.size()>0){
	        		LcResourceMapping lcmapping = lcmappingList.get(0);
	        		departmentValue = lcmapping.getResource().getContract().getProfitCenter();
	        	}
	        }
    	}
    	
		if(costType.equals("Payment")){	
	    	ContractPayment contractPayment = contractPaymentService.findById(NumberUtils.parseInt(costId));
	        if(contractPayment !=null){
	        	List<ContractPaymentDetail> paymentDetailList = contractPaymentDetailService.findByPayment(contractPayment);
	        	if(paymentDetailList.size()>0){
	        		ContractPaymentDetail paymentDetail = paymentDetailList.get(0);
	        		ContractInvoice invoice = paymentDetail.getContractInvoice();
	        		List<ContractInvoiceDetail> invoiceDetailLists = contractInvoiceDetailService.findByContractInvoice(invoice);
	        		if(invoiceDetailLists.size()>0){
	        			ContractInvoiceDetail invoiceDetail = invoiceDetailLists.get(0);
	        			ContractCost cost = invoiceDetail.getContractCost();
	        			departmentValue = cost.getContract().getProfitCenter();
	        		}
	        	}
	        }
    	}
		
		if(departmentValue!=null && departmentValue.getCostCenterCode()!=null && department.getValue(delegateTask).toString().equals("Business Department")){
			delegateTask.addCandidateGroup(departmentValue.getCostCenterCode() + role.getValue(delegateTask).toString());
		}else{
			CompanyTeam team = companyTeamService.findByCostCenterCode(value);
			CompanyDepartment olddepartment = companyDepartmentService
					.findByCompanyAndName(team.getDepartment().getCompany(), department.getValue(delegateTask).toString());
			delegateTask.addCandidateGroup(olddepartment.getDepartmentCode() + role.getValue(delegateTask).toString());
		}
	}

	public FixedValue getDepartment() {
		return department;
	}

	public void setDepartment(FixedValue department) {
		this.department = department;
	}

	public FixedValue getRole() {
		return role;
	}

	public void setRole(FixedValue role) {
		this.role = role;
	}

}