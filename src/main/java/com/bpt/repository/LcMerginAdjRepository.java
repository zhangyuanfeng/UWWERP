package com.bpt.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BLPool;
import com.bpt.entity.Company;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LCMerginAdj;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.LcCredit;
import com.bpt.entity.Letterofcredit;

@Repository
public interface LcMerginAdjRepository extends CrudRepository<LCMerginAdj, Integer> {

	public List<LCMerginAdj> findAll();
	
	public LCMerginAdj findByLc(Letterofcredit lc);
	
	public LCMerginAdj findByWcBank(Company wcBank);
	
	public LCMerginAdj findById(Integer id);
	
}
