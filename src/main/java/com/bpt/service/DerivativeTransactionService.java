package com.bpt.service;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativeTransaction;
import com.bpt.repository.DerivativeBalanceRepository;
import com.bpt.repository.DerivativeTransactionRepository;
import com.bpt.ui.view.derivative.derivativeProductPrice.search.DerivativeProductPriceResponse;
import com.bpt.ui.view.derivative.derivativeTransaction.DerivativeTransactionRequest;
import com.bpt.ui.view.derivative.derivativeTransaction.DerivativeTransactionResponse;
import com.bpt.util.ObjectUtils;
import com.constant.StringConstants;

@Service
public class DerivativeTransactionService {

	@Autowired
	private DerivativeTransactionRepository derivativeTransactionRepository;
	@Autowired
	private DerivativeBalanceRepository derivativeBalanceRepository;

	final Logger logger = LoggerFactory.getLogger(DerivativeTransactionService.class);
	
	public DerivativeTransaction findById(int id) {
		return derivativeTransactionRepository.findById(id);
	}
	
	public DerivativeTransaction save(DerivativeTransaction derivativeTransaction) {
		return derivativeTransactionRepository.save(derivativeTransaction);
	}
	
	public List<DerivativeTransaction> save(List<DerivativeTransaction> derivativeTransactionList) {
		return (List<DerivativeTransaction>) derivativeTransactionRepository.save(derivativeTransactionList);
	}
	
	public List<DerivativeTransaction> save(DerivativeBalance derivativeBalance, List<DerivativeTransaction> derivativeTransactionList) {
		if (derivativeBalance == null 
				|| derivativeBalance.getAccount() == null || derivativeBalance.getAccount().getId() == null
				|| derivativeBalance.getTradeDate() == null
				|| ObjectUtils.isEmpty(derivativeTransactionList))
			return null;
		
		DerivativeAccount account = derivativeBalance.getAccount();
		Date tradeDate = derivativeBalance.getTradeDate();
		
		DerivativeBalance tmpExisted = derivativeBalanceRepository.findByAccountAndTradeDate(account, tradeDate);
		
		if (tmpExisted == null) {
			derivativeBalanceRepository.save(derivativeBalance);
		} else {
			tmpExisted.setTradeDate(derivativeBalance.getTradeDate());
			tmpExisted.setDepositAmount(derivativeBalance.getDepositAmount());
			tmpExisted.setTradeCost(derivativeBalance.getTradeCost());
			
			derivativeBalanceRepository.save(tmpExisted);
		}
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		String dateStr = dateFormat.format(tradeDate);

		SimpleDateFormat toDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		
		List<DerivativeTransaction> list = new ArrayList<>();
		for (DerivativeTransaction derivativeTransaction : derivativeTransactionList) {
			derivativeTransaction.setDerivativeAccount(account);
			
			derivativeTransaction.setTradeDate(
					toDate.parse(dateStr + " " + derivativeTransaction.getFormatTime(), new ParsePosition(0)));
			
			if (derivativeTransaction.getTradeDate() != null) {
				list.add(derivativeTransaction);
			}
		}
		
		if (!ObjectUtils.isEmpty(list)) {
			String dateStartStr = dateFormat.format(new Date(tradeDate.getTime() - 1 * 24 * 60 * 60 * 1000));
			Date dateStart = toDate.parse(dateStartStr + " " + StringConstants.Derivative_Transaction_Time_Start
					, new ParsePosition(0));
			
			Date dateEnd = toDate.parse(dateStr + " " + StringConstants.Derivative_Transaction_Time_End
					, new ParsePosition(0));
			
			delete(derivativeTransactionRepository.findByAccountAndTradeDateDuration(account, dateStart, dateEnd));
		
			list = save(list);
		}
		
		return list;
	}

	public void delete(DerivativeTransaction derivativeTransaction) {
		derivativeTransactionRepository.delete(derivativeTransaction);
	}
	
	public void delete(List<DerivativeTransaction> derivativeTransactionList) {
		derivativeTransactionRepository.delete(derivativeTransactionList);
	}

	public List<DerivativeTransaction> findAll() {
		return derivativeTransactionRepository.findAll();
	}
	
	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	public List<DerivativeTransactionResponse> findDerivativeTransactionBySql(DerivativeTransactionRequest request) {
		RowMapper<DerivativeTransactionResponse> rowMappernew =
				new BeanPropertyRowMapper<>(DerivativeTransactionResponse.class);

		String sql = "SELECT tmp.id, tmp.trade_date tradeDate, tmp.lot, tmp.price, "
				+ "da.account_name account, dp.product_code productCode, dp.product_name productName, pt.name positionType, tt.name tradeType "
				+ "from derivative_transaction tmp "
				+ "left outer join derivative_account da on da.id=tmp.account_id "
				+ "left outer join derivative_product dp on dp.id=tmp.product_id "
				+ "left outer join item pt on pt.id=tmp.position_type_id "
				+ "left outer join item tt on tt.id=tmp.trade_type_id "
				+ "WHERE 1=1 ";

		// 添加搜索条件
		if (request != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

			if (request.getTradeDateStart() != null)
				sql += "and UNIX_TIMESTAMP(tmp.trade_date) >= UNIX_TIMESTAMP('"+ sdf.format(request.getTradeDateStart()) +" 00:00:00') ";

			if (request.getTradeDateEnd() != null)
				sql += "and UNIX_TIMESTAMP(tmp.trade_date) <= UNIX_TIMESTAMP('"+ sdf.format(request.getTradeDateEnd()) +" 23:59:59') ";
			
			if (request.getAccountId() != null) 
				sql += "and tmp.account_id = "+ request.getAccountId() +" ";
			
			if (request.getProductId() != null) 
				sql += "and tmp.product_id = "+ request.getProductId() +" ";
			
			if (request.getFutureGroupId() != null) 
				sql += "and dp.future_group = "+ request.getFutureGroupId() +" ";
		}

		return jdbcTemplate.query(sql, rowMappernew);
	}
}
