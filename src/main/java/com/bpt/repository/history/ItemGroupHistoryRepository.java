package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ItemGroupHistory;

@Repository
public interface ItemGroupHistoryRepository extends BaseHistoryRepository<ItemGroupHistory, Integer> {
	@Query(" SELECT count(i.id) from ItemGroupHistory i where i.itemGroupId = ?1 ")
	public Integer countBySourceId(Integer id);
}
