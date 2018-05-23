package com.bpt.service;

import java.math.BigDecimal;
import java.util.List;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeSwap;
import com.bpt.repository.DerivativeSwapRepository;
import com.bpt.ui.view.derivative.teamPorfit.derivativeswap.DerivativeSwapRequest;
import com.bpt.ui.view.derivative.teamPorfit.derivativeswap.DerivativeSwapResponse;
import com.bpt.ui.view.physical.intention.queryrespond.OfferResponse;

@Service
public class DerivativeSwapService {

	@Autowired
	private DerivativeSwapRepository derivativeSwapRepository;
	@Autowired
	private JdbcTemplate jdbcTemplate;

	public DerivativeSwap findById(Integer id) {
		return derivativeSwapRepository.findById(id);
	}

	public List<DerivativeSwap> findByTeamId(Integer teamId) {
		return derivativeSwapRepository.findByTeamId(teamId);
	}

	public List<DerivativeSwapResponse> findByDerivativeSwapRequest(DerivativeSwapRequest request) {
		String sql = "SELECT  ds.*, t.team_name  FROM derivative_swap ds "
				+ " LEFT JOIN company_team t ON t.id = ds.team_id WHERE 1= 1";
		if (request.getTeamId() != null) {
			sql += " AND team_id = " + request.getTeamId();
		}

		RowMapper<DerivativeSwapResponse> rm = new BeanPropertyRowMapper<>(DerivativeSwapResponse.class);
		return jdbcTemplate.query(sql, rm);
	}

	public BigDecimal findSumProfitByTeamId(Integer teamId) {
		return derivativeSwapRepository.getSumProfitByTeamId(teamId);
	}

	public BigDecimal findSumMarketAmountByTeamId(Integer teamId) {
		return derivativeSwapRepository.getSumMarketAmountByTeamId(teamId);
	}

	public BigDecimal findTotalQtyByTeamId(Integer teamId) {
		return derivativeSwapRepository.findTotalQtyByTeamId(teamId);
	}

	@Transactional
	public DerivativeSwap save(DerivativeSwap entity) {

		if (entity.getSwapContract().startsWith("Q")) {
			entity.setSize(3);
		} else if (entity.getSwapContract().startsWith("Cal")) {
			entity.setSize(12);
		} else {
			entity.setSize(1);
		}

		// save
		entity = derivativeSwapRepository.save(entity);

		List<DerivativeSwap> derivativeSwaps = derivativeSwapRepository
				.findBySwapTypeAndSwapContract(entity.getSwapType(), entity.getSwapContract());
		for (DerivativeSwap ds : derivativeSwaps) {
			ds.setCurrentPrice(entity.getCurrentPrice());
			updateData(ds);
		}
		derivativeSwapRepository.save(derivativeSwaps);

		return entity;
	}

	// 公式计算
	private void updateData(DerivativeSwap entity) {

		BigDecimal closePrice = entity.getClosePrice() == null ? new BigDecimal("0") : entity.getClosePrice();
		Integer closeQty = entity.getCloseQty() == null ? 0 : entity.getCloseQty();
		BigDecimal openCommission = entity.getOpenCommisson() == null ? new BigDecimal("0") : entity.getOpenCommisson();
		BigDecimal closeCommission = entity.getCloseCommisson() == null ? new BigDecimal("0")
				: entity.getCloseCommisson();
		BigDecimal clearFee = entity.getClearFee() == null ? new BigDecimal("0") : entity.getClearFee();

		// market_amount: current_price*(open_qty - close_qty)*size
		entity.setMarketAmount(entity.getCurrentPrice().multiply(new BigDecimal(entity.getSize()))
				.multiply(new BigDecimal(entity.getOpenQty() - closeQty)));

		// profit: (open_qty - close_qty)*size*(current_price-open_price) +
		// close_qty*size*(close_price-open_price) - open_commission - close_commission
		// - clear_fee（如果有空取零）

		BigDecimal firstValue = new BigDecimal(entity.getOpenQty() - closeQty)
				.multiply(new BigDecimal(entity.getSize()))
				.multiply(entity.getCurrentPrice().subtract(entity.getOpenPrice()));
		BigDecimal secondValue = new BigDecimal(closeQty).multiply(new BigDecimal(entity.getSize()))
				.multiply(closePrice.subtract(entity.getOpenPrice()));
		entity.setProfit(
				firstValue.add(secondValue).subtract(openCommission).subtract(closeCommission).subtract(clearFee));
	}

	public void save(List<DerivativeSwap> entities) {
		derivativeSwapRepository.save(entities);
	}

	public void deleteById(Integer id) {
		derivativeSwapRepository.delete(id);
	}
}