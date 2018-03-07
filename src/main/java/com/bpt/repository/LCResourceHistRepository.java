package com.bpt.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import com.bpt.entity.LcResourceHistMapping;
import com.bpt.entity.LetterofcreditHist;

/**
 * @author 周昌旭
 *
 */
@Repository

public interface LCResourceHistRepository extends CrudRepository<LcResourceHistMapping, Integer> {

	public LcResourceHistMapping findById(Integer id);

	public List<LcResourceHistMapping> findByLetterofcreditHist(LetterofcreditHist lcHist);

}
