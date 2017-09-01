package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ArrivalNotice;


@Repository
public interface ArrivalNoticeRepository extends CrudRepository<ArrivalNotice, Integer>{

	public ArrivalNotice findById(Integer id);
	
	public List<ArrivalNotice> findAllByOrderByCreateDateDesc();
}
