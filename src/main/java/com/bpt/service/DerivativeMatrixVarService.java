package com.bpt.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ActivityControl;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeMatrixVar;
import com.bpt.entity.DerivativePosition;
import com.bpt.entity.DerivativeProductPrice;
import com.bpt.entity.Item;
import com.bpt.repository.ActivityControlRepository;
import com.bpt.repository.DerivativeMatrixVarRepository;
import com.bpt.util.MatrixUtil;

@Service
public class DerivativeMatrixVarService {

	@Autowired
	private DerivativeMatrixVarRepository derivativeMatrixVarRepository;
	
	@Autowired
	private DerivativePositionService derivativePositionService;
	
	@Autowired
	private DerivativeProductPriceService derivativeProductPriceService;

	public DerivativeMatrixVar findById(Integer id) {
		return derivativeMatrixVarRepository.findById(id);
	}


	public List<DerivativeMatrixVar> findAll() {
		return (List<DerivativeMatrixVar>) derivativeMatrixVarRepository.findAll();
	}

	public DerivativeMatrixVar findByProduct1AndProduct2AndProduct1MonthAndProduct2Month(Item product1,Item product2,Integer month1,Integer month2){
		return derivativeMatrixVarRepository.findByProduct1AndProduct2AndProduct1MonthAndProduct2Month(product1, product2, month1, month2);
	}
	
	public BigDecimal caulateVar(DerivativeAccount account,Date tradeDate){
		BigDecimal var = new BigDecimal(0);
		
		List<DerivativePosition> positionList = derivativePositionService.findByAccountAndTradeDate(account, tradeDate);
		
		BigDecimal totalMarketValue = new BigDecimal(0);
		
		BigDecimal[][] a = new BigDecimal[positionList.size()][1];
		
		int i = 0;
		
		for(DerivativePosition position:positionList){
			DerivativeProductPrice  price = derivativeProductPriceService.findByProductAndTradeDate(position.getProduct(), tradeDate);
			BigDecimal marketPrice = new BigDecimal(0);
			if(price !=null){
				marketPrice = price.getClosePrice().multiply(new BigDecimal(position.getProduct().getLotVolume()*position.getVolume()));
			}
			a[i][0] = marketPrice;			
			totalMarketValue = totalMarketValue.add(marketPrice);		
			i++;
		}
		
		for(int j=0;j<positionList.size();j++){
			a[j][0] = a[j][0].divide(totalMarketValue,4,RoundingMode.HALF_UP);
		}
		
		BigDecimal[][] b = MatrixUtil.transpose(a);
		
		BigDecimal[][] c = new BigDecimal[positionList.size()][positionList.size()];
		
		for(DerivativePosition position:positionList){
			for(DerivativePosition position2:positionList){
				
			}
		}
		
		return var;
	}
}
