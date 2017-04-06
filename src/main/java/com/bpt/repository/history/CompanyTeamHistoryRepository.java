package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.CompanyTeamHistory;

@Repository
public interface CompanyTeamHistoryRepository extends BaseHistoryRepository<CompanyTeamHistory, Integer> {

	@Query(" SELECT count(c.id) from CompanyTeamHistory c where c.companyTeamId = ?1 ")
	public Integer countBySourceId(Integer id);
}
