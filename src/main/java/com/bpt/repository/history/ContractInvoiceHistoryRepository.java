package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ContractInvoiceHistory;

@Repository
public interface ContractInvoiceHistoryRepository extends BaseHistoryRepository<ContractInvoiceHistory, Integer> {
	@Query(" SELECT count(c.id) from ContractInvoiceHistory c where c.contractInvoiceId = ?1 ")
	public Integer countBySourceId(Integer id);
}
