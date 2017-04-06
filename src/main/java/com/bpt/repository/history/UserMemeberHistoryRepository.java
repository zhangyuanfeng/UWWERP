package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.UserMemeberHistory;

@Repository
public interface UserMemeberHistoryRepository extends BaseHistoryRepository<UserMemeberHistory, Integer> {
	@Query(" SELECT count(u.id) from UserMemeberHistory u where u.userMemeberId = ?1 ")
	public Integer countBySourceId(Integer id);
}
