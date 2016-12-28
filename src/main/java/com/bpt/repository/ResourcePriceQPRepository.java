package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.User;



/**
 * @author 周昌旭
 *
 */
@Repository

public interface ResourcePriceQPRepository extends CrudRepository<ResourcePriceQp, Integer> {

	public ResourcePriceQp findById(Integer id);
	
	public List<ResourcePriceQp> findByContractresource(Contractresource contractid);

	public List<ResourcePriceQp> findAll();
	
	@Transactional 
	public void deleteByContractresource(Contractresource contractid);
	
}
