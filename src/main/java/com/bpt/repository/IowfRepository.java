package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ActivityControl;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Iowf;


@Repository
public interface IowfRepository extends CrudRepository<Iowf, Integer>{

	public Iowf findById(Integer id);
	
	public List<Iowf> findAll();
	
	public List<Iowf> findByLang(String lang);
}
