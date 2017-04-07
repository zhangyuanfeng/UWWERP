package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ResourceComponentHistory;

@Repository
public interface ResourceComponentHistoryRepository extends BaseHistoryRepository<ResourceComponentHistory, Integer> {
	@Query(" SELECT count(r.id) from ResourceComponentHistory r where r.resourceComponentId = ?1 ")
	public Integer countBySourceId(Integer id);
}
