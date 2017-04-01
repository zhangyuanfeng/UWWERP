package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.NoticeDebet;

@Repository
public interface NoticeDebetRepository extends CrudRepository<NoticeDebet,Integer>{

	
	public NoticeDebet findById(Integer id);
	
	
}
