package com.bpt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractAmend;

/**
 * amend的数据
 * @author zhangxiuzhi
 *
 */
@Repository
public interface ContractAmendRepository extends JpaRepository<ContractAmend, Integer> {

	@Query("select max(version) from ContractAmend where  contract = ?1 group by contract")
	public Integer findMaxVersionByContract(Contract contract);
	
	@Query(value="SELECT * from contract_amend where contract_amend_id = ?1 order by version desc limit 1", nativeQuery = true)
	public ContractAmend findLatestVersionByContract(Integer contract_id);
	
}
