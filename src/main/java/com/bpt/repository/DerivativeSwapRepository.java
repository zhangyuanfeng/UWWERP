package com.bpt.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.DerivativeSwap;
import com.bpt.entity.Item;

/**
 * @author zyf
 *
 */
@Repository

public interface DerivativeSwapRepository extends CrudRepository<DerivativeSwap, Integer> {

	public DerivativeSwap findById(Integer id);

	public List<DerivativeSwap> findBySwapTypeAndSwapContract(String swapType, String swapContract);

	public List<DerivativeSwap> findByTeamId(Integer teamId);

	@Query(value = "select SUM(open_qty) from derivative_swap where team_id = ?1 ", nativeQuery = true)
	public BigDecimal getSumProfitByTeamId(Integer teamId);

	@Query(value = "select SUM(market_amount) from derivative_swap where team_id = ?1  ", nativeQuery = true)
	public BigDecimal getSumMarketAmountByTeamId(Integer teamId);

	@Query(value = "select SUM(open_qty*size) from derivative_swap where team_id = ?1 and close_qty = 0 ", nativeQuery = true)
	public BigDecimal findTotalQtyByTeamId(Integer teamId);
}
