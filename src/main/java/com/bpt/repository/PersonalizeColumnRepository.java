package com.bpt.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.PersonalizeColumn;
import com.bpt.entity.PersonalizeTable;

@Repository
public interface PersonalizeColumnRepository extends CrudRepository<PersonalizeColumn, String> {

	public List<PersonalizeColumn> findByPersonalizeTable(PersonalizeTable personalizeTable);

	public PersonalizeColumn findByPersonalizeTableAndName(PersonalizeTable personalizeTable, String name);

	public void delete(PersonalizeColumn personalizeColumn);

	@Transactional
	public void deleteByPersonalizeTable(PersonalizeTable personalizeTable);
}
