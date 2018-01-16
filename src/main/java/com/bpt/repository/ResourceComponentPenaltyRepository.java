package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourceComponentPenalty;

@Repository
public interface ResourceComponentPenaltyRepository extends CrudRepository<ResourceComponentPenalty,Integer>{
	
	public ResourceComponentPenalty findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);
	
	public List<ResourceComponentPenalty> findByResourceComponent(ResourceComponent resourceComponent);
	
	@Transactional
	public void deleteByResourceComponent(ResourceComponent resourceComponent);


}
