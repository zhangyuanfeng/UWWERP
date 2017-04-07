package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.FileTemplateHistory;

@Repository
public interface FileTemplateHistoryRepository extends BaseHistoryRepository<FileTemplateHistory, Integer> {
	@Query(" SELECT count(f.id) from FileTemplateHistory f where f.fileTemplateId = ?1 ")
	public Integer countBySourceId(Integer id);
}
