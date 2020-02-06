package com.bpt.repository;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;

/**
 * @author zyf
 *
 */
@Repository

public interface ContractPaymentRepository extends CrudRepository<ContractPayment, Integer> {

	public ContractPayment findById(Integer id);

	public String findPaymentRefById(Integer id);

	public ContractPayment findByPaymentRef(String paymentRef);

	public List<ContractPayment> findByPaymentStatusOrderByCreateTimeDesc(Item status);

	public List<ContractPayment> findByContractId(Integer contractId);
	
	public List<ContractPayment> findByLc(Letterofcredit lc);

	@Query("select SUM(amount) from ContractPayment o where o.lc = ?1")
	public BigDecimal findTotalAmountByLC(Letterofcredit lc);

	@Query("select count(d.id) from ContractPayment d where DATE_FORMAT(d.createTime, '%Y-%m-%d')=DATE_FORMAT(NOW(), '%Y-%m-%d')")
	public Integer findforPaymentRef();

	@Query("select cp from ContractPayment cp where cp.updateTime >= ?1 and cp.updateTime <= ?2 and cp.paymentStatus in (?3)")
	public List<ContractPayment> findByPaymentDateRangeStatus(Date startDate, Date endDate, Item... status);

	@Query("select cp from ContractPayment cp where cp.createTime >= ?1 and cp.createTime <= ?2 and cp.paymentStatus in (?3) and cp.updateTime is null")
	public List<ContractPayment> findByCreateDateRangeStatus(Date startDate, Date endDate, Item... status);
	
	@Query(value = "select cp.* from contract_payment cp "
			+ " left join contract_payment_detail cpd on cp.id = cpd.payment_id where cpd.id is null  and cp.payment_status = 246 ", nativeQuery = true)
	public List<ContractPayment> findByPendingLCPayment();

	public List<ContractPayment> findByPayRoleAndAmount(Item payRole, BigDecimal amount);
}
