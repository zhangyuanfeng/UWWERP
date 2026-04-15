package com.bpt.activiti.listener;

import java.util.List;
import java.util.Vector;

import org.activiti.engine.IdentityService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.el.FixedValue;
import org.activiti.engine.identity.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.Commodity;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Contractresource;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LongTermContract;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyDepartmentService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LCService;
import com.bpt.service.LongTermContractService;
import com.bpt.service.email.Email;
import com.bpt.service.email.SystemEmailService;
import com.bpt.util.NumberUtils;
import com.constant.ItemEnum;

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
	private ApplicationConfiguration applicationConfiguration;
	@Autowired
	public LCService lcService;

	@Autowired
	public LCResourceService lcResourceService;

	@Autowired
	public ContractPaymentDetailService contractPaymentDetailService;

	@Autowired
	public ContractInvoiceDetailService contractInvoiceDetailService;

	@Autowired
	public ContractInvoiceService contractInvoiceService;

	@Autowired
	public ContractPaymentService contractPaymentService;

	@Autowired
	public ContractService contractService;
	
	@Autowired
	public CommodityService commodityService;
	
	@Autowired
	public ContractresourceService contractresourceService;

	@Autowired
	public LongTermContractService longTermContractService;

	@Autowired
	public SystemEmailService systemEmailService;

	@Autowired
	private IdentityService identityService;

	private final Logger logger = LoggerFactory.getLogger(GetCandidateListinerImpl.class);

	private FixedValue department;

	private FixedValue role;

	private FixedValue team;

	public void notify(DelegateTask delegateTask) {

		String costId = (String) delegateTask.getVariable("eventId");

		String costType = (String) delegateTask.getVariable("eventType");

		//String value = (String) delegateTask.getVariable("costCenter");

		CompanyTeam departmentValue = new CompanyTeam();

		String approveDetail = ""; 
		
		String commodityGroup = "";

		if (costType.equals("LongTermContract")) {

			LongTermContract contract = longTermContractService.findById(NumberUtils.parseInt(costId));
			if (contract != null) {
				departmentValue = contract.getIntBu();
				approveDetail = contract.getLtContractRef();
			}
		}

		if (costType.equals("Contract")) {

			Contract contract = contractService.findById(NumberUtils.parseInt(costId));
			if (contract != null) {
				departmentValue = contract.getProfitCenter();
				approveDetail = contract.getContractId();
				
				List<Contractresource> comList = contractresourceService.findByContract(contract);
				
				for(Contractresource com:comList) {
					Commodity comdoity = commodityService.findById(com.getCommodityId());
					if(comdoity!=null&&(comdoity.getGroup().getId().intValue()==ItemEnum.getInstance().COMMODITY_GROUP_N.getId())) {
						commodityGroup = "生铁方坯镍矿";
					}else if(comdoity!=null&&comdoity.getDescription()!=null&&(comdoity.getDescription().contains("生铁")||comdoity.getDescription().contains("方坯")||comdoity.getDescription().contains("HBI"))) {
						commodityGroup = "生铁方坯镍矿";
					}
				}
			}
		} 

		if (costType.equals("LC")) {
			Letterofcredit LC = lcService.findById(NumberUtils.parseInt(costId));
			if (LC != null) {
				List<LcResourceMapping> lcmappingList = lcResourceService.findByLetterofcredit(LC);
				if (lcmappingList.size() > 0) {
					LcResourceMapping lcmapping = lcmappingList.get(0);
					departmentValue = lcmapping.getResource().getContract().getProfitCenter();
					approveDetail = lcmapping.getResource().getResourceRef();
				}
			}
		}

		if (costType.equals("Payment") || costType.equals("PaymentCancel")) {
			ContractPayment contractPayment = contractPaymentService.findById(NumberUtils.parseInt(costId));
			if (contractPayment != null) {
				List<ContractPaymentDetail> paymentDetailList = contractPaymentDetailService
						.findByPayment(contractPayment);
				if (paymentDetailList.size() > 0) {
					ContractPaymentDetail paymentDetail = paymentDetailList.get(0);
					ContractInvoice invoice = paymentDetail.getContractInvoice();
					List<ContractInvoiceDetail> invoiceDetailLists = contractInvoiceDetailService
							.findByContractInvoice(invoice);
					if (invoiceDetailLists.size() > 0) {
						ContractInvoiceDetail invoiceDetail = invoiceDetailLists.get(0);
						ContractCost cost = invoiceDetail.getContractCost();
						departmentValue = cost.getContract().getProfitCenter();
					}
				}
				approveDetail = contractPayment.getPaymentRef();
			}
		}

		if (costType.equals("Invoice")) {
			ContractInvoice contractInovice = contractInvoiceService.findById(NumberUtils.parseInt(costId));
			logger.info("Invoice:"+costId+" "+contractInovice);
			if (contractInovice != null){
				approveDetail = contractInovice.getInvoiceRef();
				logger.info("InvoiceRef:"+approveDetail);
				List<ContractInvoiceDetail> invoiceDetailLists = contractInvoiceDetailService
						.findByContractInvoice(contractInovice);
				logger.info("invoiceDetailLists:"+invoiceDetailLists.size());
				if (invoiceDetailLists.size() > 0) {
					ContractInvoiceDetail invoiceDetail = invoiceDetailLists.get(0);
					ContractCost cost = invoiceDetail.getContractCost();
					departmentValue = cost.getContract().getProfitCenter();
					logger.info("departmentValue:"+departmentValue.getName());
				}
			}
		}

		String candidateGroup = "";
		if (departmentValue.getCostCenterCode() != null
				&& department.getValue(delegateTask).toString().equalsIgnoreCase("Business Department")) {
			candidateGroup = departmentValue.getCostCenterCode() + role.getValue(delegateTask).toString();
			delegateTask.addCandidateGroup(candidateGroup);
		} else {
			if (team != null && team.getValue(delegateTask) != null
					&& team.getValue(delegateTask).toString().length() > 1) {
				logger.info("team:" + team.getValue(delegateTask).toString());
				logger.info("department:" + department.getValue(delegateTask).toString());
				CompanyTeam assignTeam = companyTeamService.findByTeamNameAndDepartmentName(
						team.getValue(delegateTask).toString(), department.getValue(delegateTask).toString());
				if (assignTeam != null) {
					if(department.getValue(delegateTask).toString().equalsIgnoreCase("Middle Office")&&
							assignTeam.getName().equalsIgnoreCase("MO Contract Team")&&commodityGroup.equalsIgnoreCase("生铁方坯镍矿")) {
						candidateGroup = "1010606" + role.getValue(delegateTask).toString();
						delegateTask.addCandidateGroup(candidateGroup);
					}else{
						candidateGroup = assignTeam.getCostCenterCode() + role.getValue(delegateTask).toString();
						delegateTask.addCandidateGroup(candidateGroup);
					}
				} else {
					CompanyTeam assignTeam2 = companyTeamService.findByTeamName(team.getValue(delegateTask).toString());
					if (assignTeam2 != null
							&& department.getValue(delegateTask).toString().equalsIgnoreCase("Middle Office")) {
						candidateGroup = assignTeam2.getCostCenterCode() + role.getValue(delegateTask).toString();
						delegateTask.addCandidateGroup(candidateGroup);
					} else {
						CompanyDepartment olddepartment = companyDepartmentService.findByCompanyAndName(
								applicationConfiguration.getDefaultIntLE(),
								department.getValue(delegateTask).toString());
						candidateGroup = olddepartment.getDepartmentCode() + role.getValue(delegateTask).toString();
						delegateTask.addCandidateGroup(candidateGroup);
					}
				}
			} else if (departmentValue.getCostCenterCode() != null) {
				CompanyDepartment olddepartment = companyDepartmentService.findByCompanyAndName(
						departmentValue.getDepartment().getCompany(), department.getValue(delegateTask).toString());
				candidateGroup = olddepartment.getDepartmentCode() + role.getValue(delegateTask).toString();
				delegateTask.addCandidateGroup(candidateGroup);
			} else {
				CompanyDepartment olddepartment = companyDepartmentService.findByCompanyAndName(
						applicationConfiguration.getDefaultIntLE(), department.getValue(delegateTask).toString());
				candidateGroup = olddepartment.getDepartmentCode() + role.getValue(delegateTask).toString();
				delegateTask.addCandidateGroup(candidateGroup);
			}
		}

		if (!candidateGroup.equals("")) {
			List<User> userList = identityService.createUserQuery().memberOfGroup(candidateGroup).list();
			List<String> addressesList = new Vector<>();

			for (User user : userList) {
				if (user.getEmail() != null) {
					addressesList.add(user.getEmail());
				}
			}

			if (addressesList.size() > 0) {
				try {
					Email email = new Email();
					email.setSubject("There is a " + costType + " task " + approveDetail + " pending your approve");
					email.setContent("There is a " + costType + " task " + approveDetail
							+ " pending your approve. Pls login system to approve.");
					systemEmailService.sendEmail(email, addressesList);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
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

	public FixedValue getTeam() {
		return team;
	}

	public void setTeam(FixedValue team) {
		this.team = team;
	}

}