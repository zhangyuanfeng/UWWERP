package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.City;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Province;

/**
 * @author zyf
 *
 */
@Repository

public interface BillLadingRepository extends CrudRepository<Ladingbill, Integer> {

	public Ladingbill findById(Integer id);
	
	public List<Ladingbill> findByResource(Contractresource contractresource);

	public Ladingbill findByResourceAndBlRef(Contractresource contractresource,String blRef);
}
