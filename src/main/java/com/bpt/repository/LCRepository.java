package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.User;



/**
 * @author 周昌旭
 *
 */
@Repository

public interface LCRepository extends CrudRepository<Letterofcredit, Integer> {

	public Letterofcredit findById(Integer id);
	
	public List<Letterofcredit> findAll();
	
	public List<Letterofcredit> findByStatus(Item status);


}
