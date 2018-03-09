package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.FinPostingLog;
@Repository
public interface FinPostingLogRepo extends CrudRepository<FinPostingLog, Integer> {

	public FinPostingLog findById(Integer id);
}
