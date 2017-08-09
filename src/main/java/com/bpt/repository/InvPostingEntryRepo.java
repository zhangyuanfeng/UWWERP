package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ArApIntegrationData;

@Repository
public interface InvPostingEntryRepo extends CrudRepository<ArApIntegrationData, Integer> {
	public ArApIntegrationData findById(Integer id);
	
	public List<ArApIntegrationData> findByPostFlag(Integer x);
	
	public ArApIntegrationData findByInvNoAndAction(String invNO,String action);
	
	@Query("select c from ArApIntegrationData c where c.postFlag < 0")
	public List<ArApIntegrationData> findByPostFlagFailed();
}
