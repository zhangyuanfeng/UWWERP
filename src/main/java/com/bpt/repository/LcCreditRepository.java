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
import com.bpt.entity.Ladingbill;
import com.bpt.entity.LcCredit;

@Repository
public interface LcCreditRepository extends CrudRepository<LcCredit, Integer> {

	@SuppressWarnings("unchecked")
	public LcCredit save(LcCredit lcCredit);

	public List<LcCredit> findAll();
	
	public LcCredit findByBank(Company bank);
	
	@Query("select c.bank from LcCredit c")
	public List<Company> findAllBank();
	
}
