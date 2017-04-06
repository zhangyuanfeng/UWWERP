package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.BankAccountHistory;

@Repository
public interface BankAccountHistoryRepository extends BaseHistoryRepository<BankAccountHistory, Integer> {

	@Query(" SELECT count(b.id) from BankAccountHistory b where b.bankAccountId = ?1 ")
	public Integer countBySourceId(Integer id);

}
