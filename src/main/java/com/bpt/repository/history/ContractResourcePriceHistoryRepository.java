package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ContractResourcePriceHistory;

@Repository
public interface ContractResourcePriceHistoryRepository
		extends BaseHistoryRepository<ContractResourcePriceHistory, Integer> {

	@Query(" SELECT count(c.id) from ContractResourcePriceHistory c where c.contractresourcePriceId = ?1 ")
	public Integer countBySourceId(Integer id);
}
