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
	        String commodityName = "";

	        if(tradeRecord.getCommodityId()!=null){
		        System.out.println("查询资源"+tradeRecord.getCommodityId());
	        	commodityName = comodityRepository.findById(tradeRecord.getCommodityId()).getCnName();
	        }
	        if(tradeRecord.getSecondCommodity()!=null){
	        	commodityName = commodityName + "/" + comodityRepository.findById(tradeRecord.getSecondCommodity()).getCnName();
	        }
	        
	        tradeRecord.setCommodityName(commodityName);
	 }
	 
}
