package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.TsiSwap;
import com.bpt.repository.TsiSwapRepository;
import com.bpt.util.ObjectUtils;

@Service
public class TsiSwapService {

	@Autowired
	private TsiSwapRepository tsiSwapRepository;

	public TsiSwap findById(int id) {
		return tsiSwapRepository.findById(id);
	}

	public TsiSwap save(TsiSwap tsiSwap) {
		if (tsiSwap.getDate() == null) {
			return null;
		}
		
		TsiSwap tmp = tsiSwapRepository.findByDate(tsiSwap.getDate());

		if (tmp != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			
			String tmpDate = sdf.format(tmp.getDate());
			String date = sdf.format(tsiSwap.getDate());
			if (date.compareTo(tmpDate) > 0) {
				tsiSwap.setId(tmp.getId());
			} else {
				return tmp;
			}
		}
		
		return tsiSwapRepository.save(tsiSwap);
	}

	public List<TsiSwap> save(List<TsiSwap> tsiSwapList) {
		List<TsiSwap> tmpList = new ArrayList<TsiSwap>();
		
		if (ObjectUtils.isEmpty(tsiSwapList))
			return tmpList;

		for (TsiSwap tsiSwap : tsiSwapList) {
			if (tsiSwap.getDate() == null)
				continue;

			TsiSwap tmp = save(tsiSwap);

			if (tmp != null) {
				tmpList.add(tmp);
			}
		}

		return tmpList;
	}
	
	public void deleteAll() {
		tsiSwapRepository.deleteAll();
	}
	
	public void delete(TsiSwap tsiSwap) {
		tsiSwapRepository.deleteAll();
	}
	
	public void delete(List<TsiSwap> tsiSwapList) {
		tsiSwapRepository.delete(tsiSwapList);
	}

	public List<TsiSwap> findAll() {
		return tsiSwapRepository.findAll();
	}

	public TsiSwap findByDate(Date date) {
		return tsiSwapRepository.findByDate(date);
	}
}
