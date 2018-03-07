package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;

@Repository
public interface LetterofcreditHistRepository extends CrudRepository<LetterofcreditHist, Integer> {

	public Integer countByLcId(Integer id);

	public LetterofcreditHist findById(Integer id);
	
	public List<LetterofcreditHist> findByLcIdOrderById(Integer id);
	
	@Query("select lh from LetterofcreditHist lh where lh.version=(select max(l.version) from LetterofcreditHist l where l.lc=?1 ) and lh.lc=?1")
	public LetterofcreditHist findByLcAndMaxVersion(Letterofcredit letterofcredit);

}
