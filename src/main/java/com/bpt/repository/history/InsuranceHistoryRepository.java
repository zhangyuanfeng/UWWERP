package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.InsuranceHistory;

@Repository
public interface InsuranceHistoryRepository extends BaseHistoryRepository<InsuranceHistory, Integer> {
	@Query(" SELECT count(i.id) from InsuranceHistory i where i.insuranceId = ?1 ")
	public Integer countBySourceId(Integer id);
}
