package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.ContractResourcePriceForcast;
import com.bpt.entity.Contractresource;


@Repository
public interface ContractResourcePriceForcastRepository extends CrudRepository<ContractResourcePriceForcast, Integer>{

	public ContractResourcePriceForcast findById(Integer id);
	
	public ContractResourcePriceForcast findByContractresource(Contractresource contractresource);
	
	@Query(value = "select crp from ContractResourcePriceForcast crp where crp.qpStart < CURRENT_DATE AND crp.qpEnd > CURRENT_DATE ")
	public List<ContractResourcePriceForcast> findByQPTime();
	
	@Query(value = "select crp from ContractResourcePriceForcast crp where crp.qpEnd > CURRENT_DATE")
	public List<ContractResourcePriceForcast> findByQPNotEnd();
	
	@Transactional
	public void deleteByContractresource(Contractresource contractresource);
}
