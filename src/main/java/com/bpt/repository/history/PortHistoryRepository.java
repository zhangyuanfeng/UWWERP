package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.PortHistory;

@Repository
public interface PortHistoryRepository extends BaseHistoryRepository<PortHistory, Integer> {
	@Query(" SELECT count(p.id) from PortHistory p where p.portId = ?1 ")
	public Integer countBySourceId(Integer id);
}
