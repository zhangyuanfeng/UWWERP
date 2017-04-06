package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.CompanyDepartmentHistory;

@Repository
public interface CompanyDepartmentHistoryRepository extends BaseHistoryRepository<CompanyDepartmentHistory, Integer> {

	@Query(" SELECT count(c.id) from CompanyDepartmentHistory c where c.companyDepartmentId = ?1 ")
	public Integer countBySourceId(Integer id);

}
