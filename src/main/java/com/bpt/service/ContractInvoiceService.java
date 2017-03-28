package com.bpt.service;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.repository.ContractInvoiceDetailRepository;
import com.bpt.repository.ContractInvoiceRepository;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Service
public class ContractInvoiceService {

	@Autowired
	private ContractInvoiceRepository contractInvoiceRepository;

	@Autowired
	private ContractInvoiceDetailRepository contractInvoiceDetailRepository;

	public ContractInvoice findById(Integer id) {
		return contractInvoiceRepository.findById(id);
	}
	
	public ContractInvoice findByInvoiceRef(String id){
		return contractInvoiceRepository.findByInvoiceRef(id);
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
	 * @param invoiceTypeId
	 * @return
	 */
	public String findInvoiceRef(Contractresource resource, int invoiceTypeId) {
		String prefix = "";
		String resourceRef = "";
		if (resource != null && resource.getContract() != null) {
			if (resource.getContract().getRoleId() != null
					&& resource.getContract().getRoleId().getId() != null
					&& resource.getContract().getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER)
				prefix = "S/";
			else 
				prefix = "P/";
			
			if (!StringUtils.isTrimEmpty(resourceRef))
				resourceRef = resource.getResourceRef();
			else if (resource.getContract() != null && !StringUtils.isTrimEmpty(resource.getContract().getContractId()))
				resourceRef = resource.getContract().getContractId();
		}
		
		String invoiceType = "";
		switch (invoiceTypeId) {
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
		case ItemConstants.ITEM_INVOICE_DEBIT_NOTE :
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
		
		if (resource != null && resource.getId() != null)
			number = contractInvoiceRepository.findforInvoiceRef(resource);
		else if (resource != null && resource.getContract() != null && resource.getContract().getId() != null)
			number = contractInvoiceRepository.findforInvoiceRef(resource.getContract());
		else {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
			
			number = contractInvoiceRepository.findforInvoiceRef();
			number += 1;
			
			return sdf.format(new Date()) + (invoiceType.equals("") ? "" : "-") + invoiceType + df.format(number);
		}
		
		number += 1;

		return prefix + resourceRef + "-" + invoiceType + df.format(number);
	}
}
