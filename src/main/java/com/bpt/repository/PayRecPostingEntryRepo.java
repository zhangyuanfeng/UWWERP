package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ArApIntegrationData;
import com.bpt.entity.PayRecIntegrationData;

@Repository
public interface PayRecPostingEntryRepo extends CrudRepository<PayRecIntegrationData, Integer> {
	public PayRecIntegrationData findById(Integer id);
	
	public List<PayRecIntegrationData> findByPostFlag(Integer x);
	
	public PayRecIntegrationData findByPayRecNo(String payRecNo);
}
