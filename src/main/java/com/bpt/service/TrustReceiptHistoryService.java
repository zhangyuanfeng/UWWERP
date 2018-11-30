package com.bpt.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.history.TrustReceiptHistory;
import com.bpt.repository.history.TrustReceiptHistoryRepository;

@Service
public class TrustReceiptHistoryService {
	@Autowired
	private TrustReceiptHistoryRepository trHRepo;
	
	private List<TrustReceiptHistory> findByTrIdAndSettledNotNull(Integer trId){
		return trHRepo.findByTrIdAndSettledNotNull(trId);
	}
	private SortedMap<Date,List<TrustReceiptHistory>> findTranAmountBySettleDate(Integer trId) {
		
		List<TrustReceiptHistory> records = findByTrIdAndSettledNotNull(trId);
		
		SortedMap<Date,List<TrustReceiptHistory>> result = new TreeMap<Date,List<TrustReceiptHistory>>();
		
		for(TrustReceiptHistory trh : records) {
			Date settleDate = trh.getSettleDate();
			
			if(result.containsKey(settleDate)) {
				List value = result.get(settleDate);
				value.add(trh);
				result.put(settleDate, value);
			}else {
				List value = new ArrayList();
				value.add(trh);
				result.put(settleDate, value);
			}
		}
		
		return result;
	}
	
	private HashMap<Date,BigDecimal> calTranAmtBySettledDate(Integer trId) {
	
		SortedMap<Date,List<TrustReceiptHistory>> map = findTranAmountBySettleDate(trId);
		HashMap<Date,BigDecimal> result = new HashMap<Date,BigDecimal>();
		BigDecimal dailyStart = new BigDecimal("0");
		for(Date date :map.keySet()) {
			List<TrustReceiptHistory> records = map.get(date);
			List<TrustReceiptHistory>  sortedByVersion = records.stream().sorted((o1,o2)->o1.getVersion().compareTo(o2.getVersion())).collect(Collectors.toList());
			
			//Ending record of the day
			BigDecimal endingRecord = sortedByVersion.get(sortedByVersion.size()-1).getSettledAmt();
			
			result.put(date, endingRecord.subtract(dailyStart));
			System.out.println("Date"+date+"Amout"+endingRecord.subtract(dailyStart));
			//set dailystart for next day
			dailyStart = endingRecord;

		}
		
		return result;
	}
	
	public BigDecimal findTranAmt(Integer trId,Date settleDate) {
		HashMap<Date,BigDecimal> map = calTranAmtBySettledDate(trId);
		System.out.println("trId"+trId);
		return map.get(settleDate);
	}
}
