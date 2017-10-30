package com.bpt.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.RMBHKD;
import com.bpt.repository.RMBHKDRepository;
import com.bpt.util.ObjectUtils;

@Service
public class RMBHKDService {

	@Autowired
	private RMBHKDRepository rmbHKDRepository;

	public RMBHKD findById(int id) {
		return rmbHKDRepository.findById(id);
	}

	public RMBHKD save(RMBHKD rmbHKD) {
		if (rmbHKD.getDate() == null) {
			return null;
		}
		
		RMBHKD tmp = rmbHKDRepository.findByDate(rmbHKD.getDate());

		if (tmp != null) {
			rmbHKD.setId(tmp.getId());
		}
		
		return rmbHKDRepository.save(rmbHKD);
	}

	public List<RMBHKD> save(List<RMBHKD> rmbHKDList) {
		List<RMBHKD> tmpList = new ArrayList<>();
		
		if (ObjectUtils.isEmpty(rmbHKDList))
			return tmpList;

		for (RMBHKD tsiSwap : rmbHKDList) {
			if (tsiSwap.getDate() == null)
				continue;

			RMBHKD tmp = save(tsiSwap);

			if (tmp != null) {
				tmpList.add(tmp);
			}
		}

		return tmpList;
	}
	
	public List<RMBHKD> findAll() {
		return rmbHKDRepository.findAll();
	}

	public RMBHKD findByDate(Date date) {
		return rmbHKDRepository.findByDate(date);
	}
}
