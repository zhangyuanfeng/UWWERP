package com.bpt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.entity.LongTermContract;
import com.bpt.entity.LongTermContractAmend;

@Repository
public interface LongTermContractAmendRepository extends JpaRepository<LongTermContractAmend, Integer> {

	@Query("select max(version) from LongTermContractAmend where longTermContract = ?1 group by longTermContract")
	public Integer findMaxVersionByLongTermContract(LongTermContract longTermContract);
	
	@Query(value="SELECT * from long_term_contract_amend where long_term_contract_amend_id = ?1 order by version desc limit 1", nativeQuery = true)
	public LongTermContractAmend findLatestVersionByLongTermContract(Integer longTermContractId);
	
}
