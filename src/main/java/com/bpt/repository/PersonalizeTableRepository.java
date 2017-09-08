package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.PersonalizeTable;

@Repository
public interface PersonalizeTableRepository extends CrudRepository<PersonalizeTable, Integer> {

	public PersonalizeTable findById(Integer id);

	public PersonalizeTable findByCode(String code);

	public List<PersonalizeTable> findAll();

}
