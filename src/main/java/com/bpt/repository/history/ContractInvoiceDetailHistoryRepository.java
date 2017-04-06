package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ContractInvoiceDetailHistory;

@Repository
public interface ContractInvoiceDetailHistoryRepository
		extends BaseHistoryRepository<ContractInvoiceDetailHistory, Integer> {
	@Query(" SELECT count(c.id) from ContractInvoiceDetailHistory c where c.contractInvoiceDetailId = ?1 ")
	public Integer countBySourceId(Integer id);
}
