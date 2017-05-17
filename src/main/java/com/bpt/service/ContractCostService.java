package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ladingbill;
import com.bpt.repository.ContractCostRepository;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Service
@CacheConfig(cacheNames = "contract")
public class ContractCostService {

	@Autowired
	private ContractCostRepository contractCostRepository;

	@Cacheable(key = "#p0")
	public ContractCost findById(int id) {
		return contractCostRepository.findById(id);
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

	@CachePut(key = "#result.id")
	public ContractCost save(ContractCost contract) {
		return contractCostRepository.save(contract);
	}

	@CacheEvict(key = "#p0.id")
	public void delete(ContractCost contract) {
		contractCostRepository.delete(contract);
	}

	public List<ContractCost> findByContractresourceAndCostType(Contractresource contractresource, Item costType) {
		return contractCostRepository.findByContractresourceAndCostType(contractresource, costType);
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
		 * if (companyId == null && StringUtils.isTrimEmpty(contractId)) {
		 * return new ArrayList<ContractCost>(); }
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

		if (companyId == null) {
			contractId = StringUtils.trimSpaces(contractId).toLowerCase();

			return contractCostRepository.findByContractIdAndStatus(contractId, statusId);
		}

		if (StringUtils.isTrimEmpty(contractId)) {
			Item status = new Item();
			status.setId(statusId);
			return contractCostRepository.findByCompanyIdAndStatus(companyId, status);
		}

		contractId = StringUtils.trimSpaces(contractId).toLowerCase();

		return contractCostRepository.findByCompanyAndContractAndStatus(companyId, contractId, statusId);
	}

	public List<ContractCost> findByBl(Ladingbill ladingBill) {
		return contractCostRepository.findByBl(ladingBill);
	}

	public List<ContractCost> findByContractresourceAndBl(Contractresource contractresource, Ladingbill ladingBill) {
		return contractCostRepository.findByContractresourceAndBl(contractresource, ladingBill);
	}
}
