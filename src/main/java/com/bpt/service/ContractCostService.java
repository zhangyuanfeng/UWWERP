package com.bpt.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import javax.transaction.Transactional;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractCostDetail;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.User;
import com.bpt.repository.ContractCostRepository;
import com.bpt.repository.ContractInvoiceDetailRepository;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;

@Service
public class ContractCostService {

	@Autowired
	private ContractCostRepository contractCostRepository;
	@Autowired
	private ContractCostIndexDetailService contractCostIndexDetailService;
	@Autowired
	private ContractInvoiceDetailRepository contractInvoiceDetailRepository;
	@Autowired
	private ContractCostDetailService contractCostDetailService;

	List<ContractCost> rsList = new ArrayList<ContractCost>();

	public ContractCost findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return contractCostRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);
	}

	public ContractCost findById(int id) {
		return contractCostRepository.findById(id);
	}

	public void deleteByContractresource(Contractresource contractresource) {
		List<ContractCost> contractCostList = contractCostRepository.findByContractresource(contractresource);
		for (ContractCost contractCost : contractCostList) {
			contractCostDetailService.deleteByCost(contractCost);
			contractInvoiceDetailRepository.deleteByContractCost(contractCost);
			contractCostIndexDetailService.deleteByContractCost(contractCost);
		}
		contractCostRepository.deleteByContractresource(contractresource);
	}

	public List<ContractCost> findByContractresourceAndBlAndCostType(Contractresource contractresource,
			Ladingbill ladingBill, Item costType) {
		List<ContractCost> list = new Vector();
		list.addAll(
				contractCostRepository.findByContractresourceAndBlAndCostType(contractresource, ladingBill, costType));
		if (list.size() == 0) {
			list.addAll(
					contractCostRepository.findByContractresourceAndBlAndCostType(contractresource, null, costType));
		}
		return list;
	}

	public ContractCost findByContractresourceAndCostTypeAndQuantityPeriodAndParameterPeriod(

			Contractresource contractResource, Item costType, String quantityPeriodName, String parameterPeriodName) {
		if (contractResource == null || contractResource.getId() == null || costType == null || costType.getId() == null
				|| StringUtils.isTrimEmpty(quantityPeriodName) || StringUtils.isTrimEmpty(parameterPeriodName))
			return null;

		quantityPeriodName = StringUtils.formatSpaces(quantityPeriodName).toLowerCase();
		parameterPeriodName = StringUtils.formatSpaces(parameterPeriodName).toLowerCase();

		Item status = new Item();
		status.setId(ItemConstants.ITEM_COST_CANCEL);

		List<ContractCost> list = contractCostRepository
				.findByContractresourceAndCostTypeAndQuantityPeriodAndParameterPeriod(contractResource, costType,
						quantityPeriodName, parameterPeriodName, status);

		if (ObjectUtils.isEmpty(list))
			return null;

		return list.get(0);
	}

	public String findContractContractIdById(Integer id) {
		return contractCostRepository.findContractContractIdById(id);
	}

	public List<ContractCost> findByContract(Contract contract) {
		if (contract == null) {
			return new ArrayList<ContractCost>();
		}

		return contractCostRepository.findByContract(contract);
	}
	

	public List<ContractCost> findByContractAndStatusNot(Contract contract, Item status){
		return contractCostRepository.findByContractAndStatusNot(contract, status);
	}

	public ContractCost save(ContractCost contract) {
		return contractCostRepository.save(contract);
	}

	public void delete(ContractCost contract) {
		
		contractCostIndexDetailService.deleteByContractCost(contract);
		
		contractCostRepository.delete(contract);
	}

	public void deleteBy(ContractCost contract) {
		
		contractCostIndexDetailService.deleteByContractCost(contract);
		
		contractCostRepository.delete(contract);
	}

	public List<ContractCost> findByContractresourceAndCostType(Contractresource contractresource, Item costType) {
		return contractCostRepository.findByContractresourceAndCostType(contractresource, costType);
	}

	public List<ContractCost> findByContractresourceAndCostType(Contractresource contractresource, Item costType,
			Item status) {
		return contractCostRepository.findByContractresourceAndCostTypeAndStatus(contractresource, costType, status);
	}
	
	public List<ContractCost> findByContractresourceAndCostTypeAndStatusAndCostStage(Contractresource contractresource, Item costType,
			Item status, Item costStage) {
		return contractCostRepository.findByContractresourceAndCostTypeAndStatusAndCostStage(contractresource, costType, status, costStage);
	}

	public List<ContractCost> findByContractContractId(String contractId) {
		return contractCostRepository.findByContractContractId(contractId);
	}

	public List<ContractCost> findByCompanyAndContractContractId(String company, String contractId) {
		return contractCostRepository.findByCompanyCompanyCodeAndContractContractId(company, contractId);
	}

	public List<ContractCost> findByCompany(String company) {
		return contractCostRepository.findByCompanyCompanyCode(company);
	}

	public List<ContractCost> findByCompanyAndContract(Integer companyId, String contractId) {
		/*
		 * if (companyId == null && StringUtils.isTrimEmpty(contractId)) { return new
		 * ArrayList<ContractCost>(); }
		 * 
		 * if (companyId == null) { contractId =
		 * StringUtils.trimSpaces(contractId).toLowerCase();
		 * 
		 * return contractCostRepository.findByContractId(contractId); }
		 */
		if (companyId == null) {
			return new ArrayList<ContractCost>();
		}

		if (StringUtils.isTrimEmpty(contractId)) {
			return contractCostRepository.findByCompanyId(companyId);
		}

		contractId = StringUtils.trimSpaces(contractId).toLowerCase();

		return contractCostRepository.findByCompanyAndContract(companyId, contractId);
	}

	public List<ContractCost> findByContractAndCostTypeItemGroup(Contract contract, ItemGroup costTypeGroup) {

		if (contract == null || contract.getId() == null || costTypeGroup == null || costTypeGroup.getId() == null) {
			return new ArrayList<ContractCost>();
		}

		return contractCostRepository.findByContractAndCostTypeItemGroup(contract, costTypeGroup);
	}

	public List<ContractCost> findByCostTypeItemGroup(ItemGroup costTypeGroup) {
		if (costTypeGroup == null || costTypeGroup.getId() == null) {
			return new ArrayList<ContractCost>();
		}

		return contractCostRepository.findByCostTypeItemGroup(costTypeGroup);
	}

	public List<ContractCost> findByStatus(Item status) {
		if (status == null || status.getId() == null) {
			return new ArrayList<ContractCost>();
		}

		return contractCostRepository.findByStatus(status);
	}

	public List<ContractCost> findAll() {
		return contractCostRepository.findAll();
	}

	public List<ContractCost> findByCompanyAndContractAndConfirm(Integer companyId, String contractId) {
		if (companyId == null && StringUtils.isTrimEmpty(contractId)) {
			return new ArrayList<ContractCost>();
		}

		int statusId = ItemConstants.ITEM_COST_CONFIRM;

		int unconfirmstatusId = ItemEnum.getInstance().COST_STATUS_UNCONFIRM.getId();

		Set<Integer> statusIds = new HashSet<>();
		statusIds.add(statusId);
		statusIds.add(unconfirmstatusId);

		if (companyId == null) {
			contractId = StringUtils.trimSpaces(contractId).toLowerCase();
			List<ContractCost> ccList = contractCostRepository.findByContractIdAndStatuses(contractId, statusIds);
			// 查询发票为空或者为cancel状态下的contractCost
			loadContractCostList(ccList);

			return rsList;
		}

		if (StringUtils.isTrimEmpty(contractId)) {
			Item status = new Item();
			status.setId(statusId);
			List<ContractCost> ccList = contractCostRepository.findByCompanyIdAndStatuses(companyId, statusIds);
			// 查询发票为空或者为cancel状态下的contractCost
			loadContractCostList(ccList);

			return rsList;
		}

		contractId = StringUtils.trimSpaces(contractId).toLowerCase();

		List<ContractCost> ccList = contractCostRepository.findByCompanyAndContractAndStatuses(companyId, contractId,
				statusIds);
		loadContractCostList(ccList);
		return rsList;
	}

	private void loadContractCostList(List<ContractCost> ccList) {
		rsList.clear();
		for (ContractCost contractCost : ccList) {
			List<ContractInvoiceDetail> cidList = contractInvoiceDetailRepository.findByContractCost(contractCost);
			if (cidList == null || cidList.size() == 0) {
				rsList.add(contractCost);
			} else {
				BigDecimal totalUsed = new BigDecimal(0);
				for (ContractInvoiceDetail contractInvoiceDetail : cidList) {
					if (contractInvoiceDetail.getContractInvoice().getInvoiceStatusId().getId() != ItemConstants.ITEM_INVOICE_CANCEL) {
						totalUsed = totalUsed.add(contractInvoiceDetail.getAmount());
					}	
				}
				if (totalUsed.compareTo(contractCost.getAmount()) < 0) {
					rsList.add(contractCost);
				}
			}

		}
	}

	public List<ContractCost> findByBl(Ladingbill ladingBill) {
		return contractCostRepository.findByBl(ladingBill);
	}
	
	public void deleteByBl(Ladingbill ladingBill) {
		List<ContractCost> costList = contractCostRepository.findByBl(ladingBill);
		for(ContractCost cost:costList){
			contractCostDetailService.deleteByCost(cost);
			
			contractInvoiceDetailRepository.deleteByContractCost(cost);
			delete(cost);
		}
	}

	public List<ContractCost> findByContractresourceAndBl(Contractresource contractresource, Ladingbill ladingBill) {
		return contractCostRepository.findByContractresourceAndBl(contractresource, ladingBill);
	}

	public List<ContractCost> findByInvoice(ContractInvoice invoice) {
		return contractCostRepository.findByInvoice(invoice);
	}

	public List<ContractCost> findByPayment(Integer paymentId) {
		return contractCostRepository.findByPayment(paymentId);
	}
	
	public boolean checkCostDuplicate(Contractresource contractresource, Item costType, BigDecimal costAmount) {
		boolean flag = false;
		
		List<ContractCost> costList = contractCostRepository.findByContractresourceAndCostType(contractresource, costType);
		
		for(ContractCost cost:costList) {
			if(cost.getStatus().getId().intValue()!=ItemEnum.getInstance().COST_STATUS_CANCEL.getId()) {
				if(cost.getAmount().equals(costAmount)) {
					flag = true;
					break;
				}
			}
		}
		
		return flag;
	}

	/**
	 * 复制Cost<br/>
	 * ContractCost & ContractCostDetail
	 * 
	 * @param cost
	 * @return
	 */
	@Transactional
	public ContractCost copyCost(ContractCost contractCost, User createUser) {
		
		// 复制合同主项
		ContractCost newContractCost = new ContractCost();
		BeanUtils.copyProperties(contractCost, newContractCost, "id", "status","createTime", "create_by","updateTime", "updateBy");
		newContractCost.setCreateBy(createUser);
		newContractCost.setCreateTime(new Date());
		newContractCost.setStatus(ItemEnum.getInstance().COST_STATUS_DRAFT.getItem());
		newContractCost = contractCostRepository.save(newContractCost);

		// 复制合同子项
		List<ContractCostDetail> newContractCostDetails = new ArrayList<>();
		List<ContractCostDetail> contractCostDetails = contractCostDetailService.findByCost(contractCost);
		for (ContractCostDetail contractCostDetail : contractCostDetails) {
			ContractCostDetail newContractCostDetail = new ContractCostDetail();
			BeanUtils.copyProperties(contractCostDetail, newContractCostDetail, "id", "cost");
			newContractCostDetail.setCost(newContractCost);
			newContractCostDetails.add(newContractCostDetail);
		}
		contractCostDetailService.save(newContractCostDetails);
		
		return newContractCost;
	}
}
