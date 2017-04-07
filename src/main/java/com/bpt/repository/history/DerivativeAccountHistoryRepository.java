package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.DerivativeAccountHistory;

@Repository
public interface DerivativeAccountHistoryRepository extends BaseHistoryRepository<DerivativeAccountHistory, Integer> {

	@Query(" SELECT count(d.id) from DerivativeAccountHistory d where d.derivativeAccountId = ?1 ")
	public Integer countBySourceId(Integer id);
}
