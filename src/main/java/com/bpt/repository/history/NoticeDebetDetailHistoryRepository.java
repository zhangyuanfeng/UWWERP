package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.NoticeDebetDetailHistory;

@Repository
public interface NoticeDebetDetailHistoryRepository extends BaseHistoryRepository<NoticeDebetDetailHistory, Integer> {
	@Query(" SELECT count(n.id) from NoticeDebetDetailHistory n where n.noticeDebetDetailId = ?1 ")
	public Integer countBySourceId(Integer id);
}
