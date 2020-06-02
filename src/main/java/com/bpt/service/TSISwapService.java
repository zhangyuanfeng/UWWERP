package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.TSISwap;
import com.bpt.repository.TSISwapRepository;
import com.bpt.repositorySHARE.TSISwapSHARERepository;
import com.bpt.util.ObjectUtils;

@Service
public class TSISwapService {

	@Autowired
	private TSISwapRepository tsiSwapRepository;
	
	@Autowired
	private TSISwapSHARERepository tsiSwapSHARERepository;

	public TSISwap findById(int id) {
		return tsiSwapRepository.findById(id);
	}

	public TSISwap save(TSISwap tsiSwap) {
		if (tsiSwap.getDate() == null) {
			return null;
		}
		
//		TSISwap tmp = tsiSwapRepository.findByDate(tsiSwap.getDate());
//
//		if (tmp != null) {
//			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//			
//			String tmpDate = sdf.format(tmp.getDate());
//			String date = sdf.format(tsiSwap.getDate());
//			if (date.compareTo(tmpDate) >= 0) {
//				tsiSwap.setId(tmp.getId());
//			} else {
//				return tmp;
//			}
//		}
//		
		tsiSwapSHARERepository.save(tsiSwap);
		
		return tsiSwapRepository.save(tsiSwap);
	}

	public List<TSISwap> save(List<TSISwap> tsiSwapList) {
		List<TSISwap> tmpList = new ArrayList<TSISwap>();
		
		if (ObjectUtils.isEmpty(tsiSwapList))
			return tmpList;

		for (TSISwap tsiSwap : tsiSwapList) {
			if (tsiSwap.getDate() == null)
				continue;

			TSISwap tmp = save(tsiSwap);

			if (tmp != null) {
				tmpList.add(tmp);
			}
		}

		return tmpList;
	}
	
	public void deleteAll() {
		
		tsiSwapSHARERepository.deleteAll();
		
		tsiSwapRepository.deleteAll();
	}
	
	public void delete(TSISwap tsiSwap) {
		
		tsiSwapSHARERepository.delete(tsiSwap);
		
		tsiSwapRepository.delete(tsiSwap);
	}
	
	public void delete(List<TSISwap> tsiSwapList) {
		
		tsiSwapSHARERepository.delete(tsiSwapList);
		
		tsiSwapRepository.delete(tsiSwapList);
	}

	public List<TSISwap> findAll() {
		return tsiSwapRepository.findAll();
	}

	public TSISwap findByDate(Date date) {
		return tsiSwapRepository.findByDate(date);
	}
	
	public TSISwap findByMonth(String month){
		return tsiSwapRepository.findByMonth(month);
	}
}
