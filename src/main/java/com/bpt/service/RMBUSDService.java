package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.RMBUSD;
import com.bpt.entity.TSISwap;
import com.bpt.repository.RMBUSDRepository;
import com.bpt.util.ObjectUtils;

@Service
public class RMBUSDService {

	@Autowired
	private RMBUSDRepository rmbUSDRepository;

	public TSISwap findById(int id) {
		return rmbUSDRepository.findById(id);
	}

	public RMBUSD save(RMBUSD rmbUSD) {
		if (rmbUSD.getDate() == null) {
			return null;
		}
		
		RMBUSD tmp = rmbUSDRepository.findByDate(rmbUSD.getDate());

		if (tmp != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			
			String tmpDate = sdf.format(tmp.getDate());
			String date = sdf.format(rmbUSD.getDate());
			if (date.compareTo(tmpDate) >= 0) {
				rmbUSD.setId(tmp.getId());
			} else {
				return tmp;
			}
		}
		
		return rmbUSDRepository.save(rmbUSD);
	}

	public List<RMBUSD> save(List<RMBUSD> rmbUSDList) {
		List<RMBUSD> tmpList = new ArrayList<>();
		
		if (ObjectUtils.isEmpty(rmbUSDList))
			return tmpList;

		for (RMBUSD tsiSwap : rmbUSDList) {
			if (tsiSwap.getDate() == null)
				continue;

			RMBUSD tmp = save(tsiSwap);

			if (tmp != null) {
				tmpList.add(tmp);
			}
		}

		return tmpList;
	}
	
	public List<RMBUSD> findAll() {
		return rmbUSDRepository.findAll();
	}

	public RMBUSD findByDate(Date date) {
		return rmbUSDRepository.findByDate(date);
	}
}
