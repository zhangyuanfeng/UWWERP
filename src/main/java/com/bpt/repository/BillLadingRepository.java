package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Ladingbill;

/**
 * @author zyf
 *
 */
@Repository

public interface BillLadingRepository extends CrudRepository<Ladingbill, Integer> {

	public Ladingbill findById(Integer id);

}
