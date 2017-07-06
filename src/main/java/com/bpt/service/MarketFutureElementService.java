package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferMapping;
import com.bpt.entity.MarketCalendar;
import com.bpt.entity.MarketFutureElement;
import com.bpt.repository.BLTransferMappingRepository;
import com.bpt.repository.MarkeCalendarRepository;
import com.bpt.repository.MarketFutureElementRepository;

@Service
public class MarketFutureElementService {
	@Autowired
	private MarketFutureElementRepository marketFutureElementRepository;
	
	public void save(MarketFutureElement element){
		marketFutureElementRepository.save(element);
	}
	
	public void save(List<MarketFutureElement> elementList){
		marketFutureElementRepository.save(elementList);
	}
	
	public void deleteAll(){
		marketFutureElementRepository.deleteAll();
	}

}
