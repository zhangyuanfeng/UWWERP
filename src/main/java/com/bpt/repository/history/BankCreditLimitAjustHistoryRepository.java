package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.BankCreditLimitAjustHistory;

@Repository
public interface BankCreditLimitAjustHistoryRepository
		extends BaseHistoryRepository<BankCreditLimitAjustHistory, Integer> {

	@Query(" SELECT count(b.id) from BankCreditLimitAjustHistory b where b.bankCreditLimitAjustId = ?1 ")
	public Integer countBySourceId(Integer id);

}
