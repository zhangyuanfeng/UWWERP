package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.NoticeDebetHistory;

@Repository
public interface NoticeDebetHistoryRepository extends BaseHistoryRepository<NoticeDebetHistory, Integer> {
	@Query(" SELECT count(n.id) from NoticeDebetHistory n where n.noticeDebetId = ?1 ")
	public Integer countBySourceId(Integer id);
}
