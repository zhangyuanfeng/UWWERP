package com.bpt.service;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.repository.ContractInvoiceDetailRepository;
import com.bpt.repository.ContractInvoiceRepository;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;

@Service
public class ContractInvoiceService {

	@Autowired
	private ContractInvoiceRepository contractInvoiceRepository;

	@Autowired
	private ContractInvoiceDetailRepository contractInvoiceDetailRepository;
	
	@Autowired
	private JdbcTemplate jdbcTemplate;

	public ContractInvoice findById(Integer id) {
		return contractInvoiceRepository.findById(id);
	}
	
	public ContractInvoice findByApprovedInvoiceRef(String id){
		return contractInvoiceRepository.findByInvoiceRef(id).stream().filter(x->x.getInvoiceStatusId().getId() == ItemEnum.getInstance().INV_STATUS_Approved.getId()).findFirst().get();
	}

	public ContractInvoice findByInvoiceRefAndStatus(String id, String status){
		return contractInvoiceRepository.findByInvoiceRef(id).stream().filter(x->x.getInvoiceStatusId().getName().equalsIgnoreCase(status)).findFirst().get();
	}
	
	public String findInvoiceRefById(Integer id) {
		// return contractInvoiceRepository.findInvoiceRefById(id);
		ContractInvoice invoice = contractInvoiceRepository.findById(id);
		if(invoice!=null)
			return invoice.getInvoiceRef();
		else
			return "";
	}

	public List<ContractInvoice> findByContract(Contract contract) {
		return contractInvoiceDetailRepository.findContractInvoiceByContract(contract);
	}

	public List<ContractInvoice> findByPaymentStatus(Item status) {
		return contractInvoiceRepository.findByInvoiceStatusId(status);
	}

	public ContractInvoice save(ContractInvoice contract) {
		return contractInvoiceRepository.save(contract);
	}

	public void delete(ContractInvoice contract) {
		contractInvoiceRepository.delete(contract);
	}

	public List<ContractInvoice> findAll() {
		return (List<ContractInvoice>) contractInvoiceRepository.findAll();
	}

	public List<ContractInvoice> findByInvoiceByCompanyAndContract(String companyCode, String contractId) {
		if (StringUtils.isTrimEmpty(companyCode) && StringUtils.isTrimEmpty(contractId)) {
			return new ArrayList<ContractInvoice>();
		}
		
		if (StringUtils.isTrimEmpty(companyCode)) {
			contractId = StringUtils.trimSpaces(contractId).toLowerCase();
			
			return contractInvoiceRepository.findByInvoiceByContract(contractId);
		}
		
		if (StringUtils.isTrimEmpty(contractId)) {
			return contractInvoiceRepository.findByInvoiceByCompany(companyCode);
		}
		
		
		return contractInvoiceRepository.findByInvoiceByCompanyAndContract(companyCode, contractId);
	}

	public List<ContractInvoice> findByStatusId(Item itemstatusId) {
		return contractInvoiceRepository.findByInvoiceStatusId(itemstatusId);
	}
	
	/**
	 * InvoiceRef自动生成
	 * 生成规则如下
		进口合同 
		P/ + 资源号 + - + AD/P/PA/F/DN/CN + 流水号 （例如 P/P1703113NMF01-P01）
		出口合同 
		S/ + 进口资源号 + - + AD/P/PA/F/DN/CN + 流水号 （例如 S/P1703113NMF01-P01）
		其中 AD/P/PA/F/DN/CN 由 invoiceTypeId 决定
		Advance Invoice- AD
		Provision Invoice - P
		Adjustment Invoice - PA
		Final Invoice - F
		Debet Note - DN
		Credit Note -CN
	 * @param resource
	 * @param contract
	 * @param contractInvoice
	 * @return
	 */
	public String findInvoiceRef(Contractresource resource, Contract contract, ContractInvoice contractInvoice) {
		String prefix = "";
		String resourceRef = "";
		
		Contract contractTmp = contract;
		if (contractTmp != null) {
			if (contractTmp.getRoleId() != null
					&& contractTmp.getRoleId().getId() != null
					&& contractTmp.getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER){
				prefix = "S/";
				if (resource.getCounterpartyResource()!=null)
					resourceRef = resource.getCounterpartyResource().getResourceRef();
				else
					resourceRef = resource.getResourceRef();
			} else { 
				prefix = "P/";
				resourceRef = resource.getResourceRef();
			}
		
		}
		
		String invoiceType = "";
		if (contractInvoice.getInvoiceType() != null && contractInvoice.getInvoiceType().getId() != null)
			switch (contractInvoice.getInvoiceType().getId().intValue()) {
			case ItemConstants.ITEM_INVOICE_ADVANCE :
				invoiceType = "AD";
				break;
			case ItemConstants.ITEM_INVOICE_PROVISION :
				invoiceType = "P";
				break;
			case ItemConstants.ITEM_INVOICE_ADJUSTMENT :
				invoiceType = "PA";
				break;
			case ItemConstants.ITEM_INVOICE_FINAL :
				invoiceType = "F";
				break;
			case ItemConstants.ITEM_INVOICE_DEBET_NOTE :
				invoiceType = "DN";
				break;
			case ItemConstants.ITEM_INVOICE_CREDIT_NOTE :
				invoiceType = "CN";
				break;
			default :
				break;
			}
		
		DecimalFormat df = new DecimalFormat("00"); 
		int number = 0;
		if (contractTmp.getRoleId() != null&& contractTmp.getRoleId().getId() != null){
			number = countByContractresourceAndInvoiceType(resource, contract, contractInvoice);
		}
		
		if ((resource == null || resource.getId() == null) 
				&& (contract == null || contract.getId() == null)) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
			
			number += 1;
			
			return sdf.format(new Date()) + (invoiceType.equals("") ? "" : "-") + invoiceType + df.format(number);
		}
		
		number += 1;

		return prefix + resourceRef + "-" + invoiceType + df.format(number);
	}
	
	public Integer countByContractresourceAndInvoiceType(Contractresource resource, Contract contract, ContractInvoice contractInvoice) {
		String sql = "select count(distinct ci.id) "
				+ "from contract_invoice ci "
				+ "left outer join contract_invoice_detail cid on ci.id = cid.invoice_id "
				+ "left outer join contract_cost cc on cid.cost_id = cc.id "
				+ "left outer join contractresource cr on cc.contractresource_id = cr.id ";
				
				if(resource != null && resource.getId() != null && contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER){
					sql += "left outer join contractresource cr2 on cr.counterparty_resource = cr2.id ";	
				}
				
				sql += " where 1=1 ";

		// 添加搜索条件
		if (contractInvoice != null) {
			
			if (contractInvoice.getInvoiceType() != null && contractInvoice.getInvoiceType().getId() != null) 
				sql += " and ci.invoice_type_id=" + contractInvoice.getInvoiceType().getId() + " ";
		}
			
		boolean has = false;
		
		if (resource != null && resource.getId() != null) {
			if(contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER)
				sql += " and cr.id=" + resource.getId() + " ";
			else
				sql += " and cr2.id=" + resource.getCounterpartyResourceId() + " ";
			has = true;
		}
		
		
		if (!has)
			sql += " and DATE_FORMAT(ci.create_time, '%Y-%m-%d')=DATE_FORMAT(NOW(), '%Y-%m-%d') ";
		System.out.println("SQL:"+sql);
		return jdbcTemplate.queryForObject(sql, Integer.class);
	}
	
}
