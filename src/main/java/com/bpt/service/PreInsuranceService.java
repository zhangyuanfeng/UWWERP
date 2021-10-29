package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.PreInsurance;
import com.bpt.entity.Ship;
import com.bpt.repository.PreInsuranceRepository;

@Service
public class PreInsuranceService {

	@Autowired
	private PreInsuranceRepository preInsuranceRepository;
	
	public PreInsurance findById(Integer id) {
		return preInsuranceRepository.findById(id);
	}
	
	public PreInsurance findByResourceAndVessel(Contractresource resource, Ship vessel) {
		if (resource == null || resource == null) {
			return null;
		}
		
		if (vessel == null || vessel.getId() == null) {
			return null;
		}
		
		return preInsuranceRepository.findByResourceAndVessel(resource, vessel);
	}
	
	public PreInsurance findByResource(Contractresource resource) {
		if (resource == null || resource == null) {
			return null;
		}
		
		List<PreInsurance> preInsurances = preInsuranceRepository.findByResource(resource);
		
		if(preInsurances.size() > 0) {
			return preInsurances.get(0);
		}else {
			return null;
		}
	}
	
	public List<PreInsurance> findByContractAndVessel(Contract contract, Ship vessel) {
		if (contract == null || contract == null) {
			return null;
		}
		
		if (vessel == null || vessel.getId() == null) {
			return null;
		}
		
		return preInsuranceRepository.findByResourceContractAndVessel(contract, vessel);
	}
	
	public List<PreInsurance> findByResourceContract(Contract contract) {
		if (contract == null || contract.getId() == null) {
			return new ArrayList<PreInsurance>();
		}
		
		return preInsuranceRepository.findByResourceContract(contract);
	}
	
	public List<PreInsurance> findByVessel(Ship vessel) {
		if (vessel == null || vessel.getId() == null) {
			return new ArrayList<PreInsurance>();
		}
		
		return preInsuranceRepository.findByVessel(vessel);
	}
	
	public PreInsurance save(PreInsurance preInsurance) {
		if (preInsurance.getResource() == null || preInsurance.getResource().getId() == null) {
			return null;
		}
		
		if (preInsurance.getVessel() == null || preInsurance.getVessel().getId() == null) {
			return null;
		}
		
		if (preInsurance.getId() == null) {
			PreInsurance tmp = 
					preInsuranceRepository.findByResourceAndVessel(preInsurance.getResource(), preInsurance.getVessel());
			
			if (tmp != null) {
				preInsurance.setId(tmp.getId());
			}
		}
		
		return preInsuranceRepository.save(preInsurance);
	}

	public void delete(PreInsurance preInsurance) {
		preInsuranceRepository.delete(preInsurance);
	}
	
	public void deleteByResource(Contractresource resource) {
		preInsuranceRepository.deleteByResource(resource);
	}
}
