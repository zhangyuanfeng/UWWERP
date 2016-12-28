package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.PriceComponent;
import com.bpt.entity.User;



/**
 * @author 周昌旭
 *
 */
@Repository

public interface PriceComponentRepository extends CrudRepository<PriceComponent, Integer> {

	public PriceComponent findById(Integer id);
	
	public PriceComponent findByComponentCode(String componentCode);
	
	public List<PriceComponent> findByComponentType(Item type);

	public List<PriceComponent> findAll();
	

}
