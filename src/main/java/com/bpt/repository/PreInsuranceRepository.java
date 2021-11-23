package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.PreInsurance;
import com.bpt.entity.Ship;

@Repository
public interface PreInsuranceRepository extends CrudRepository<PreInsurance, Integer> {
	
	public PreInsurance findById(Integer id);
	
	public PreInsurance findByResourceAndVessel(Contractresource resource, Ship vessel);
	
	public List<PreInsurance> findByResource(Contractresource resource);
	
	public List<PreInsurance>  findByResourceContractAndVessel(Contract contract, Ship vessel);
	
	public List<PreInsurance> findByResourceContract(Contract contract);
	
	public List<PreInsurance> findByVessel(Ship vessel);
	
	@Transactional
	public void deleteByResource(Contractresource resource);
	
}
