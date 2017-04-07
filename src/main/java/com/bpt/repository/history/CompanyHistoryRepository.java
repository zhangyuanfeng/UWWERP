package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.CompanyHistory;

@Repository
public interface CompanyHistoryRepository extends BaseHistoryRepository<CompanyHistory, Integer> {
	@Query(" SELECT count(c.id) from CompanyHistory c where c.companyId = ?1 ")
	public Integer countBySourceId(Integer id);
}
