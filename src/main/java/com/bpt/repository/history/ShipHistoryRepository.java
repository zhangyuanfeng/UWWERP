package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ShipHistory;

@Repository
public interface ShipHistoryRepository extends BaseHistoryRepository<ShipHistory, Integer> {
	@Query(" SELECT count(s.id) from ShipHistory s where s.shipId = ?1 ")
	public Integer countBySourceId(Integer id);
}
