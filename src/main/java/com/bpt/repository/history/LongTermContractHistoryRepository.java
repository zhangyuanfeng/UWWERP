package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.LongTermContractHistory;

@Repository
public interface LongTermContractHistoryRepository extends BaseHistoryRepository<LongTermContractHistory, Integer> {
	@Query(" SELECT count(l.id) from LongTermContractHistory l where l.longTermContractId = ?1 ")
	public Integer countBySourceId(Integer id);
}
