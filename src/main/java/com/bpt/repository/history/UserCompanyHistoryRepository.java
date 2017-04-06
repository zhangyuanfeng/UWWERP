package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.UserCompanyHistory;

@Repository
public interface UserCompanyHistoryRepository extends BaseHistoryRepository<UserCompanyHistory, Integer> {
	@Query(" SELECT count(u.id) from UserCompanyHistory u where u.userCompanyId = ?1 ")
	public Integer countBySourceId(Integer id);
}
