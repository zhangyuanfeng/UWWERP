package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Notice;
import com.bpt.entity.NoticeType;
import com.bpt.repository.NoticeRepository;

@Service
public class NoticeService {

	@Autowired
	private NoticeRepository noticeRepository;

	/**
	 * 查询出用户的通知
	 * 
	 * @param targetUserId
	 * @return
	 */
	public List<Notice> findByTargetUserId(Integer targetUserId) {
		return noticeRepository.findByTargetUserIdAndStatus(targetUserId, 1);
	}

	/**
	 * 发布通知
	 * 
	 * @param notices
	 */
	public void publish(List<Notice> notices) {
		noticeRepository.save(notices);
	}

	/**
	 * 撤销
	 * 
	 * @param Notice
	 */
	public void revokeByNoticeTypeAndNoticeDataId(NoticeType noticeType, Integer noticeDataId) {
		Notice notice = noticeRepository.findByNoticeTypeAndNoticeDataId(noticeType, noticeDataId);
		if (notice != null) {
			notice.setStatus(0);
			noticeRepository.save(notice);
		}
	}

	public void save(List<Notice> notices) {
		noticeRepository.save(notices);
	}
	
	public void save(Notice notice) {
		noticeRepository.save(notice);
	}
	
	public List<Notice> findByNoticeDataIdAndStatus(Integer noticeDataId, Integer status){
		return noticeRepository.findByNoticeDataIdAndStatus(noticeDataId, status);
	}
}
