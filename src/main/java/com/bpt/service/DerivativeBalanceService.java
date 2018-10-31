package com.bpt.service;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeAccountProfit;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativeFutureGroupBalance;
import com.bpt.entity.DerivativePosition;
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeProductPrice;
import com.bpt.entity.DerivativeTransaction;
import com.bpt.entity.DerivativeTrust;
import com.bpt.entity.DerivativeTrustDetail;
import com.bpt.repository.DerivativeAccountProfitRepository;
import com.bpt.repository.DerivativeAccountRepository;
import com.bpt.repository.DerivativeBalanceRepository;
import com.bpt.repository.DerivativeFutureGroupBalanceRepository;
import com.bpt.repository.DerivativePositionRepository;
import com.bpt.repository.DerivativeProductPriceRepository;
import com.bpt.repository.DerivativeProductRepository;
import com.bpt.repository.DerivativeTransactionRepository;

@Service
public class DerivativeBalanceService {

	@Autowired
	private DerivativeAccountRepository derivativeAccountRepository;
	@Autowired
	private DerivativeProductRepository derivativeProductRepository;
	@Autowired
	private DerivativeProductPriceRepository derivativeProductPriceRepository;
	@Autowired
	private DerivativeBalanceRepository derivativeBalanceRepository;
	@Autowired
	private DerivativePositionRepository derivativePositionRepository;
	@Autowired
	private DerivativeTransactionRepository derivativeTransactionRepository;
	@Autowired
	private DerivativeAccountProfitRepository derivativeAccountProfitRepository;
	@Autowired
	private DerivativeFutureGroupBalanceRepository derivativeFutureGroupBalanceRepository;
	@Autowired
	private DerivativeTrustDetailService derivativeTrustDetailService;
	@Autowired
	private DerivativeTrustService derivativeTrustService;
	@Autowired
	private DerivativePositionService derivativePositionService;
	@Autowired
	private DerivativeProductPriceService derivativeProductPriceService;
	
	private final Logger logger = LoggerFactory.getLogger(DerivativeBalanceService.class);

	public DerivativeBalance findById(int id) {
		return derivativeBalanceRepository.findById(id);
	}
	
	public DerivativeBalance findLatestSetByAccount(Integer accountId){
		return derivativeBalanceRepository.findLatestByAccount(accountId);
	}
	
	public DerivativeBalance findOneByTradeDateAndAccountAndBalanceAmount(Date tradeDate, Integer accountId){
		return derivativeBalanceRepository.findOneByTradeDateAndAccountAndBalanceAmount(tradeDate, accountId);
	}
	
	public List<DerivativeBalance> findByAccount(DerivativeAccount account){
		return derivativeBalanceRepository.findByAccount(account);
	}
	
	public DerivativeBalance findByAccountAndTradeDate(DerivativeAccount account,Date tradeDate){
		return derivativeBalanceRepository.findByAccountAndTradeDate(account, tradeDate);
	}

	public DerivativeBalance save(DerivativeBalance derivativeBalance) {
		return derivativeBalanceRepository.save(derivativeBalance);
	}
	
	public List<DerivativeBalance> save(List<DerivativeBalance> derivativeBalanceList) {
		return (List<DerivativeBalance>) derivativeBalanceRepository.save(derivativeBalanceList);
	}


	public List<DerivativeBalance> findAll() {
		return derivativeBalanceRepository.findAll();
	}
	
	public void dailyFutureBalance(){
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
		
		List<DerivativeFutureGroupBalance>  futureBalanceList = derivativeFutureGroupBalanceRepository.findByTradeDate(new Date());
		
		for(DerivativeFutureGroupBalance futureBalance:futureBalanceList){
			DerivativeFutureGroupBalance lastFutureBalance = 
					derivativeFutureGroupBalanceRepository.findLastTradeDateByAccountAndFutureGroup(futureBalance.getAccount().getId(), futureBalance.getFutureGroup().getId());
			
			List<DerivativeProduct> productList = 
				derivativeProductRepository.findByFutureGroup(futureBalance.getFutureGroup().getId());
			//logger.debug("ProductGroup:"+futureBalance.getFutureGroup().getId()+" LastBalance "+sdfDate.format(lastFutureBalance.getTradeDate()));
			BigDecimal todayPorfit = new BigDecimal("0");

			for(DerivativeProduct product:productList){
				List<DerivativeTransaction> transactionList;
				DerivativePosition newPos = new DerivativePosition();
				//logger.debug("product:"+product.getId());
				newPos.setAccount(futureBalance.getAccount());
				newPos.setProduct(product);
				newPos.setTradeDate(futureBalance.getTradeDate());
				
				int startLot = 0;
				if(lastFutureBalance!=null){
					String startTime = sdfDate.format(lastFutureBalance.getTradeDate());
					String endTime = sdfDate.format(futureBalance.getTradeDate());
					Date currentEnd = new Date();
					Date lastDateEnd = new Date();
					try {
						lastDateEnd = sdf.parse(startTime.trim()+" 15:59:59");
						currentEnd = sdf.parse(endTime.trim()+" 15:59:59");	
					} catch (ParseException e) {
						e.printStackTrace();
					}
					
					DerivativePosition positionList = derivativePositionRepository.findByAccountAndTradeDateAndProduct(futureBalance.getAccount(), lastFutureBalance.getTradeDate(), product);
					transactionList = derivativeTransactionRepository.findByAccountAndProductAndStartTradeDate(futureBalance.getAccount(),product,lastDateEnd,currentEnd);
					if(positionList!=null)
						startLot = positionList.getLot();	
				}else{
					String endTime = sdfDate.format(futureBalance.getTradeDate());
					Date currentEnd = new Date();
					try {
						currentEnd = sdf.parse(endTime.trim()+" 15:59:59");	
					} catch (ParseException e){
						e.printStackTrace();
					}
					transactionList = derivativeTransactionRepository.findByAccountAndProductAndEndTradeDate(futureBalance.getAccount(), product , currentEnd);
				}
				//logger.debug("LastLot:"+startLot);
				BigDecimal realAmount = new BigDecimal("0");
				BigDecimal positionAmount = new BigDecimal("0");
				BigDecimal unrealAmount = new BigDecimal("0");
				
				for(DerivativeTransaction transaction: transactionList){
					if(transaction.getTradeType().getId() == 379){
						realAmount = realAmount.subtract(transaction.getPrice().multiply(new BigDecimal(transaction.getProduct().getLotVolume())).multiply(new BigDecimal(transaction.getLot())));
						positionAmount = positionAmount.add(new BigDecimal(transaction.getLot()));
					}else{
						realAmount = realAmount.add(transaction.getPrice().multiply(new BigDecimal(transaction.getProduct().getLotVolume())).multiply(new BigDecimal(transaction.getLot())));
						positionAmount = positionAmount.subtract(new BigDecimal(transaction.getLot()));
					}
				}
				
				if(lastFutureBalance!=null){
					DerivativeProductPrice lastprice = derivativeProductPriceRepository.findByProductAndTradeDate(product, lastFutureBalance.getTradeDate());
					DerivativeProductPrice price = derivativeProductPriceRepository.findByProductAndTradeDate(product, futureBalance.getTradeDate());
					newPos.setLot(startLot+positionAmount.intValue());
					if(lastprice!=null&&price!=null){
						BigDecimal todayCloseAmount = price.getClosePrice().multiply(new BigDecimal(newPos.getLot())).multiply(new BigDecimal(product.getLotVolume()));
						BigDecimal lastCloseAmnount = lastprice.getClosePrice().multiply(new BigDecimal(startLot)).multiply(new BigDecimal(product.getLotVolume()));
						unrealAmount = todayCloseAmount.subtract(lastCloseAmnount);
					}
				}else{
					DerivativeProductPrice price = derivativeProductPriceRepository.findByProductAndTradeDate(product, futureBalance.getTradeDate());
					newPos.setLot(startLot+positionAmount.intValue());
					if(price!=null){
						BigDecimal todayCloseAmount = price.getClosePrice().multiply(new BigDecimal(newPos.getLot())).multiply(new BigDecimal(product.getLotVolume()));
						unrealAmount = todayCloseAmount;
					}
				}
				
				//logger.debug("TodayLot:"+positionAmount.intValue());		
				if(newPos.getLot() != 0){
					derivativePositionRepository.save(newPos);
				}
				todayPorfit = todayPorfit.add(realAmount.add(unrealAmount));
			}
			
			futureBalance.setTodayGrossProfit(todayPorfit);
			if(lastFutureBalance!=null){
				futureBalance.setTotalCost(lastFutureBalance.getTotalCost().add(futureBalance.getTodaycost()));
				futureBalance.setTotalGrossProfit(lastFutureBalance.getTotalGrossProfit().add(futureBalance.getTodayGrossProfit()));
			}else{
				futureBalance.setTotalCost(futureBalance.getTodaycost());
				futureBalance.setTotalGrossProfit(futureBalance.getTodayGrossProfit());
			}
			futureBalance.setTotalNetProfit(futureBalance.getTotalGrossProfit().subtract(futureBalance.getTotalCost()));
			derivativeFutureGroupBalanceRepository.save(futureBalance);
		}
		
		List<DerivativeTrust> trustList = derivativeTrustService.findAll();
		for(DerivativeTrust trust:trustList){
			DerivativeTrustDetail data = new DerivativeTrustDetail();
			BigDecimal leverageAmount = new BigDecimal("0");
			
			data.setTradeDate(new Date());
			data.setDerivativeTrust(trust);
				
			List<DerivativePosition> positionGroupList = 
						derivativePositionService.findProductGroupByAccountAndTradeDate(trust.getDerivativeAccount(), data.getTradeDate());
			BigDecimal plus = new BigDecimal("0");
			BigDecimal minus = new BigDecimal("0");
			List<Integer> futureGroupList = new Vector<>();
			for(DerivativePosition positionGroup:positionGroupList){
				if(futureGroupList.contains(positionGroup.getProduct().getFutureGroup())){
					continue;
				}else{
					futureGroupList.add(positionGroup.getProduct().getFutureGroup());
				}
				List<DerivativePosition> positionList =
				derivativePositionService.findByAccountAndTradeDateAndFutureType(trust.getDerivativeAccount(), data.getTradeDate(),positionGroup.getProduct().getFutureGroup());
				BigDecimal total = new BigDecimal("0");
				BigDecimal totalPlus = new BigDecimal("0");
				BigDecimal totalMins= new BigDecimal("0");
				for(DerivativePosition position:positionList){
					logger.info("Product:"+position.getProduct().getProductCode());
					DerivativeProductPrice price = derivativeProductPriceService.findByProductAndTradeDate(position.getProduct(), position.getTradeDate());
					if(position.getLot()>0){
						totalPlus = totalPlus.add(price.getClosePrice().multiply(new BigDecimal(position.getProduct().getLotVolume())).multiply(new BigDecimal(position.getLot())));
					}else{
						totalMins = totalMins.add(price.getClosePrice().multiply(new BigDecimal(position.getProduct().getLotVolume())).multiply(new BigDecimal(position.getLot())));
					}
				}
				total = totalPlus.add(totalMins);
				if(total.compareTo(new BigDecimal("0"))>0){
					total = total.add(totalMins.multiply(new BigDecimal("-0.2")));
					plus = plus.add(total);
				}else{
					total = total.add(totalPlus.multiply(new BigDecimal("-0.2")));
					minus = minus.add(total);
				}
			}
				
			leverageAmount = plus.add(minus);
			if(leverageAmount.compareTo(new BigDecimal("0"))>0){
				leverageAmount = leverageAmount.add(minus.multiply(new BigDecimal("-0.3")));
			}else{
				leverageAmount = leverageAmount.multiply(new BigDecimal("-1")).add(plus.multiply(new BigDecimal("0.3")));
			}
			
			logger.info("TotalLeverageAmount:"+leverageAmount);
			
			
			data.setLeverage(leverageAmount.divide(trust.getInitialAmount(), 6, BigDecimal.ROUND_HALF_UP));
			derivativeTrustDetailService.save(data);
		}
	}
	
	public void dailyAccountFutureBalance(DerivativeAccount initaccount){
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
		
		List<DerivativeFutureGroupBalance>  futureBalanceList = derivativeFutureGroupBalanceRepository.findByAccountAndTradeDate(initaccount,new Date());
		
		for(DerivativeFutureGroupBalance futureBalance:futureBalanceList){
			DerivativeFutureGroupBalance lastFutureBalance = 
					derivativeFutureGroupBalanceRepository.findLastTradeDateByAccountAndFutureGroup(futureBalance.getAccount().getId(), futureBalance.getFutureGroup().getId());
			
			List<DerivativeProduct> productList = 
				derivativeProductRepository.findByFutureGroup(futureBalance.getFutureGroup().getId());
			//logger.debug("ProductGroup:"+futureBalance.getFutureGroup().getId()+" LastBalance "+sdfDate.format(lastFutureBalance.getTradeDate()));
			BigDecimal todayPorfit = new BigDecimal("0");

			for(DerivativeProduct product:productList){
				List<DerivativeTransaction> transactionList;
				DerivativePosition newPos = new DerivativePosition();
				//logger.debug("product:"+product.getId());
				newPos.setAccount(futureBalance.getAccount());
				newPos.setProduct(product);
				newPos.setTradeDate(futureBalance.getTradeDate());
				
				int startLot = 0;
				if(lastFutureBalance!=null){
					String startTime = sdfDate.format(lastFutureBalance.getTradeDate());
					String endTime = sdfDate.format(futureBalance.getTradeDate());
					Date currentEnd = new Date();
					Date lastDateEnd = new Date();
					try {
						lastDateEnd = sdf.parse(startTime.trim()+" 15:59:59");
						currentEnd = sdf.parse(endTime.trim()+" 15:59:59");	
					} catch (ParseException e) {
						e.printStackTrace();
					}
					
					DerivativePosition positionList = derivativePositionRepository.findByAccountAndTradeDateAndProduct(futureBalance.getAccount(), lastFutureBalance.getTradeDate(), product);
					transactionList = derivativeTransactionRepository.findByAccountAndProductAndStartTradeDate(futureBalance.getAccount(),product,lastDateEnd,currentEnd);
					if(positionList!=null)
						startLot = positionList.getLot();	
				}else{
					String endTime = sdfDate.format(futureBalance.getTradeDate());
					Date currentEnd = new Date();
					try {
						currentEnd = sdf.parse(endTime.trim()+" 15:59:59");	
					} catch (ParseException e){
						e.printStackTrace();
					}
					transactionList = derivativeTransactionRepository.findByAccountAndProductAndEndTradeDate(futureBalance.getAccount(), product , currentEnd);
				}
				//logger.debug("LastLot:"+startLot);
				BigDecimal realAmount = new BigDecimal("0");
				BigDecimal positionAmount = new BigDecimal("0");
				BigDecimal unrealAmount = new BigDecimal("0");
				
				for(DerivativeTransaction transaction: transactionList){
					if(transaction.getTradeType().getId() == 379){
						realAmount = realAmount.subtract(transaction.getPrice().multiply(new BigDecimal(transaction.getProduct().getLotVolume())).multiply(new BigDecimal(transaction.getLot())));
						positionAmount = positionAmount.add(new BigDecimal(transaction.getLot()));
					}else{
						realAmount = realAmount.add(transaction.getPrice().multiply(new BigDecimal(transaction.getProduct().getLotVolume())).multiply(new BigDecimal(transaction.getLot())));
						positionAmount = positionAmount.subtract(new BigDecimal(transaction.getLot()));
					}
				}
				
				if(lastFutureBalance!=null){
					DerivativeProductPrice lastprice = derivativeProductPriceRepository.findByProductAndTradeDate(product, lastFutureBalance.getTradeDate());
					DerivativeProductPrice price = derivativeProductPriceRepository.findByProductAndTradeDate(product, futureBalance.getTradeDate());
					newPos.setLot(startLot+positionAmount.intValue());
					if(lastprice!=null&&price!=null){
						BigDecimal todayCloseAmount = price.getClosePrice().multiply(new BigDecimal(newPos.getLot())).multiply(new BigDecimal(product.getLotVolume()));
						BigDecimal lastCloseAmnount = lastprice.getClosePrice().multiply(new BigDecimal(startLot)).multiply(new BigDecimal(product.getLotVolume()));
						unrealAmount = todayCloseAmount.subtract(lastCloseAmnount);
					}
				}else{
					DerivativeProductPrice price = derivativeProductPriceRepository.findByProductAndTradeDate(product, futureBalance.getTradeDate());
					newPos.setLot(startLot+positionAmount.intValue());
					if(price!=null){
						BigDecimal todayCloseAmount = price.getClosePrice().multiply(new BigDecimal(newPos.getLot())).multiply(new BigDecimal(product.getLotVolume()));
						unrealAmount = todayCloseAmount;
					}
				}
				
				//logger.debug("TodayLot:"+positionAmount.intValue());		
				if(newPos.getLot() != 0){
					derivativePositionRepository.save(newPos);
				}
				todayPorfit = todayPorfit.add(realAmount.add(unrealAmount));
			}
			
			futureBalance.setTodayGrossProfit(todayPorfit);
			if(lastFutureBalance!=null){
				futureBalance.setTotalCost(lastFutureBalance.getTotalCost().add(futureBalance.getTodaycost()));
				futureBalance.setTotalGrossProfit(lastFutureBalance.getTotalGrossProfit().add(futureBalance.getTodayGrossProfit()));
			}else{
				futureBalance.setTotalCost(futureBalance.getTodaycost());
				futureBalance.setTotalGrossProfit(futureBalance.getTodayGrossProfit());
			}
			futureBalance.setTotalNetProfit(futureBalance.getTotalGrossProfit().subtract(futureBalance.getTotalCost()));
			derivativeFutureGroupBalanceRepository.save(futureBalance);
		}
		
		List<DerivativeTrust> trustList = derivativeTrustService.findAll();
		for(DerivativeTrust trust:trustList){
			DerivativeTrustDetail data = new DerivativeTrustDetail();
			BigDecimal leverageAmount = new BigDecimal("0");
			
			data.setTradeDate(new Date());
			data.setDerivativeTrust(trust);
				
			List<DerivativePosition> positionGroupList = 
						derivativePositionService.findProductGroupByAccountAndTradeDate(trust.getDerivativeAccount(), data.getTradeDate());
			BigDecimal plus = new BigDecimal("0");
			BigDecimal minus = new BigDecimal("0");
			List<Integer> futureGroupList = new Vector<>();
			for(DerivativePosition positionGroup:positionGroupList){
				if(futureGroupList.contains(positionGroup.getProduct().getFutureGroup())){
					continue;
				}else{
					futureGroupList.add(positionGroup.getProduct().getFutureGroup());
				}
				List<DerivativePosition> positionList =
				derivativePositionService.findByAccountAndTradeDateAndFutureType(trust.getDerivativeAccount(), data.getTradeDate(),positionGroup.getProduct().getFutureGroup());
				BigDecimal total = new BigDecimal("0");
				BigDecimal totalPlus = new BigDecimal("0");
				BigDecimal totalMins= new BigDecimal("0");
				for(DerivativePosition position:positionList){
					DerivativeProductPrice price = derivativeProductPriceService.findByProductAndTradeDate(position.getProduct(), position.getTradeDate());
					if(position.getLot()>0){
						totalPlus = totalPlus.add(price.getClosePrice().multiply(new BigDecimal(position.getProduct().getLotVolume())).multiply(new BigDecimal(position.getLot())));
					}else{
						totalMins = totalMins.add(price.getClosePrice().multiply(new BigDecimal(position.getProduct().getLotVolume())).multiply(new BigDecimal(position.getLot())));
					}
				}
				total = totalPlus.add(totalMins);
				if(total.compareTo(new BigDecimal("0"))>0){
					total = total.add(totalMins.multiply(new BigDecimal("-0.2")));
					plus = plus.add(total);
				}else{
					total = total.add(totalPlus.multiply(new BigDecimal("-0.2")));
					minus = minus.add(total);
				}
				logger.info("SubLeverageAmount:"+total);
			}
				
			leverageAmount = plus.add(minus);
			if(leverageAmount.compareTo(new BigDecimal("0"))>0){
				leverageAmount = leverageAmount.add(minus.multiply(new BigDecimal("-0.3")));
			}else{
				leverageAmount = leverageAmount.multiply(new BigDecimal("-1")).add(plus.multiply(new BigDecimal("0.3")));
			}
			
			logger.info("TotalLeverageAmount:"+leverageAmount);
			
			
			data.setLeverage(leverageAmount.divide(trust.getInitialAmount(), 6, BigDecimal.ROUND_HALF_UP));
			derivativeTrustDetailService.save(data);
		}
	}
	
	public void dailyBalance(){
		List<DerivativeAccount> accounts = derivativeAccountRepository.findAllActive();
		
		for(DerivativeAccount account:accounts){
			List<DerivativeBalance> balanceList = derivativeBalanceRepository.findUnsetByAccount(account.getId());
			for(DerivativeBalance balance:balanceList){
				DerivativeBalance lastbalance = derivativeBalanceRepository.findLatestSetByAccount(account.getId());
				BigDecimal realAmount; 
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
				Date currentDate = balance.getTradeDate();
				Date lastDate;
				if(lastbalance!=null){
					lastDate = lastbalance.getTradeDate();
					realAmount = lastbalance.getRealizedAmount();
				}else{
					lastDate = derivativeTransactionRepository.findAccountFristTrade(account);
					DerivativeAccountProfit accountProfit = derivativeAccountProfitRepository.findByDerivativeAccount(account);
					if(accountProfit!=null&&accountProfit.getInitalAmount()!=null){
						realAmount = accountProfit.getInitalAmount();
					}else{
						realAmount = new BigDecimal("0");
					}
				}
				
				if(lastDate==null||currentDate==null){
					break;
				}
				
				String startTime = sdfDate.format(lastDate);
				String endTime = sdfDate.format(currentDate);
				Date currentEnd = new Date();
				Date lastDateEnd = new Date();
				try {
					lastDate = sdf.parse(startTime.trim()+" 00:00:00");
					lastDateEnd = sdf.parse(startTime.trim()+" 15:59:59");
					currentEnd = sdf.parse(endTime.trim()+" 15:59:59");	
				} catch (ParseException e) {
					e.printStackTrace();
				}
				
				List<DerivativePosition> positionList = derivativePositionRepository.findByAccountAndTradeDate(account, lastDate);
					
				List<DerivativeTransaction> transactionList = derivativeTransactionRepository.findByAccountAndTradeDateDuration(account, lastDateEnd, currentEnd);
					
				for(DerivativeTransaction transaction: transactionList){
					Boolean has = false;
					for(DerivativePosition position : positionList){
						if(position.getProduct().getId()==transaction.getProduct().getId()){
							if(transaction.getTradeType().getId() == 379){
								realAmount = realAmount.subtract(transaction.getPrice().multiply(new BigDecimal(transaction.getProduct().getLotVolume())).multiply(new BigDecimal(transaction.getLot())));
								position.setLot(position.getLot()+transaction.getLot());
							}else{
								realAmount = realAmount.add(transaction.getPrice().multiply(new BigDecimal(transaction.getProduct().getLotVolume())).multiply(new BigDecimal(transaction.getLot())));
								position.setLot(position.getLot()-transaction.getLot());
							}
							has = true;
							break;
						}
					}
					if(!has){
						DerivativePosition newPosition = new DerivativePosition();
						newPosition.setAccount(account);
						newPosition.setTradeDate(currentDate);
						newPosition.setProduct(transaction.getProduct());
						if(transaction.getTradeType().getId() == 379){
							realAmount = realAmount.subtract(transaction.getPrice().multiply(new BigDecimal(transaction.getProduct().getLotVolume())).multiply(new BigDecimal(transaction.getLot())));
							newPosition.setLot(0+transaction.getLot());
						}else{
							realAmount = realAmount.add(transaction.getPrice().multiply(new BigDecimal(transaction.getProduct().getLotVolume())).multiply(new BigDecimal(transaction.getLot())));
							newPosition.setLot(0-transaction.getLot());
						}
						positionList.add(newPosition);
					}		
				}
					
				BigDecimal unRealAmount = new BigDecimal("0");
				List<DerivativePosition> newpositions = new Vector<>();
				for(DerivativePosition position : positionList){
						if(position.getLot()==0){
							continue;
					}
					DerivativePosition newposition = new DerivativePosition();
					newposition.setTradeDate(currentDate);
					newposition.setAccount(account);
					newposition.setLot(position.getLot());
					newposition.setProduct(position.getProduct());
					
					newpositions.add(newposition);
						
					DerivativeProductPrice price = derivativeProductPriceRepository.findByProductAndTradeDate(newposition.getProduct(), currentDate);
					if(price!=null)
						unRealAmount = unRealAmount.add(price.getClosePrice().multiply(new BigDecimal(newposition.getLot()).multiply(new BigDecimal(position.getProduct().getLotVolume()))));
				}
					
				balance.setUnrealizedAmount(unRealAmount);
				balance.setRealizedAmount(realAmount.subtract(balance.getTradeCost()));
				balance.setBalanceAmount(balance.getRealizedAmount().add(balance.getUnrealizedAmount()));
					
				derivativeBalanceRepository.save(balance);
				derivativePositionRepository.save(newpositions);
			}
		}
	}
}
