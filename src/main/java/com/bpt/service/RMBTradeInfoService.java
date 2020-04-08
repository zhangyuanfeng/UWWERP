package com.bpt.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.RMBTradeInfo;
import com.bpt.entity.RMBUSD;
import com.bpt.repository.RMBTradeInfoRepository;
import com.bpt.repository.RMBUSDRepository;
import com.bpt.repositorySHARE.RMBUSDShareRepository;
import com.bpt.util.ObjectUtils;

@Service
public class RMBTradeInfoService {

	
	@Autowired
	private RMBTradeInfoRepository rmbTradeInfoRepository;

	public RMBTradeInfo findById(int id) {
		return rmbTradeInfoRepository.findById(id);
	}

	public RMBTradeInfo save(RMBTradeInfo rmbTradeInfo) {

		return rmbTradeInfoRepository.save(rmbTradeInfo);
	}

	public void save(List<RMBTradeInfo> tmpList) {
		rmbTradeInfoRepository.save(tmpList);
	}
	
	public List<RMBTradeInfo> findAll() {
		return rmbTradeInfoRepository.findAll();
	}

	public RMBTradeInfo findByTradeDate(Date date) {
		return rmbTradeInfoRepository.findByTradeDate(date);
	}
}
