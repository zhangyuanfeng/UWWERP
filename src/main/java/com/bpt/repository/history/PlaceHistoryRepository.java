package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.PlaceHistory;

@Repository
public interface PlaceHistoryRepository extends BaseHistoryRepository<PlaceHistory, Integer> {
	@Query(" SELECT count(p.id) from PlaceHistory p where p.placeId = ?1 ")
	public Integer countBySourceId(Integer id);
}
