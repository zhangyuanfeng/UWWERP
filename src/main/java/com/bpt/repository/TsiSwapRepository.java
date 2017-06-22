package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.TsiSwap;

@Repository
public interface TsiSwapRepository extends CrudRepository<TsiSwap, Integer> {

	public TsiSwap findById(Integer id);
	
	public List<TsiSwap> findAll();
	
	@Query("SELECT p FROM TsiSwap p where DATE_FORMAT(p.date, '%Y-%m') = DATE_FORMAT(?1, '%Y-%m')")
	public TsiSwap findByDate(Date date);
}
