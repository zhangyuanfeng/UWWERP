package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferMapping;
import com.bpt.entity.MarketCalendar;
import com.bpt.repository.BLTransferMappingRepository;
import com.bpt.repository.MarkeCalendarRepository;

@Service
public class MarketCalendarService {
	@Autowired
	private MarkeCalendarRepository markeCalendarRepository;
	
	public List<MarketCalendar> findByMonth(String month){
		return markeCalendarRepository.findByMonth(month);
	}

}
