package com.bpt.listener;

import javax.persistence.PostLoad;

import org.springframework.beans.factory.annotation.Autowired;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ContractresourceAmend;
import com.bpt.entity.LongTermContractCommodity;
import com.bpt.entity.TradeRecord;
import com.bpt.repository.ContractresourceRepository;
import com.bpt.repositorySHARE.CommodityRepository;

public class TradeRecordListener {

	 @Autowired 
	 private CommodityRepository comodityRepository;
	
	 @PostLoad    
	 public void auditCounterParty(TradeRecord tradeRecord) {
	        AutowireHelper.autowire(this, this.comodityRepository);
	        if(tradeRecord.getCommodityId()!=null){
	        	tradeRecord.setCommodityName(comodityRepository.findById(tradeRecord.getCommodityId()).getCnName());
	        }
	 }
	 
}
