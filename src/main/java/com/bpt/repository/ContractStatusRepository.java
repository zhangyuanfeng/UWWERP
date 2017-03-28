package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ContractStatus;

@Repository
public interface ContractStatusRepository
		extends CrudRepository<ContractStatus, Integer>, JpaSpecificationExecutor<ContractStatus> {

	public List<ContractStatus> findAll();

	@Query("select c from ContractStatus c where c.statusName like :condition%")
	public List<ContractStatus> findByStatusName(@Param("condition") String condition);
	
	public List<ContractStatus> findByActiveResourceFlag(String condition);

	@Query("select t from ContractStatus t where lower(t.statusName)= lower(:name)")
	public ContractStatus findByName(@Param("name") String name);
}
