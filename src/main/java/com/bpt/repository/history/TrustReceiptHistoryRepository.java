package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.TrustReceiptHistory;

@Repository
public interface TrustReceiptHistoryRepository extends BaseHistoryRepository<TrustReceiptHistory, Integer> {
	@Query(" SELECT count(t.id) from TrustReceiptHistory t where t.trustReceiptId = ?1 ")
	public Integer countBySourceId(Integer id);
}
