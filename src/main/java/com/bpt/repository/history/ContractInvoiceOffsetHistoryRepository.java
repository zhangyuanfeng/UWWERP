package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ContractInvoiceOffsetHistory;

@Repository
public interface ContractInvoiceOffsetHistoryRepository
		extends BaseHistoryRepository<ContractInvoiceOffsetHistory, Integer> {

	@Query(" SELECT count(c.id) from ContractInvoiceOffsetHistory c where c.contractInvoiceOffsetId = ?1 ")
	public Integer countBySourceId(Integer id);
}
