package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ItemHistory;

@Repository
public interface ItemHistoryRepository extends BaseHistoryRepository<ItemHistory, Integer> {
	@Query(" SELECT count(i.id) from ItemHistory i where i.itemId = ?1 ")
	public Integer countBySourceId(Integer id);
}
