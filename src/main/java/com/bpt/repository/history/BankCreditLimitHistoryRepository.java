package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.BankCreditLimitHistory;

@Repository
public interface BankCreditLimitHistoryRepository extends BaseHistoryRepository<BankCreditLimitHistory, Integer> {

	@Query(" SELECT count(b.id) from BankCreditLimitHistory b where b.bankCreditLimitId = ?1 ")
	public Integer countBySourceId(Integer id);
}
