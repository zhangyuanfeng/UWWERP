package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ArrivalNotice;
import com.bpt.repository.ArrivalNoticeRepository;

@Service
public class ArrivalNoticeService {

	@Autowired
	private ArrivalNoticeRepository  arrivalNoticeRepository;
	
	public ArrivalNotice save(ArrivalNotice arrivalNotice){
		return arrivalNoticeRepository.save(arrivalNotice);
		
	}
	
	public ArrivalNotice findById(Integer id){
		return arrivalNoticeRepository.findById(id);
		
	}
	
}
