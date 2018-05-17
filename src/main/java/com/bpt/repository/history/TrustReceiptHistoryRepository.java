package com.bpt.repository.history;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.TrustReceiptHistory;

@Repository
public interface TrustReceiptHistoryRepository extends BaseHistoryRepository<TrustReceiptHistory, Integer> {
	@Query(" SELECT count(t.id) from TrustReceiptHistory t where t.trustReceiptId = ?1 ")
	public Integer countBySourceId(Integer id);
	@Query("select o from TrustReceiptHistory o where o.trustReceiptId = ?1 and o.settleDate is not null order by settleDate desc")
	public List<TrustReceiptHistory>findByTrIdAndSettledNotNull(Integer trId);
}
