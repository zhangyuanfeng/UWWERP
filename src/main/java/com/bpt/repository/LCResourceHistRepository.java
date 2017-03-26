package com.bpt.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceHistMapping;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHistory;

/**
 * @author 周昌旭
 *
 */
@Repository

public interface LCResourceHistRepository extends CrudRepository<LcResourceHistMapping, Integer> {

	public LcResourceHistMapping findById(Integer id);

	public List<LcResourceHistMapping> findByLetterofcreditHist(LetterofcreditHistory lcHist);
	
}
