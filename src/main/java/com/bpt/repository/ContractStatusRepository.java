package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ContractStatus;

@Repository
public interface ContractStatusRepository extends CrudRepository<ContractStatus,Integer>,JpaSpecificationExecutor<ContractStatus>{

	public List<ContractStatus> findAll();
}
