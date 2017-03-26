package com.bpt.service.history;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.aop.history.BaseHistoryService;
import com.bpt.entity.history.CountryHistory;
import com.bpt.repository.history.CountryHistoryRepository;

@Service
public class CountryHistoryService implements BaseHistoryService {

	@Autowired
	private CountryHistoryRepository countryHistoryRepository;

	public void save(CountryHistory countryHistory) {
		countryHistoryRepository.save(countryHistory);
	}

	@Override
	public Integer countBySourceId(Integer id) {
		return countryHistoryRepository.countByCountryId(id);
	}

	@Override
	public void save(BaseEntityHistory entryHistory) {
		countryHistoryRepository.save((CountryHistory) entryHistory);
	}

}
