package com.bpt.repository;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeTrust;
import com.bpt.entity.DerivativeTrustDetail;

@Repository
public interface DerivativeTrustDetailRepository extends CrudRepository<DerivativeTrustDetail, Integer> {
	
	@Query(value="SELECT * FROM derivative_trust_detail p where p.trust_id = ?1 and p.trust_total_amount is not null order by trade_date desc limit 1", nativeQuery = true)
	public DerivativeTrustDetail findLastTradeDateByTrust(Integer account);
	
	@Query(value="SELECT * FROM derivative_trust_detail p where p.trade_date < str_to_date(?1,'%Y%m%d') and p.trust_id = ?2 and p.gc_amount > 0 order by trade_date desc limit 1", nativeQuery = true)
	public DerivativeTrustDetail findOneByTradeDateAndTrustAndTotalAmount(String TradeDate, Integer account);
	
	@Query(value="SELECT * FROM derivative_trust_detail p where p.trust_id = ?1 and trade_date < str_to_date(?2,'%Y%m%d') and p.leverage is not null order by trade_date desc limit 1", nativeQuery = true)
	public DerivativeTrustDetail findLastByTradeDateAndDerivativeTrust(Integer account,String date);
	
	@Query(value="SELECT * FROM derivative_trust_detail p where p.trust_id = ?1 and p.leverage is not null order by trade_date desc limit 1", nativeQuery = true)
	public DerivativeTrustDetail findLastTradeDateLeverageByTrust(Integer account);
	
	@Query(value="SELECT * FROM derivative_trust_detail p where p.trade_date = ?1 and p.trust_id = ?2 and p.leverage is not null order by trade_date desc limit 1", nativeQuery = true)
	public DerivativeTrustDetail findOneByTradeDateAndTrustAndLeverage(Date TradeDate, Integer account);
	
	@Query(value="SELECT SUM(manage_fee) FROM derivative_trust_detail p where p.trust_id = ?1", nativeQuery = true)
	public BigDecimal findSumManageFeeByTrust(Integer account);
	
	@Query(value="SELECT SUM(manage_fee) FROM derivative_trust_detail p where trade_date < str_to_date(?1,'%Y%m%d') and p.trust_id = ?2", nativeQuery = true)
	public BigDecimal findSumManageFeeByDateTrust(String TradeDate, Integer account);
	
	@Query(value="SELECT SUM(trust_fee) FROM derivative_trust_detail p where p.trust_id = ?1", nativeQuery = true)
	public BigDecimal findSumTrustFeeByTrust(Integer account);
	
	@Query(value="SELECT SUM(outsourcing_fee) FROM derivative_trust_detail p where p.trust_id = ?1", nativeQuery = true)
	public BigDecimal findSumOutsourcingFeeByTrust(Integer account);
	
	@Query(value="SELECT p.trade_date FROM derivative_trust_detail p where p.trade_date <= ?1 and p.trust_id = ?2 order by p.trade_date desc limit 1", nativeQuery = true)
	public Date findValidDateByTradeDateAndTrust(Date tradeDate, Integer account);
	
	public List<DerivativeTrustDetail> findByTradeDate(Date tradeDate);
	
	@Query("FROM DerivativeTrustDetail p where p.tradeDate <= ?1 and p.derivativeTrust = ?2 order by p.tradeDate desc")
	public List<DerivativeTrustDetail> findByDerivativeTrust(Date tradeDate, DerivativeTrust derivativeTrust);
	
	public DerivativeTrustDetail findByTradeDateAndDerivativeTrust (Date tradeDate, DerivativeTrust derivativeTrust);
}
