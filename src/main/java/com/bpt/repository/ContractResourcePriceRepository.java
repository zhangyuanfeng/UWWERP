package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;



/**
 * @author zyf
 *
 */
@Repository

public interface ContractResourcePriceRepository extends CrudRepository<ContractResourcePrice, Integer> {

	public ContractResourcePrice findById(Integer id);
	
	public ContractResourcePrice findByContractResourceAndComponentNameAndComponentDetailAndPriceType(Contractresource resource, String componentName,String componentDetail, Item priceType);
	
	public List<ContractResourcePrice> findByContractResourceAndPriceType(Contractresource resource, Item priceType);
	
	public List<ContractResourcePrice> findByContractResource(Contractresource resource);
	
	public List<ContractResourcePrice> findAll();

	@Transactional 
	public void deleteByContractResource(Contractresource contractid);
}
