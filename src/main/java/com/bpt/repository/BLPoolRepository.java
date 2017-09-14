package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BLPool;

@Repository
public interface BLPoolRepository extends CrudRepository<BLPool, Integer> {

	@SuppressWarnings("unchecked")
	public BLPool save(BLPool bLPool);

	public List<BLPool> findAll();

}
