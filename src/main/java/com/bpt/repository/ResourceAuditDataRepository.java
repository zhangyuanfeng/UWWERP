package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.ResourceAuditData;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourceComponentPenalty;

@Repository
public interface ResourceAuditDataRepository extends CrudRepository<ResourceAuditData,Integer>{
	
}
