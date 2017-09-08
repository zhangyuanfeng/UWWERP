package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.PersonalizeColumn;
import com.bpt.entity.PersonalizeTable;
import com.bpt.repository.PersonalizeColumnRepository;
import com.bpt.repository.PersonalizeConfigureRepository;

@Service
public class PersonalizeColumnService {

	@Autowired
	private PersonalizeColumnRepository personalizeColumnRepository;
	@Autowired
	private PersonalizeConfigureRepository personalizeConfigureRepository;

	public List<PersonalizeColumn> findByPersonalizeTable(PersonalizeTable personalizeTable) {
		return personalizeColumnRepository.findByPersonalizeTable(personalizeTable);
	}

	public PersonalizeColumn findByPersonalizeTableAndName(PersonalizeTable personalizeTable, String name) {
		return personalizeColumnRepository.findByPersonalizeTableAndName(personalizeTable, name);
	}

	public PersonalizeColumn save(PersonalizeColumn personalizeColumn) {
		return personalizeColumnRepository.save(personalizeColumn);
	}

	public void delete(PersonalizeColumn personalizeColumn) {
		personalizeConfigureRepository.deleteByPersonalizeColumn(personalizeColumn);
		personalizeColumnRepository.delete(personalizeColumn);
	}
}
