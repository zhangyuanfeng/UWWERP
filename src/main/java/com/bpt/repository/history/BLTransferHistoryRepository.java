package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.BLTransferHistory;

@Repository
public interface BLTransferHistoryRepository extends BaseHistoryRepository<BLTransferHistory, Integer> {

	@Query(" SELECT count(b.id) from BLTransferHistory b where b.bLTransferId = ?1 ")
	public Integer countBySourceId(Integer id);

}
