package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.BLMapping;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.City;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Province;

/**
 * @author zyf
 *
 */
@Repository

public interface BLDDMappingRepository extends CrudRepository<BLDDMapping, Integer> {

	public BLDDMapping findById(Integer id);
	
	public List<BLDDMapping> findByBl(Ladingbill bl);
	
	public List<BLDDMapping> findByDisportDeclaration(DisportDeclaration disportDeclaration);
	
	@Query("select SUM(l.amount) from BLDDMapping l where l.bl = ?1")
	public Double getAssignedQty(Ladingbill bl);
}
