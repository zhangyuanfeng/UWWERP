package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ArrivalNotice;


@Repository
public interface ArrivalNoticeRepository extends CrudRepository<ArrivalNotice, Integer>{

	public ArrivalNotice findById(Integer id);
}
