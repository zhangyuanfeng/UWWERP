package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.ContractCostPriceDetail;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.PriceIndex;

@Repository
public interface ContractCostPriceDetailRepository extends CrudRepository<ContractCostPriceDetail, Integer> {

	public ContractCostPriceDetail findById(Integer id);

	public ContractCostPriceDetail findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);

	public ContractCostPriceDetail findByResourcePriceAndPriceIndex(ContractResourcePrice resourcePrice,
			PriceIndex priceIndex);

	public List<ContractCostPriceDetail> findByResourcePrice(ContractResourcePrice resourcePrice);

	@Transactional
	public void deleteByResourcePrice(ContractResourcePrice contractid);
}
