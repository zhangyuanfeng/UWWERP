package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.TSISwap;
import com.bpt.entity.TrRate;
import com.bpt.repository.TSISwapRepository;
import com.bpt.repository.TrRateRepository;
import com.bpt.repositorySHARE.TSISwapSHARERepository;
import com.bpt.util.ObjectUtils;

@Service
public class TRRateService {

	@Autowired
	private TrRateRepository trRateRepository;


	public TrRate findById(int id) {
		return trRateRepository.findById(id);
	}
	
	public List<TrRate> findAll(){
		return trRateRepository.findAll();
	}

	public TrRate save(TrRate trRate) {
		if (trRate.getDataDate() == null) {
			return null;
		}
		
		return trRateRepository.save(trRate);
	}

	public List<TrRate> save(List<TrRate> trRateList) {
		List<TrRate> tmpList = new ArrayList<TrRate>();
		
		if (ObjectUtils.isEmpty(trRateList))
			return trRateList;

		for (TrRate trRate : trRateList) {
			if (trRate.getDataDate() == null)
				continue;

			TrRate tmp = save(trRate);

			if (tmp != null) {
				tmpList.add(tmp);
			}
		}

		return tmpList;
	}
	
	public void delete(TrRate trRate) {
		trRateRepository.delete(trRate);
	}
}
