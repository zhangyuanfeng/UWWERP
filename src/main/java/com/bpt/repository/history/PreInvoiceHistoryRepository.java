package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.PreInsuranceHistory;

@Repository
public interface PreInvoiceHistoryRepository extends BaseHistoryRepository<PreInsuranceHistory, Integer> {
	@Query(" SELECT count(c.id) from PreInsuranceHistory c where c.preInsuranceId = ?1 ")
	public Integer countBySourceId(Integer id);
}
