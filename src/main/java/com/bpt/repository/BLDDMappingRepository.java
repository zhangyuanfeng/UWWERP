package com.bpt.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Ladingbill;

/**
 * @author zyf
 *
 */
@Repository

public interface BLDDMappingRepository extends CrudRepository<BLDDMapping, Integer> {

	public BLDDMapping findById(Integer id);

	public BLDDMapping findByBlAndDisportDeclaration(Ladingbill bl, DisportDeclaration disportDeclaration);

	public List<BLDDMapping> findByBl(Ladingbill bl);

	public List<BLDDMapping> findByDisportDeclaration(DisportDeclaration disportDeclaration);

	@Query("select SUM(l.amount) from BLDDMapping l where l.bl = ?1")
	public BigDecimal getAssignedQty(Ladingbill bl);

	@Transactional
	public void deleteByDisportDeclarationResource(Contractresource resource);

}
