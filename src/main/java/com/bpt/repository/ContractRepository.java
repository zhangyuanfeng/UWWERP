package com.bpt.repository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.entity.LongTermContract;

/**
 * @author 周昌旭
 *
 */
@Repository

public interface ContractRepository extends CrudRepository<Contract, Integer> {

	public Contract findById(Integer id);

	@Query("select c.contractId from Contract c where c.id = ?1 ")
	public String findContractIdById(Integer id);
	
	@Query("select c from Contract c where c.statusId.activeResourceFlag in ('1','2') ")
	public List<Contract> findAllActiveContract();

	public Contract findByContractId(String contractid);

	public Contract findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);

	public List<Contract> findByPaymentTermIdAndStatusId(Item paymentTerm, ContractStatus statusId);

	public List<Contract> findAll();

	public List<Contract> findByStatusId(ContractStatus statusId);

	@Query("select c from Contract c where c.statusId.statusName like :condition%")
	public List<Contract> findByStatusIdName(@Param("condition") String condition);

	@Query("select c from Contract c where c.statusId.id != :statusId")
	public List<Contract> findByNotStatusId(@Param("statusId") Integer statusId);

	@Query("select c from Contract c where c.statusId.id in (:statusIds)")
	public List<Contract> findByStatusIds(@Param("statusIds") List<Integer> statusIds);

	@Query("select c,cr from Contract c,Contractresource cr where c.id=cr.contract ")
	public List<Contract> findByContractId();

	public List<Contract> findByRoleId(Item roleId);

	public List<Contract> findByCounterpartyId(Company counterpartyId);

	public List<Contract> findByCounterpartyIdAndRoleId(Company counterpartyId, Item roleId);

	public List<Contract> findByCounterpartyIdAndRoleId(String id, Item roleId);
	
	public List<Contract> findByLongTermContract(LongTermContract longTermContract);

}
