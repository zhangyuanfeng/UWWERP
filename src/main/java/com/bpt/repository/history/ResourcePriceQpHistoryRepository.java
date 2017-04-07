package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ResourcePriceQpHistory;

@Repository
public interface ResourcePriceQpHistoryRepository extends BaseHistoryRepository<ResourcePriceQpHistory, Integer> {
	@Query(" SELECT count(r.id) from ResourcePriceQpHistory r where r.resourcePriceQpId = ?1 ")
	public Integer countBySourceId(Integer id);
}
