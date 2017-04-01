package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.NoticeDebet;
import com.bpt.repository.NoticeDebetRepository;

@Service
public class NoticeDebetService {

	@Autowired
	private NoticeDebetRepository noticeDebetRepository;
	
	public NoticeDebet save(NoticeDebet noticeDebet){
		return noticeDebetRepository.save(noticeDebet);
		
	}
	
	public List<NoticeDebet> findAll(){
		return (List<NoticeDebet>) noticeDebetRepository.findAll();
	}
	
	public NoticeDebet findById(Integer id){
		return noticeDebetRepository.findById(id);
	}
}
