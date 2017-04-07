package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.BLTransferDetailHistory;

@Repository
public interface BLTransferDetailHistoryRepository extends BaseHistoryRepository<BLTransferDetailHistory, Integer> {

	@Query(" SELECT count(b.id) from BLTransferDetailHistory b where b.bLTransferDetailId = ?1 ")
	public Integer countBySourceId(Integer id);

}
