package com.bpt.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.RMBUSD;
import com.bpt.repository.RMBUSDRepository;
import com.bpt.repositorySHARE.RMBUSDShareRepository;
import com.bpt.util.ObjectUtils;

@Service
public class RMBUSDService {

	@Autowired
	private RMBUSDShareRepository rmbUSDShareRepository;
	
	@Autowired
	private RMBUSDRepository rmbUSDRepository;

	public RMBUSD findById(int id) {
		return rmbUSDRepository.findById(id);
	}

	public RMBUSD save(RMBUSD rmbUSD) {
		if (rmbUSD.getDate() == null) {
			return null;
		}
		
		RMBUSD tmp = rmbUSDRepository.findByDate(rmbUSD.getDate());

		if (tmp != null) {
			rmbUSD.setId(tmp.getId());
		}
		
		rmbUSDShareRepository.save(rmbUSD);
		
		return rmbUSDRepository.save(rmbUSD);
	}

	public void save(List<RMBUSD> rmbUSDList) {
		List<RMBUSD> tmpList = new ArrayList<>();
		
		if (ObjectUtils.isEmpty(rmbUSDList))
			return;

		for (RMBUSD tsiSwap : rmbUSDList) {
			if (tsiSwap.getDate() == null)
				continue;

			RMBUSD tmp = save(tsiSwap);

			if (tmp != null) {
				tmpList.add(tmp);
			}
		}
		
		rmbUSDShareRepository.save(tmpList);

		rmbUSDRepository.save(tmpList);
	}
	
	public List<RMBUSD> findAll() {
		return rmbUSDRepository.findAll();
	}

	public RMBUSD findByDate(Date date) {
		return rmbUSDRepository.findByDate(date);
	}
}
