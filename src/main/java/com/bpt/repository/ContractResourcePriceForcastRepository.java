package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.ContractResourcePriceForcast;
import com.bpt.entity.Contractresource;


@Repository
public interface ContractResourcePriceForcastRepository extends CrudRepository<ContractResourcePriceForcast, Integer>{

	public ContractResourcePriceForcast findById(Integer id);
	
	public ContractResourcePriceForcast findByContractresource(Contractresource contractresource);
	
	@Transactional
	public void deleteByContractresource(Contractresource contractresource);
}
