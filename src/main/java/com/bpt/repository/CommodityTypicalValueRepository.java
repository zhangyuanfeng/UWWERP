package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.User;



/**
 * @author 周昌旭
 *
 */
@Repository

public interface CommodityTypicalValueRepository extends CrudRepository<CommodityTypicalValue, Integer> {

	public CommodityTypicalValue findById(Integer id);
	
	public List<CommodityTypicalValue> findByCommodity(Commodity type);

	public List<CommodityTypicalValue> findAll();

}
