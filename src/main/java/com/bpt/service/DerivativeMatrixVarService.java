package com.bpt.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ActivityControl;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeMatrixVar;
import com.bpt.entity.DerivativePosition;
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeProductPrice;
import com.bpt.entity.DerivativeReturn;
import com.bpt.entity.Item;
import com.bpt.repository.ActivityControlRepository;
import com.bpt.repository.DerivativeMatrixVarRepository;
import com.bpt.repository.DerivativeReturnRepository;
import com.bpt.util.MatrixUtil;
import com.bpt.util.NumberUtils;

@Service
public class DerivativeMatrixVarService {

	@Autowired
	private DerivativeMatrixVarRepository derivativeMatrixVarRepository;
	
	@Autowired
	private DerivativePositionService derivativePositionService;
	
	@Autowired
	private ItemService itemService;
	
	@Autowired
	private DerivativeProductPriceService derivativeProductPriceService;
	
	@Autowired
	private DerivativeReturnRepository derivativeReturnRepository;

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
		BigDecimal totalReturnValue = new BigDecimal(0);
		
		BigDecimal[][] a = new BigDecimal[positionList.size()][1];
		
		if(positionList.size()==0)
			return new BigDecimal(0);
		int i = 0;
		
		for(DerivativePosition position:positionList){
			DerivativeProductPrice  price = derivativeProductPriceService.findByProductAndTradeDate(position.getProduct(), tradeDate);
			BigDecimal marketPrice = new BigDecimal(0);
			
			DerivativeProduct product = position.getProduct();
			String month = product.getProductName().substring(product.getProductName().length()-4);
			
			int dmonth = 0;
					
			if(price !=null){
				marketPrice = price.getClosePrice().multiply(new BigDecimal(product.getLotVolume()*position.getLot()).abs());
				
				try {
					DateFormat formatter = new SimpleDateFormat("yyMM");
					
					//商品月份
					int pmonth = formatter.parse(month).getMonth();
					
//					System.out.println("Product"+product.getProductName()+"Month"+pmonth);
					
					//取得当前交易月，如果超过10号算到下一月
					LocalDate todaydate = LocalDate.now();
					todaydate = todaydate.plusDays(20);
					todaydate.withDayOfMonth(1);
					int currentMonth = todaydate.getMonth().getValue();
					dmonth = pmonth - currentMonth;
					
//					System.out.println("Product"+product.getProductName()+"MonthDiff"+dmonth);
					
					//处理跨年
					if(dmonth<0)
						dmonth += 12;
				} catch (ParseException e) {
					e.printStackTrace();
				}
				
				DerivativeReturn devreturn = derivativeReturnRepository.findByProductAndProductMonth(itemService.findById(product.getFutureGroup()), dmonth);
				
				if(devreturn!=null){
					BigDecimal dailyReturn= price.getClosePrice().multiply(new BigDecimal(product.getLotVolume()*position.getLot())).multiply(devreturn.getValue());
//					System.out.println("Product"+product.getProductName()+"devreturn"+devreturn.getValue()+"DailyReturn"+dailyReturn);
					totalReturnValue = totalReturnValue.add(dailyReturn);
				}
				
			}
			a[i][0] = marketPrice;			
			totalMarketValue = totalMarketValue.add(marketPrice);		
			i++;
		}
		
		for(int j=0;j<positionList.size();j++){
			a[j][0] = a[j][0].divide(totalMarketValue,4,RoundingMode.HALF_UP);
		}
		
		if(a.length == 0)
			return new BigDecimal(0);
		
		BigDecimal[][] b = MatrixUtil.transpose(a);
		
		BigDecimal[][] c = new BigDecimal[positionList.size()][positionList.size()];
		
//		System.out.println("marketValue"+totalMarketValue);
//		System.out.println("returnValue"+totalReturnValue);
		
		int l = 0;
		
		for(DerivativePosition position:positionList){
			int k = 0;
			for(DerivativePosition position2:positionList){
				BigDecimal value = new BigDecimal(0);
				//对应的商品
				DerivativeProduct product1 = position.getProduct();
				DerivativeProduct product2 = position2.getProduct();
				Item type1 = itemService.findById(product1.getFutureGroup());
				Item type2 = itemService.findById(product2.getFutureGroup());
				
				String month1 = product1.getProductName().substring(product1.getProductName().length()-4);
				String month2 = product2.getProductName().substring(product2.getProductName().length()-4);
				
				DateFormat formatter = new SimpleDateFormat("yyMM");
				
				int dmonth1 = 0;
				int dmonth2 = 0;
				try {
					//商品月份
					int pmonth1 = formatter.parse(month1).getMonth();
					int pmonth2 = formatter.parse(month2).getMonth();
					
					//取得当前交易月，如果超过10号算到下一月
					LocalDate todaydate = LocalDate.now();
					todaydate = todaydate.plusDays(20);
					todaydate.withDayOfMonth(1);
					int currentMonth = todaydate.getMonth().getValue();
					dmonth1 = pmonth1 - currentMonth;
					dmonth2 = pmonth2 - currentMonth;
					
					//处理跨年
					if(dmonth1<0)
						dmonth1 += 12;
						
					if(dmonth2<0)
						dmonth2 += 12;
				} catch (ParseException e) {
					e.printStackTrace();
				}
				
				//取得对应的Var值
				DerivativeMatrixVar matrix = findByProduct1AndProduct2AndProduct1MonthAndProduct2Month(type1,type2,dmonth1,dmonth2);
				if(matrix!=null){
					value = matrix.getValue();
				}
				c[k][l] = value;
				System.out.println("P1:"+product1.getProductName()+"P2:"+product2.getProductName()+"Value"+value);
				k++;
			}
			l++;
		}
		BigDecimal[][] temp = multiply(b, c);
		BigDecimal[][] varDate = multiply(temp ,a);
		BigDecimal varValue = varDate[0][0];
//		System.out.println("matrixValue"+varValue);
		
		var = totalReturnValue.subtract(NumberUtils.sqrt(varValue,16).multiply(new BigDecimal(1.65).multiply(totalMarketValue)));
		
		System.out.println("varValue"+var);
		
		return var;
	}
	
    public BigDecimal[][] multiply(BigDecimal[][] a, BigDecimal[][] b) {
        int m1 = a.length;
        int n1 = a[0].length;
        int m2 = b.length;
        int n2 = b[0].length;
        if (n1 != m2) throw new RuntimeException("Illegal matrix dimensions.");
        BigDecimal[][] c = new BigDecimal[m1][n2];
        for (int i = 0; i < m1; i++)
            for (int j = 0; j < n2; j++){
            	c[i][j] = new BigDecimal(0);
                for (int k = 0; k < n1; k++){
                    c[i][j] =  c[i][j].add(a[i][k].multiply(b[k][j]));
                }
            }
        return c;
    }
}
