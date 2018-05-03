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

	public List<DerivativeSwap> findByTeamId(Integer teamId);

	public BigDecimal findSumProfitByTeamId(Integer teamId);
	
	public BigDecimal findSumMarketAmountByTeamId(Integer teamId);
}
