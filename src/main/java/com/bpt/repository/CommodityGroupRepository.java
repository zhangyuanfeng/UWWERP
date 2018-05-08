package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.CommodityGroup;

/**
 * 
 * @author 宋永
 *
 */
@Repository
public interface CommodityGroupRepository extends CrudRepository<CommodityGroup, Integer> {

	public List<CommodityGroup> findAll();
}
