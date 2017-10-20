package com.bpt.service;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.PersonalizeColumn;
import com.bpt.entity.PersonalizeConfigure;
import com.bpt.entity.PersonalizeTable;
import com.bpt.entity.User;
import com.bpt.repository.PersonalizeConfigureRepository;

@Service
public class PersonalizeConfigureService {

	@Autowired
	private PersonalizeConfigureRepository personalizeConfigureRepository;

	public List<PersonalizeConfigure> findByPersonalizeColumnPersonalizeTableAndUserOrderByOrderNo(
			PersonalizeTable personalizeTable, User user) {
		return personalizeConfigureRepository
				.findByPersonalizeColumnPersonalizeTableAndUserOrderByOrderNo(personalizeTable, user);
	}

	public Integer countByPersonalizeColumnPersonalizeTableAndUser(PersonalizeTable personalizeTable, User user) {
		return personalizeConfigureRepository.countByPersonalizeColumnPersonalizeTableAndUser(personalizeTable, user);
	}

	public PersonalizeConfigure findByPersonalizeColumnAndUser(PersonalizeColumn personalizeColumn, User user) {
		return personalizeConfigureRepository.findByPersonalizeColumnAndUser(personalizeColumn, user);
	}

	public PersonalizeConfigure save(PersonalizeConfigure personalizeConfigure) {
		return personalizeConfigureRepository.save(personalizeConfigure);
	}
	
	@Transactional
	public void save(List<PersonalizeConfigure> personalizeConfigures) {
		for(PersonalizeConfigure personalizeConfigure: personalizeConfigures){
			personalizeConfigureRepository.save(personalizeConfigure);
		}
	}

	public void deleteByPersonalizeColumn(PersonalizeColumn personalizeColumn) {
		personalizeConfigureRepository.deleteByPersonalizeColumn(personalizeColumn);
	}
}
