package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;



/**
 * @author 周昌旭
 *
 */
@Repository

public interface ContractresourceRepository extends CrudRepository<Contractresource, Integer> {

	public Contractresource findById(Integer id);
	
	public List<Contractresource> findByContract(Contract contract);

	public List<Contractresource> findAll();

}
