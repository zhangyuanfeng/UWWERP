package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractCostIndexDetail;
import com.bpt.entity.ContractCostPriceDetail;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.PriceIndex;

@Repository
public interface ContractCostIndexRepository extends CrudRepository<ContractCostIndexDetail, Integer> {

	public ContractCostIndexDetail findById(Integer id);

	public ContractCostIndexDetail findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);

	public List<ContractCostIndexDetail> findByContractCostAndResourcePriceAndPriceIndex(ContractCost contractCost,ContractResourcePrice resourcePrice,
			PriceIndex priceIndex);

	public List<ContractCostIndexDetail> findByContractCost(ContractCost contractCost);

	@Transactional
	public void deleteByContractCost(ContractCost contractid);
}
