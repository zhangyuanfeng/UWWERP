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
import com.bpt.entity.Loi;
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
import com.bpt.service.LoiService;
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
public class GetTaderCandidateListinerImpl implements TaskListener {

	private static final long serialVersionUID = -3323445775884415692L;

	@Autowired
	public ContractPaymentDetailService contractPaymentDetailService;

	@Autowired
	public ContractPaymentService contractPaymentService;
	
	@Autowired
	public ContractInvoiceService contractInvoicetService;
	
	@Autowired
	public ContractService contractService;
	
	@Autowired
	public ContractInvoiceDetailService contractInvoiceDetailService;
	
	@Autowired
	public LCResourceService lcResourceService;
	
	@Autowired
	public LongTermContractService longTermContractService;

	@Autowired
	public LCService lcService;
	
	@Autowired
	public LoiService loiService;

	@Autowired
	private IdentityService identityService;

	private final Logger logger = LoggerFactory.getLogger(GetTaderCandidateListinerImpl.class);

	private FixedValue department;

	private FixedValue role;

	private FixedValue team;

	public void notify(DelegateTask delegateTask) {

		String costId = (String) delegateTask.getVariable("eventId");

		String costType = (String) delegateTask.getVariable("eventType");


		String traderPerson = "";
		
		logger.info("CostId:"+costId);
		
		logger.info("CostType:"+costType);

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
						traderPerson = cost.getContract().getTraderId().getUserid();
					}
				}
			}
		}
		
		if (costType.equals("Invoice")) {
			ContractInvoice invoice = contractInvoicetService.findById(NumberUtils.parseInt(costId));
			List<ContractInvoiceDetail> invoiceDetailLists = contractInvoiceDetailService
					.findByContractInvoice(invoice);
			if (invoiceDetailLists.size() > 0) {
				ContractInvoiceDetail invoiceDetail = invoiceDetailLists.get(0);
				ContractCost cost = invoiceDetail.getContractCost();
				traderPerson = cost.getContract().getTraderId().getUserid();
			}
		}
		
		if (costType.equals("Contract")) {
			Contract contract = contractService.findById(NumberUtils.parseInt(costId));
			if (contract != null) {
				traderPerson = contract.getTraderId().getUserid();
			}
		}
		
		if (costType.equals("LC")) {
			Letterofcredit LC = lcService.findById(NumberUtils.parseInt(costId));
			if (LC != null) {
				List<LcResourceMapping> lcmappingList = lcResourceService.findByLetterofcredit(LC);
				if (lcmappingList.size() > 0) {
					LcResourceMapping lcmapping = lcmappingList.get(0);
					Contract contract = lcmapping.getResource().getContract();
					traderPerson = contract.getTraderId().getUserid();
				}
			}
		}

		if (costType.equals("LongTermContract")){
			LongTermContract contract = longTermContractService.findById(NumberUtils.parseInt(costId));
			
			logger.info("LTContract:"+contract.getLtContractRef());
			if(contract!=null) {
				traderPerson = contract.getTrader().getUserid();
			}
		}
		
		if (costType.equals("LOI")){
			Loi contract = loiService.findById(NumberUtils.parseInt(costId));
			
			if(contract!=null) {
				traderPerson = contract.getContract().getTraderId().getUserid();
			}
		}
		
		delegateTask.addCandidateUser(traderPerson);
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