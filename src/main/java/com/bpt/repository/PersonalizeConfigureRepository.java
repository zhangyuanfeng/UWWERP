package com.bpt.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.PersonalizeColumn;
import com.bpt.entity.PersonalizeConfigure;
import com.bpt.entity.PersonalizeTable;
import com.bpt.entity.User;

@SuppressWarnings("unused")
@Repository
public interface PersonalizeConfigureRepository extends CrudRepository<PersonalizeConfigure, String> {

	public List<PersonalizeConfigure> findByPersonalizeColumnPersonalizeTableAndUserOrderByOrderNo(
			PersonalizeTable personalizeTable, User user);

	public Integer countByPersonalizeColumnPersonalizeTableAndUser(PersonalizeTable personalizeTable, User user);

	public PersonalizeConfigure findByPersonalizeColumnAndUser(PersonalizeColumn personalizeColumn, User user);

	@Transactional
	public void deleteByPersonalizeColumn(PersonalizeColumn personalizeColumn);

	@Transactional
	public void deleteByPersonalizeColumnPersonalizeTable(PersonalizeTable personalizeTable);
}
