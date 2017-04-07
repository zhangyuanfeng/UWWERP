package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.UserHistory;

@Repository
public interface UserHistoryRepository extends BaseHistoryRepository<UserHistory, Integer> {
	@Query(" SELECT count(u.id) from UserHistory u where u.userId = ?1 ")
	public Integer countBySourceId(Integer id);
}
