package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ContractAmend;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ContractresourceAmend;



/**
 * amend 以后的资源信息
 * @author zhangxiuzhi
 *
 */
@Repository

public interface ContractresourceAmendRepository extends JpaRepository<ContractresourceAmend, Integer> {

	public ContractresourceAmend findById(Integer id);

	@Query("select r  from ContractresourceAmend r where r.contractAmend=?1")
	public  List<ContractresourceAmend> findByContractId(ContractAmend contract);
	
	public  List<ContractresourceAmend> findByCounterpartyResource(Contractresource resource);
	
	public ContractresourceAmend findByContractAmendAndResourceRef(ContractAmend contractAmend,String resourceRef);
	
}
