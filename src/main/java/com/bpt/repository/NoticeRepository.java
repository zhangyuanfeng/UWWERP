package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Notice;
import com.bpt.entity.NoticeType;

@Repository
public interface NoticeRepository extends CrudRepository<Notice, Integer> {

	public List<Notice> findByTargetUserIdAndStatus(Integer targetUserId, Integer status);
	
	public List<Notice> findByNoticeDataIdAndStatus(Integer noticeDataId, Integer status);
	
	public Notice findByNoticeTypeAndNoticeDataId(NoticeType noticeType, Integer noticeDataId);

}
