package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.FinIntegrationInvOppositeAccountCode;
import com.bpt.repository.FinIntegrationInvOppositeAccountCodeRepo;

@Service
public class FinIntegrationInvOppositeAccountCodeService {

	@Autowired
	private FinIntegrationInvOppositeAccountCodeRepo fiioaRepo;
	public List<FinIntegrationInvOppositeAccountCode> findByBuySellAndCostType(String buySell, String costType){
		return fiioaRepo.findByBuySellAndCostType(buySell, costType);
	}
	public List<FinIntegrationInvOppositeAccountCode> findAll(){
		List<FinIntegrationInvOppositeAccountCode> ret = new ArrayList<FinIntegrationInvOppositeAccountCode>();
		fiioaRepo.findAll().forEach(ret::add);
		return ret;
	}
}
