package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.DisportDeclarationHistory;

@Repository
public interface DisportDeclarationHistoryRepository extends BaseHistoryRepository<DisportDeclarationHistory, Integer> {
	@Query(" SELECT count(d.id) from DisportDeclarationHistory d where d.disportDeclarationId = ?1 ")
	public Integer countBySourceId(Integer id);
}
