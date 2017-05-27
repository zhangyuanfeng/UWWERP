package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.LongTermContractCommodityHistory;

@Repository
public interface LongTermContractCommodityHistoryRepository extends BaseHistoryRepository<LongTermContractCommodityHistory, Integer> {
	@Query(" SELECT count(l.id) from LongTermContractCommodityHistory l where l.longTermContractCommodityId = ?1 ")
	public Integer countBySourceId(Integer id);
}
