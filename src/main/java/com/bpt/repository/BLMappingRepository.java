package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BLMapping;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.City;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Province;

/**
 * @author zyf
 *
 */
@Repository

public interface BLMappingRepository extends CrudRepository<BLMapping, Integer> {

	public BLMapping findById(Integer id);

	@Query("select childBL from BLMapping where contractResource = ?1")
	public List<Ladingbill> findBLByParent(Contractresource contractresource);

	@Query("select sum(childBL.weight) from BLMapping where contractResource = ?1")
	public Double findParentUsedAmount(Contractresource contractresource);

	@Query("select m.childBL from BLMapping m where m.parentBL = ?1")
	public List<Ladingbill> findByParentBL(Ladingbill ladingbill);

	public BLMapping findByChildBL(Ladingbill ladingbill);
	
	@Query("select m.parentBL from BLMapping m where m.childBL = ?1")
	public Ladingbill findParentByChildBL(Ladingbill ladingbill);
}
