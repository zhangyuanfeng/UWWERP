package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.CommodityGroup;
import com.bpt.entity.CommodityGroupItemMapping;
import com.bpt.entity.Item;

/**
 * 
 * @author 宋永
 *
 */
@Repository
public interface CommodityGroupItemMappingRepository extends CrudRepository<CommodityGroupItemMapping, Integer> {

	@Query("SELECT item FROM CommodityGroupItemMapping WHERE commodityGroup = ?1")
	public List<Item> findItemByCommodityGroup(CommodityGroup commodityGroup);
}
