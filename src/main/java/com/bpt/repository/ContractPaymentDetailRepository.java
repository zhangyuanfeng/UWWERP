package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.User;



/**
 * @author zyf
 *
 */
@Repository

public interface ContractPaymentDetailRepository extends CrudRepository<ContractPaymentDetail, Integer> {

	public ContractPaymentDetail findById(Integer id);
	

	public List<ContractPaymentDetail> findByContractCostContract(Contract type);
	
	public List<ContractPaymentDetail> findByPayment(ContractPayment type);
	
	@Query("select SUM(amount) from ContractPaymentDetail o where o.payment = ?1")
	public List<ContractPaymentDetail> findTotalAmountByPayment(ContractPayment payment_id);
	
	@Query("select SUM(amount) from ContractPaymentDetail o where o.contractCost = ?1 and o.payment.paymentStatus = ?2")
	public Double findTotalAmountByContractCostAndPaymentStatus(ContractCost type,Item Status);
	
	
}
