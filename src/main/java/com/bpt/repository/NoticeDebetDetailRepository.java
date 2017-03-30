package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.NoticeDebet;
import com.bpt.entity.NoticeDebetDetail;

@Repository
public interface NoticeDebetDetailRepository extends CrudRepository<NoticeDebetDetail,Integer>{

	public List<NoticeDebetDetail> findByNoticeDebet(NoticeDebet noticeDebet);
	
}
