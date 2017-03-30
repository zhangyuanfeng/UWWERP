package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.NoticeDebet;
import com.bpt.entity.NoticeDebetDetail;
import com.bpt.repository.NoticeDebetDetailRepository;

@Service
public class NoticeDebetDetailService {

	@Autowired
	private NoticeDebetDetailRepository noticeDebetDetailRepository;

   public List<NoticeDebetDetail>  save(List<NoticeDebetDetail> noticeDebetDetailList){
	return  (List<NoticeDebetDetail>) noticeDebetDetailRepository.save(noticeDebetDetailList);
	   
   }
	
   public List<NoticeDebetDetail> findByNoticeDebet(NoticeDebet noticeDebet){
	  return noticeDebetDetailRepository.findByNoticeDebet(noticeDebet);
   }
	
}
