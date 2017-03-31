package com.bpt.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHistory;

@Repository
public interface LetterofcreditHistoryRepository extends CrudRepository<LetterofcreditHistory, Integer> {

	public Integer countByLcId(Integer id);
	
	public LetterofcreditHistory findById(Integer id);
	
	@Query("select lh from LetterofcreditHistory lh where lh.version=(select max(l.version) from LetterofcreditHistory l where l.lc=?1 ) and lh.lc=?1")
	public LetterofcreditHistory findByLcAndMaxVersion(Letterofcredit letterofcredit);

}
