package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ContractStatus;
import com.bpt.entity.LongTermContract;

@Repository
public interface LongTermContractRepository extends CrudRepository<LongTermContract, Integer> {

	public LongTermContract findById(Integer id);

	public List<LongTermContract> findAll();
	
	@Query("SELECT c FROM LongTermContract c WHERE c.id in (:ids)")
	public List<LongTermContract> findAll(@Param("ids") List<Integer> id);
	
	public List<LongTermContract> findByStatus(ContractStatus status);
}
