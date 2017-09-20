package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.BLPoolHistory;

@Repository
public interface BLPoolHistoryRepository extends BaseHistoryRepository<BLPoolHistory, Integer> {

	@Query(" SELECT count(b.id) from BLPoolHistory b where b.bLPoolId = ?1 ")
	public Integer countBySourceId(Integer id);

}
