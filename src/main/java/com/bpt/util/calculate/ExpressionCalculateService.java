package com.bpt.util.calculate;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLMapping;
import com.bpt.entity.CommodityMarketValue;
import com.bpt.entity.ContractCostPriceDetail;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractResourcePriceForcast;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Country;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.MarketElement;
import com.bpt.entity.MarketFutureElement;
import com.bpt.entity.Pair;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.repository.BillLadingRepository;
import com.bpt.repository.CommodityTypicalValueRepository;
import com.bpt.repository.ContractCostPriceDetailRepository;
import com.bpt.repository.ContractResourcePriceForcastRepository;
import com.bpt.repository.ContractShipmentEventRepository;
import com.bpt.repository.ItemRepository;
import com.bpt.repository.PriceIndexLocalRepository;
import com.bpt.repositorySHARE.MarketElementRepository;
import com.bpt.repository.ResourceComponentRepository;
import com.bpt.repository.ResourcePriceQpRepository;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.MarketElementService;
import com.bpt.service.MarketFutureElementService;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;

import fr.expression4j.basic.MathematicalElement;
import fr.expression4j.basic.Operator;
import fr.expression4j.basic.OperatorManager;
import fr.expression4j.basic.impl.ComplexOrRealExpressionElement;
import fr.expression4j.basic.impl.ConstantOrVariableExpressionElement;
import fr.expression4j.basic.impl.FunctionExpressionElement;
import fr.expression4j.basic.impl.ParenthesisExpressionElement;
import fr.expression4j.core.Expression;
import fr.expression4j.core.ExpressionModel;
import fr.expression4j.core.Parameters;
import fr.expression4j.core.exception.EvalException;
import fr.expression4j.core.exception.ModelException;
import fr.expression4j.core.exception.ParsingException;
import fr.expression4j.factory.ExpressionFactory;
import fr.expression4j.factory.ExpressionModelFactory;
import fr.expression4j.factory.NumberFactory;
import fr.expression4j.factory.OperatorFactory;
import fr.expression4j.factory.OperatorManagerFactory;

@Service
public class ExpressionCalculateService {

	@Autowired
	private PriceIndexLocalRepository priceComponentRepository;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private CommodityTypicalValueRepository commodityTypicalValueRepository;

	@Autowired
	private ResourceComponentRepository resourceComponentRepository;

	@Autowired
	private ContractShipmentEventRepository contractShipmentEventRepository;

	@Autowired
	private MarketElementRepository marketElementRepository;
	
	@Autowired
	private MarketElementService marketElementSvc;

	@Autowired
	private MarketFutureElementService marketFutureElementRepository;

	@Autowired
	private ResourcePriceQpRepository resourcePriceQPRepository;

	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	
	@Autowired
	private ContractResourcePriceForcastRepository contractResourcePriceForcastRepository;

	@Autowired
	private ItemRepository itemService;

	@Autowired
	private BillLadingRepository billLadingService;

	@Autowired
	private ContractCostPriceDetailRepository contractCostPriceDetailRepository;
	
	@Autowired
	private BLResourceMappingService blResourceMappingService;
	
	@Autowired
	private BLMappingService blMappingService;


	public BigDecimal getMKTPrice(ContractResourcePrice contractResourcePrice, String ParameterPeriod) {

		try {

			ExpressionModel customOperatorExpressionModel = ExpressionModelFactory.getExpressionModel("CustomOperatorExpressionModel");
			
			if(customOperatorExpressionModel==null){
				
				customOperatorExpressionModel = ExpressionModelFactory
							.createExpressionModel("CustomOperatorExpressionModel");
				
				// create the new operator
				Operator maxOperator = OperatorFactory.createOperator("max", "$", false);
				Operator supOperator = OperatorFactory.createOperator("sup", "#", false);
				Operator plusOperator = OperatorFactory.createOperator("plus", "+", false);
				Operator minusOperator = OperatorFactory.createOperator("minus", "-", false);
				Operator divOperator = OperatorFactory.createOperator("div", "/", false);
				Operator timeOperator = OperatorFactory.createOperator("time", "*", false);
				Operator greaterOperator = OperatorFactory.createOperator("greater", ">", false);
				Operator ifOperator = OperatorFactory.createOperator("if", "^", false);
				// add binary operator supported by the specific expression model
				customOperatorExpressionModel.addBinaryOperator(supOperator, 1);
				customOperatorExpressionModel.addBinaryOperator(plusOperator, 2);
				customOperatorExpressionModel.addBinaryOperator(minusOperator, 2);
				customOperatorExpressionModel.addBinaryOperator(divOperator, 3);
				customOperatorExpressionModel.addBinaryOperator(timeOperator, 3);
				customOperatorExpressionModel.addBinaryOperator(maxOperator, 4);
				customOperatorExpressionModel.addBinaryOperator(greaterOperator, 5);
				customOperatorExpressionModel.addBinaryOperator(ifOperator, 6);
				
				// add standardexpression element
				customOperatorExpressionModel.addExpressionElement(new ComplexOrRealExpressionElement(), 1);
				customOperatorExpressionModel.addExpressionElement(new FunctionExpressionElement(), 2);
				customOperatorExpressionModel.addExpressionElement(new ConstantOrVariableExpressionElement(), 3);
				customOperatorExpressionModel.addExpressionElement(new ParenthesisExpressionElement(), 4);
				
				Expression expression = ExpressionFactory.createExpression("ROUND(x,y)=x#y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);

				Expression expression3 = ExpressionFactory.createExpression("MAX(x,y)=x$y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);
				
				Expression expression4 = ExpressionFactory.createExpression("IF(x,y)=x^y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);
			}

			OperatorManager supOperatorManager = OperatorManagerFactory.getOperatorManager("supOperatorManager");

			if(supOperatorManager==null){
				supOperatorManager = OperatorManagerFactory.createOperatorManager("supOperatorManager");
				supOperatorManager.addOperatorImpl(new OperatorSupRealReal());
				supOperatorManager.addOperatorImpl(new OperatorPlussRealReal());
				supOperatorManager.addOperatorImpl(new OperatorMinusRealReal());
				supOperatorManager.addOperatorImpl(new OperatorDivRealReal());
				supOperatorManager.addOperatorImpl(new OperatorTimeRealReal());
				supOperatorManager.addOperatorImpl(new OperatorMaxRealReal());
				supOperatorManager.addOperatorImpl(new OperatorGreaterRealReal());
				supOperatorManager.addOperatorImpl(new OperatorIFRealReal());
			}

			String userexpression = contractResourcePrice.getComponentDetail().replaceAll(" ", "");

			if (StringUtils.isTrimEmpty(userexpression)) {
				return new BigDecimal("0");
			}

			if (userexpression != null && userexpression.startsWith("-")) {
				userexpression = "0" + userexpression;
			}

			userexpression = userexpression.toUpperCase();

			StringTokenizer st = new StringTokenizer(userexpression, "(,)+-*/>");

			Vector<String> elements = new Vector<String>();
			while (st.hasMoreElements()) {
				String element = st.nextToken().trim();
				if (!element.equals("ROUND") && !element.equals("MAX")&& !element.equals("IF")) {
					Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");
					if (!pattern.matcher(element).matches()) {
						elements.addElement(element);
					}
				}
			}

			String expreessionString = "f(";
			Parameters parameters = ExpressionFactory.createParameters();

			// 按照字符串长度倒序排序
			Collections.sort(elements, new Comparator<String>() {
				public int compare(String a, String b) {
					a.compareTo(b);
					if (a.length() >= b.length()) {
						return -1;
					} else {
						return 1;
					}
				}
			});
					
			for (int i = 0; i < elements.size(); i++) {
				if (i == 0) {
					expreessionString = expreessionString + elements.get(i).replaceAll("<", "less");
				} else {
					expreessionString = expreessionString + "," + elements.get(i).replaceAll("<", "less");
				}

				MathematicalElement elementValue;
				elementValue = getMKTValue(contractResourcePrice, ParameterPeriod, elements.get(i).toString());
				parameters.addParameter((String) elements.get(i).replaceAll("<", "less"), elementValue);
			}

			userexpression = userexpression.replaceAll(",-", ",0-");
			
			expreessionString = expreessionString + ")=" + userexpression.replaceAll("<", "less");
			
			Expression expression2 = ExpressionFactory.createExpression(expreessionString,
					ExpressionFactory.getCatalog(), customOperatorExpressionModel);

			MathematicalElement result = expression2.evaluate(supOperatorManager, parameters);

			return new BigDecimal(result.getRealValue());
			
		} catch (ParsingException | EvalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (ModelException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return new BigDecimal("0");

	}
	
	public BigDecimal getMarketPrice(ContractResourcePriceForcast forcast, CommodityMarketValue commodityMarketValue){
		try {
			
			ExpressionModel customOperatorExpressionModel = ExpressionModelFactory.getExpressionModel("CustomOperatorExpressionModel");
			
			if(customOperatorExpressionModel==null){
				
				customOperatorExpressionModel = ExpressionModelFactory
							.createExpressionModel("CustomOperatorExpressionModel");
				
				// create the new operator
				Operator maxOperator = OperatorFactory.createOperator("max", "$", false);
				Operator supOperator = OperatorFactory.createOperator("sup", "#", false);
				Operator plusOperator = OperatorFactory.createOperator("plus", "+", false);
				Operator minusOperator = OperatorFactory.createOperator("minus", "-", false);
				Operator divOperator = OperatorFactory.createOperator("div", "/", false);
				Operator timeOperator = OperatorFactory.createOperator("time", "*", false);
				Operator greaterOperator = OperatorFactory.createOperator("greater", ">", false);
				Operator ifOperator = OperatorFactory.createOperator("if", "^", false);
				
				// add binary operator supported by the specific expression model
				customOperatorExpressionModel.addBinaryOperator(supOperator, 1);
				customOperatorExpressionModel.addBinaryOperator(plusOperator, 2);
				customOperatorExpressionModel.addBinaryOperator(minusOperator, 2);
				customOperatorExpressionModel.addBinaryOperator(divOperator, 3);
				customOperatorExpressionModel.addBinaryOperator(timeOperator, 3);
				customOperatorExpressionModel.addBinaryOperator(maxOperator, 4);
				customOperatorExpressionModel.addBinaryOperator(greaterOperator, 5);
				customOperatorExpressionModel.addBinaryOperator(ifOperator, 6);
	
				// add standardexpression element
				customOperatorExpressionModel.addExpressionElement(new ComplexOrRealExpressionElement(), 1);
				customOperatorExpressionModel.addExpressionElement(new FunctionExpressionElement(), 2);
				customOperatorExpressionModel.addExpressionElement(new ConstantOrVariableExpressionElement(), 3);
				customOperatorExpressionModel.addExpressionElement(new ParenthesisExpressionElement(), 4);
				
				Expression expression = ExpressionFactory.createExpression("ROUND(x,y)=x#y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);

				Expression expression3 = ExpressionFactory.createExpression("MAX(x,y)=x$y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);
				
				Expression expression4 = ExpressionFactory.createExpression("IF(x,y)=x^y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);
			}

			OperatorManager supOperatorManager = OperatorManagerFactory.getOperatorManager("supOperatorManager");

			if(supOperatorManager==null){
				supOperatorManager = OperatorManagerFactory.createOperatorManager("supOperatorManager");
				supOperatorManager.addOperatorImpl(new OperatorSupRealReal());
				supOperatorManager.addOperatorImpl(new OperatorPlussRealReal());
				supOperatorManager.addOperatorImpl(new OperatorMinusRealReal());
				supOperatorManager.addOperatorImpl(new OperatorDivRealReal());
				supOperatorManager.addOperatorImpl(new OperatorTimeRealReal());
				supOperatorManager.addOperatorImpl(new OperatorMaxRealReal());
				supOperatorManager.addOperatorImpl(new OperatorGreaterRealReal());
				supOperatorManager.addOperatorImpl(new OperatorIFRealReal());
			}

			String userexpression = commodityMarketValue.getPriceFormule().replaceAll(" ", "");

			if (StringUtils.isTrimEmpty(userexpression)) {
				return new BigDecimal("0");
			}

			if (userexpression != null && userexpression.startsWith("-")) {
				userexpression = "0" + userexpression;
			}

			userexpression = userexpression.toUpperCase();

			StringTokenizer st = new StringTokenizer(userexpression, "(,)+-*/>");

			Vector<String> elements = new Vector<String>();
			while (st.hasMoreElements()) {
				String element = st.nextToken().trim();
				if (!element.equals("ROUND") && !element.equals("MAX")&& !element.equals("IF")) {
					Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");
					if (!pattern.matcher(element).matches()) {
						elements.addElement(element);
					}
				}
			}

			String expreessionString = "f(";
			Parameters parameters = ExpressionFactory.createParameters();

			// 按照字符串长度倒序排序
			Collections.sort(elements, new Comparator<String>() {
				public int compare(String a, String b) {
					a.compareTo(b);
					if (a.length() >= b.length()) {
						return -1;
					} else {
						return 1;
					}
				}
			});
			
			for (int i = 0; i < elements.size(); i++) {
				if (i == 0) {
					expreessionString = expreessionString + elements.get(i).replaceAll("<", "less");
				} else {
					expreessionString = expreessionString + "," + elements.get(i).replaceAll("<", "less");
				}

				MathematicalElement elementValue;
				elementValue = getMartetValue(forcast,elements.get(i).toString(),commodityMarketValue);
				parameters.addParameter((String) elements.get(i).replaceAll("<", "less"), elementValue);
			}

			userexpression = userexpression.replaceAll(",-", ",0-");
			
			expreessionString = expreessionString + ")=" + userexpression.replaceAll("<", "less");

			Expression expression2 = ExpressionFactory.createExpression(expreessionString,
					ExpressionFactory.getCatalog(), customOperatorExpressionModel);

			MathematicalElement result = expression2.evaluate(supOperatorManager, parameters);

			if(commodityMarketValue.getPremium()!=null)
				return new BigDecimal(result.getRealValue()).add(commodityMarketValue.getPremium());
			else
				return new BigDecimal(result.getRealValue());

		} catch (ParsingException | EvalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (ModelException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return new BigDecimal("0");
	}

	public Pair getPrice(ContractResourcePrice contractResourcePrice, String ParameterPeriod) {

		try {
	
			ExpressionModel customOperatorExpressionModel = ExpressionModelFactory.getExpressionModel("CustomOperatorExpressionModel");
			
			if(customOperatorExpressionModel==null){
				
				customOperatorExpressionModel = ExpressionModelFactory
							.createExpressionModel("CustomOperatorExpressionModel");
				
				// create the new operator
				Operator maxOperator = OperatorFactory.createOperator("max", "$", false);
				Operator supOperator = OperatorFactory.createOperator("sup", "#", false);
				Operator plusOperator = OperatorFactory.createOperator("plus", "+", false);
				Operator minusOperator = OperatorFactory.createOperator("minus", "-", false);
				Operator divOperator = OperatorFactory.createOperator("div", "/", false);
				Operator timeOperator = OperatorFactory.createOperator("time", "*", false);
				Operator greaterOperator = OperatorFactory.createOperator("greater", ">", false);
				Operator ifOperator = OperatorFactory.createOperator("if", "^", false);
				// add binary operator supported by the specific expression model
				customOperatorExpressionModel.addBinaryOperator(supOperator, 1);
				customOperatorExpressionModel.addBinaryOperator(plusOperator, 2);
				customOperatorExpressionModel.addBinaryOperator(minusOperator, 2);
				customOperatorExpressionModel.addBinaryOperator(divOperator, 3);
				customOperatorExpressionModel.addBinaryOperator(timeOperator, 3);
				customOperatorExpressionModel.addBinaryOperator(maxOperator, 4);
				customOperatorExpressionModel.addBinaryOperator(greaterOperator, 5);
				customOperatorExpressionModel.addBinaryOperator(ifOperator, 6);
	
				// add standardexpression element
				customOperatorExpressionModel.addExpressionElement(new ComplexOrRealExpressionElement(), 1);
				customOperatorExpressionModel.addExpressionElement(new FunctionExpressionElement(), 2);
				customOperatorExpressionModel.addExpressionElement(new ConstantOrVariableExpressionElement(), 3);
				customOperatorExpressionModel.addExpressionElement(new ParenthesisExpressionElement(), 4);
				
				Expression expression = ExpressionFactory.createExpression("ROUND(x,y)=x#y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);

				Expression expression3 = ExpressionFactory.createExpression("MAX(x,y)=x$y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);
				
				Expression expression4 = ExpressionFactory.createExpression("IF(x,y)=x^y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);
				
			}

			OperatorManager supOperatorManager = OperatorManagerFactory.getOperatorManager("supOperatorManager");

			if(supOperatorManager==null){
				supOperatorManager = OperatorManagerFactory.createOperatorManager("supOperatorManager");
				supOperatorManager.addOperatorImpl(new OperatorSupRealReal());
				supOperatorManager.addOperatorImpl(new OperatorPlussRealReal());
				supOperatorManager.addOperatorImpl(new OperatorMinusRealReal());
				supOperatorManager.addOperatorImpl(new OperatorDivRealReal());
				supOperatorManager.addOperatorImpl(new OperatorTimeRealReal());
				supOperatorManager.addOperatorImpl(new OperatorMaxRealReal());
				supOperatorManager.addOperatorImpl(new OperatorGreaterRealReal());
				supOperatorManager.addOperatorImpl(new OperatorIFRealReal());
			}

			String userexpression = contractResourcePrice.getComponentDetail().replaceAll(" ", "");

			if (StringUtils.isTrimEmpty(userexpression)) {
				return new Pair("",new BigDecimal("0"));
			}
			
			

			if (userexpression != null && userexpression.startsWith("-")) {
				userexpression = "0" + userexpression;
			}

			userexpression = userexpression.toUpperCase();

			StringTokenizer st = new StringTokenizer(userexpression, "(,)+-*/>");

			Vector<String> elements = new Vector<String>();
			while (st.hasMoreElements()) {
				String element = st.nextToken().trim();
				if (!element.equals("ROUND") && !element.equals("MAX")&& !element.equals("IF")) {
					Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");
					if (!pattern.matcher(element).matches()) {
						elements.addElement(element);
					}
				}
			}

			String expreessionString = "f(";
			Parameters parameters = ExpressionFactory.createParameters();
			
			// 按照字符串长度倒序排序
			Collections.sort(elements, new Comparator<String>() {
				public int compare(String a, String b) {
					a.compareTo(b);
					if (a.length() >= b.length()) {
						return -1;
					} else {
						return 1;
					}
				}
			});

			String calculateExpreession = contractResourcePrice.getComponentDetail().replaceAll(" ", "").toUpperCase();
			
			for (int i = 0; i < elements.size(); i++) {
				if (i == 0) {
					expreessionString = expreessionString + elements.get(i).replaceAll("<", "less");
				} else {
					expreessionString = expreessionString + "," + elements.get(i).replaceAll("<", "less");
				}

				BigDecimal elementCostValue = getCostPriceDetailValue(contractResourcePrice,
						elements.get(i).toString());
				MathematicalElement elementValue;
				if (elementCostValue != null) {
					elementValue = NumberFactory.createReal(elementCostValue.doubleValue());
				} else {
					elementValue = getValue(contractResourcePrice, ParameterPeriod, elements.get(i).toString());
				}
				parameters.addParameter((String) elements.get(i).replaceAll("<", "less"), elementValue);
				calculateExpreession = calculateExpreession.replace(elements.get(i).toString(), elementValue.toString());
			}

//			System.out.println("calculateExpreession"+calculateExpreession);
			userexpression = userexpression.replaceAll(",-", ",0-");
			
			expreessionString = expreessionString + ")=" + userexpression.replaceAll("<", "less");

			Expression expression2 = ExpressionFactory.createExpression(expreessionString,
					ExpressionFactory.getCatalog(), customOperatorExpressionModel);

			MathematicalElement result = expression2.evaluate(supOperatorManager, parameters);

			//消除浮点计算8位以后不准的问题
			return new Pair(calculateExpreession,new BigDecimal(result.getRealValue()).setScale(8, BigDecimal.ROUND_HALF_UP));

		} catch (ParsingException | EvalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (ModelException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return new Pair("",new BigDecimal("0"));

	}

	public BigDecimal getCurrentPrice(ContractResourcePrice contractResourcePrice, String ParameterPeriod) {

		try {
	
			ExpressionModel customOperatorExpressionModel = ExpressionModelFactory.getExpressionModel("CustomOperatorExpressionModel");
			
			if(customOperatorExpressionModel==null){
				
				customOperatorExpressionModel = ExpressionModelFactory
							.createExpressionModel("CustomOperatorExpressionModel");
				
				// create the new operator
				Operator maxOperator = OperatorFactory.createOperator("max", "$", false);
				Operator supOperator = OperatorFactory.createOperator("sup", "#", false);
				Operator plusOperator = OperatorFactory.createOperator("plus", "+", false);
				Operator minusOperator = OperatorFactory.createOperator("minus", "-", false);
				Operator divOperator = OperatorFactory.createOperator("div", "/", false);
				Operator timeOperator = OperatorFactory.createOperator("time", "*", false);
				Operator greaterOperator = OperatorFactory.createOperator("greater", ">", false);
				Operator ifOperator = OperatorFactory.createOperator("if", "^", false);
				// add binary operator supported by the specific expression model
				customOperatorExpressionModel.addBinaryOperator(supOperator, 1);
				customOperatorExpressionModel.addBinaryOperator(plusOperator, 2);
				customOperatorExpressionModel.addBinaryOperator(minusOperator, 2);
				customOperatorExpressionModel.addBinaryOperator(divOperator, 3);
				customOperatorExpressionModel.addBinaryOperator(timeOperator, 3);
				customOperatorExpressionModel.addBinaryOperator(maxOperator, 4);
				customOperatorExpressionModel.addBinaryOperator(greaterOperator, 5);
				customOperatorExpressionModel.addBinaryOperator(ifOperator, 6);
	
				// add standardexpression element
				customOperatorExpressionModel.addExpressionElement(new ComplexOrRealExpressionElement(), 1);
				customOperatorExpressionModel.addExpressionElement(new FunctionExpressionElement(), 2);
				customOperatorExpressionModel.addExpressionElement(new ConstantOrVariableExpressionElement(), 3);
				customOperatorExpressionModel.addExpressionElement(new ParenthesisExpressionElement(), 4);
				
				Expression expression = ExpressionFactory.createExpression("ROUND(x,y)=x#y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);

				Expression expression3 = ExpressionFactory.createExpression("MAX(x,y)=x$y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);
				
				Expression expression4 = ExpressionFactory.createExpression("IF(x,y)=x^y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);
				
			}

			OperatorManager supOperatorManager = OperatorManagerFactory.getOperatorManager("supOperatorManager");

			if(supOperatorManager==null){
				supOperatorManager = OperatorManagerFactory.createOperatorManager("supOperatorManager");
				supOperatorManager.addOperatorImpl(new OperatorSupRealReal());
				supOperatorManager.addOperatorImpl(new OperatorPlussRealReal());
				supOperatorManager.addOperatorImpl(new OperatorMinusRealReal());
				supOperatorManager.addOperatorImpl(new OperatorDivRealReal());
				supOperatorManager.addOperatorImpl(new OperatorTimeRealReal());
				supOperatorManager.addOperatorImpl(new OperatorMaxRealReal());
				supOperatorManager.addOperatorImpl(new OperatorGreaterRealReal());
				supOperatorManager.addOperatorImpl(new OperatorIFRealReal());
			}

			String userexpression = contractResourcePrice.getComponentDetail().replaceAll(" ", "");

			if (StringUtils.isTrimEmpty(userexpression)) {
				return new BigDecimal("0");
			}

			if (userexpression != null && userexpression.startsWith("-")) {
				userexpression = "0" + userexpression;
			}

			userexpression = userexpression.toUpperCase();

			StringTokenizer st = new StringTokenizer(userexpression, "(,)+-*/>");

			Vector<String> elements = new Vector<String>();
			while (st.hasMoreElements()) {
				String element = st.nextToken().trim();
				if (!element.equals("ROUND") && !element.equals("MAX")&& !element.equals("IF")) {
					Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");
					if (!pattern.matcher(element).matches()) {
						elements.addElement(element);
					}
				}
			}

			String expreessionString = "f(";
			Parameters parameters = ExpressionFactory.createParameters();
			
			// 按照字符串长度倒序排序
			Collections.sort(elements, new Comparator<String>() {
				public int compare(String a, String b) {
					a.compareTo(b);
					if (a.length() >= b.length()) {
						return -1;
					} else {
						return 1;
					}
				}
			});
			
			for (int i = 0; i < elements.size(); i++) {
				if (i == 0) {
					expreessionString = expreessionString + elements.get(i).replaceAll("<", "less");
				} else {
					expreessionString = expreessionString + "," + elements.get(i).replaceAll("<", "less");
				}

				MathematicalElement elementValue = getCurrentValue(contractResourcePrice, ParameterPeriod, elements.get(i).toString());
				
				parameters.addParameter((String) elements.get(i).replaceAll("<", "less"), elementValue);
			}

			userexpression = userexpression.replaceAll(",-", ",0-");
			
			expreessionString = expreessionString + ")=" + userexpression.replaceAll("<", "less");

			Expression expression2 = ExpressionFactory.createExpression(expreessionString,
					ExpressionFactory.getCatalog(), customOperatorExpressionModel);

			MathematicalElement result = expression2.evaluate(supOperatorManager, parameters);

			//消除浮点计算8位以后不准的问题
			return new BigDecimal(result.getRealValue()).setScale(8, BigDecimal.ROUND_HALF_UP);

		} catch (ParsingException | EvalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (ModelException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return new BigDecimal("0");

	}
	
	public BigDecimal getMonthPrice(ContractResourcePrice contractResourcePrice, String ParameterPeriod, Date date) {

		try {
	
			ExpressionModel customOperatorExpressionModel = ExpressionModelFactory.getExpressionModel("CustomOperatorExpressionModel");
			
			if(customOperatorExpressionModel==null){
				
				customOperatorExpressionModel = ExpressionModelFactory
							.createExpressionModel("CustomOperatorExpressionModel");
				
				// create the new operator
				Operator maxOperator = OperatorFactory.createOperator("max", "$", false);
				Operator supOperator = OperatorFactory.createOperator("sup", "#", false);
				Operator plusOperator = OperatorFactory.createOperator("plus", "+", false);
				Operator minusOperator = OperatorFactory.createOperator("minus", "-", false);
				Operator divOperator = OperatorFactory.createOperator("div", "/", false);
				Operator timeOperator = OperatorFactory.createOperator("time", "*", false);
				Operator greaterOperator = OperatorFactory.createOperator("greater", ">", false);
				Operator ifOperator = OperatorFactory.createOperator("if", "^", false);
				// add binary operator supported by the specific expression model
				customOperatorExpressionModel.addBinaryOperator(supOperator, 1);
				customOperatorExpressionModel.addBinaryOperator(plusOperator, 2);
				customOperatorExpressionModel.addBinaryOperator(minusOperator, 2);
				customOperatorExpressionModel.addBinaryOperator(divOperator, 3);
				customOperatorExpressionModel.addBinaryOperator(timeOperator, 3);
				customOperatorExpressionModel.addBinaryOperator(maxOperator, 4);
				customOperatorExpressionModel.addBinaryOperator(greaterOperator, 5);
				customOperatorExpressionModel.addBinaryOperator(ifOperator, 6);
	
				// add standardexpression element
				customOperatorExpressionModel.addExpressionElement(new ComplexOrRealExpressionElement(), 1);
				customOperatorExpressionModel.addExpressionElement(new FunctionExpressionElement(), 2);
				customOperatorExpressionModel.addExpressionElement(new ConstantOrVariableExpressionElement(), 3);
				customOperatorExpressionModel.addExpressionElement(new ParenthesisExpressionElement(), 4);
				
				Expression expression = ExpressionFactory.createExpression("ROUND(x,y)=x#y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);

				Expression expression3 = ExpressionFactory.createExpression("MAX(x,y)=x$y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);
				
				Expression expression4 = ExpressionFactory.createExpression("IF(x,y)=x^y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);
				
			}

			OperatorManager supOperatorManager = OperatorManagerFactory.getOperatorManager("supOperatorManager");

			if(supOperatorManager==null){
				supOperatorManager = OperatorManagerFactory.createOperatorManager("supOperatorManager");
				supOperatorManager.addOperatorImpl(new OperatorSupRealReal());
				supOperatorManager.addOperatorImpl(new OperatorPlussRealReal());
				supOperatorManager.addOperatorImpl(new OperatorMinusRealReal());
				supOperatorManager.addOperatorImpl(new OperatorDivRealReal());
				supOperatorManager.addOperatorImpl(new OperatorTimeRealReal());
				supOperatorManager.addOperatorImpl(new OperatorMaxRealReal());
				supOperatorManager.addOperatorImpl(new OperatorGreaterRealReal());
				supOperatorManager.addOperatorImpl(new OperatorIFRealReal());
			}

			String userexpression = contractResourcePrice.getComponentDetail().replaceAll(" ", "");

			if (StringUtils.isTrimEmpty(userexpression)) {
				return new BigDecimal("0");
			}

			if (userexpression != null && userexpression.startsWith("-")) {
				userexpression = "0" + userexpression;
			}

			userexpression = userexpression.toUpperCase();

			StringTokenizer st = new StringTokenizer(userexpression, "(,)+-*/>");

			Vector<String> elements = new Vector<String>();
			while (st.hasMoreElements()) {
				String element = st.nextToken().trim();
				if (!element.equals("ROUND") && !element.equals("MAX")&& !element.equals("IF")) {
					Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");
					if (!pattern.matcher(element).matches()) {
						elements.addElement(element);
					}
				}
			}

			String expreessionString = "f(";
			Parameters parameters = ExpressionFactory.createParameters();
			
			// 按照字符串长度倒序排序
			Collections.sort(elements, new Comparator<String>() {
				public int compare(String a, String b) {
					a.compareTo(b);
					if (a.length() >= b.length()) {
						return -1;
					} else {
						return 1;
					}
				}
			});
			
			for (int i = 0; i < elements.size(); i++) {
				if (i == 0) {
					expreessionString = expreessionString + elements.get(i).replaceAll("<", "less");
				} else {
					expreessionString = expreessionString + "," + elements.get(i).replaceAll("<", "less");
				}

				MathematicalElement elementValue = getMonthValue(contractResourcePrice, ParameterPeriod, elements.get(i).toString(),date);
				
				parameters.addParameter((String) elements.get(i).replaceAll("<", "less"), elementValue);
			}

			userexpression = userexpression.replaceAll(",-", ",0-");
			
			expreessionString = expreessionString + ")=" + userexpression.replaceAll("<", "less");

			Expression expression2 = ExpressionFactory.createExpression(expreessionString,
					ExpressionFactory.getCatalog(), customOperatorExpressionModel);

			MathematicalElement result = expression2.evaluate(supOperatorManager, parameters);

			//消除浮点计算8位以后不准的问题
			return new BigDecimal(result.getRealValue()).setScale(8, BigDecimal.ROUND_HALF_UP);

		} catch (ParsingException | EvalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (ModelException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return new BigDecimal("0");

	}
	
	public Pair getEstProPrice(ContractResourcePrice contractResourcePrice, String ParameterPeriod) {

		try {
	
			ExpressionModel customOperatorExpressionModel = ExpressionModelFactory.getExpressionModel("CustomOperatorExpressionModel");
			
			if(customOperatorExpressionModel==null){
				
				customOperatorExpressionModel = ExpressionModelFactory
							.createExpressionModel("CustomOperatorExpressionModel");
				
				// create the new operator
				Operator maxOperator = OperatorFactory.createOperator("max", "$", false);
				Operator supOperator = OperatorFactory.createOperator("sup", "#", false);
				Operator plusOperator = OperatorFactory.createOperator("plus", "+", false);
				Operator minusOperator = OperatorFactory.createOperator("minus", "-", false);
				Operator divOperator = OperatorFactory.createOperator("div", "/", false);
				Operator timeOperator = OperatorFactory.createOperator("time", "*", false);
				Operator greaterOperator = OperatorFactory.createOperator("greater", ">", false);
				Operator ifOperator = OperatorFactory.createOperator("if", "^", false);
				// add binary operator supported by the specific expression model
				customOperatorExpressionModel.addBinaryOperator(supOperator, 1);
				customOperatorExpressionModel.addBinaryOperator(plusOperator, 2);
				customOperatorExpressionModel.addBinaryOperator(minusOperator, 2);
				customOperatorExpressionModel.addBinaryOperator(divOperator, 3);
				customOperatorExpressionModel.addBinaryOperator(timeOperator, 3);
				customOperatorExpressionModel.addBinaryOperator(maxOperator, 4);
				customOperatorExpressionModel.addBinaryOperator(greaterOperator, 5);
				customOperatorExpressionModel.addBinaryOperator(ifOperator, 6);
	
				// add standardexpression element
				customOperatorExpressionModel.addExpressionElement(new ComplexOrRealExpressionElement(), 1);
				customOperatorExpressionModel.addExpressionElement(new FunctionExpressionElement(), 2);
				customOperatorExpressionModel.addExpressionElement(new ConstantOrVariableExpressionElement(), 3);
				customOperatorExpressionModel.addExpressionElement(new ParenthesisExpressionElement(), 4);
				
				Expression expression = ExpressionFactory.createExpression("ROUND(x,y)=x#y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);

				Expression expression3 = ExpressionFactory.createExpression("MAX(x,y)=x$y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);
				
				Expression expression4 = ExpressionFactory.createExpression("IF(x,y)=x^y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);
				
			}

			OperatorManager supOperatorManager = OperatorManagerFactory.getOperatorManager("supOperatorManager");

			if(supOperatorManager==null){
				supOperatorManager = OperatorManagerFactory.createOperatorManager("supOperatorManager");
				supOperatorManager.addOperatorImpl(new OperatorSupRealReal());
				supOperatorManager.addOperatorImpl(new OperatorPlussRealReal());
				supOperatorManager.addOperatorImpl(new OperatorMinusRealReal());
				supOperatorManager.addOperatorImpl(new OperatorDivRealReal());
				supOperatorManager.addOperatorImpl(new OperatorTimeRealReal());
				supOperatorManager.addOperatorImpl(new OperatorMaxRealReal());
				supOperatorManager.addOperatorImpl(new OperatorGreaterRealReal());
				supOperatorManager.addOperatorImpl(new OperatorIFRealReal());
			}

			String userexpression = contractResourcePrice.getComponentDetail().replaceAll(" ", "");

			if (StringUtils.isTrimEmpty(userexpression)) {
				return new Pair("",new BigDecimal("0"));
			}
			
			
			if (userexpression != null && userexpression.startsWith("-")) {
				userexpression = "0" + userexpression;
			}

			userexpression = userexpression.toUpperCase();

			StringTokenizer st = new StringTokenizer(userexpression, "(,)+-*/>");

			Vector<String> elements = new Vector<String>();
			while (st.hasMoreElements()) {
				String element = st.nextToken().trim();
				if (!element.equals("ROUND") && !element.equals("MAX")&& !element.equals("IF")) {
					Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");
					if (!pattern.matcher(element).matches()) {
						elements.addElement(element);
					}
				}
			}

			String expreessionString = "f(";
			Parameters parameters = ExpressionFactory.createParameters();
			
			// 按照字符串长度倒序排序
			Collections.sort(elements, new Comparator<String>() {
				public int compare(String a, String b) {
					a.compareTo(b);
					if (a.length() >= b.length()) {
						return -1;
					} else {
						return 1;
					}
				}
			});

			String calculateExpreession = contractResourcePrice.getComponentDetail().replaceAll(" ", "").toUpperCase();
			
			for (int i = 0; i < elements.size(); i++) {
				if (i == 0) {
					expreessionString = expreessionString + elements.get(i).replaceAll("<", "less");
				} else {
					expreessionString = expreessionString + "," + elements.get(i).replaceAll("<", "less");
				}

				MathematicalElement elementValue;
				elementValue = getValue(contractResourcePrice, ParameterPeriod, elements.get(i).toString());
				
				parameters.addParameter((String) elements.get(i).replaceAll("<", "less"), elementValue);
				calculateExpreession = calculateExpreession.replace(elements.get(i).toString(), elementValue.toString());
			}

//			System.out.println("calculateExpreession"+calculateExpreession);
			userexpression = userexpression.replaceAll(",-", ",0-");
			
			expreessionString = expreessionString + ")=" + userexpression.replaceAll("<", "less");

			Expression expression2 = ExpressionFactory.createExpression(expreessionString,
					ExpressionFactory.getCatalog(), customOperatorExpressionModel);

			MathematicalElement result = expression2.evaluate(supOperatorManager, parameters);

			//消除浮点计算8位以后不准的问题
			return new Pair(calculateExpreession,new BigDecimal(result.getRealValue()).setScale(8, BigDecimal.ROUND_HALF_UP));

		} catch (ParsingException | EvalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (ModelException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return new Pair("",new BigDecimal("0"));

	}
	
	public Pair getMktPrice(ContractResourcePrice contractResourcePrice, String ParameterPeriod) {

		try {
	
			ExpressionModel customOperatorExpressionModel = ExpressionModelFactory.getExpressionModel("CustomOperatorExpressionModel");
			
			if(customOperatorExpressionModel==null){
				
				customOperatorExpressionModel = ExpressionModelFactory
							.createExpressionModel("CustomOperatorExpressionModel");
				
				// create the new operator
				Operator maxOperator = OperatorFactory.createOperator("max", "$", false);
				Operator supOperator = OperatorFactory.createOperator("sup", "#", false);
				Operator plusOperator = OperatorFactory.createOperator("plus", "+", false);
				Operator minusOperator = OperatorFactory.createOperator("minus", "-", false);
				Operator divOperator = OperatorFactory.createOperator("div", "/", false);
				Operator timeOperator = OperatorFactory.createOperator("time", "*", false);
				Operator greaterOperator = OperatorFactory.createOperator("greater", ">", false);
				Operator ifOperator = OperatorFactory.createOperator("if", "^", false);
				// add binary operator supported by the specific expression model
				customOperatorExpressionModel.addBinaryOperator(supOperator, 1);
				customOperatorExpressionModel.addBinaryOperator(plusOperator, 2);
				customOperatorExpressionModel.addBinaryOperator(minusOperator, 2);
				customOperatorExpressionModel.addBinaryOperator(divOperator, 3);
				customOperatorExpressionModel.addBinaryOperator(timeOperator, 3);
				customOperatorExpressionModel.addBinaryOperator(maxOperator, 4);
				customOperatorExpressionModel.addBinaryOperator(greaterOperator, 5);
				customOperatorExpressionModel.addBinaryOperator(ifOperator, 6);
	
				// add standardexpression element
				customOperatorExpressionModel.addExpressionElement(new ComplexOrRealExpressionElement(), 1);
				customOperatorExpressionModel.addExpressionElement(new FunctionExpressionElement(), 2);
				customOperatorExpressionModel.addExpressionElement(new ConstantOrVariableExpressionElement(), 3);
				customOperatorExpressionModel.addExpressionElement(new ParenthesisExpressionElement(), 4);
				
				Expression expression = ExpressionFactory.createExpression("ROUND(x,y)=x#y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);

				Expression expression3 = ExpressionFactory.createExpression("MAX(x,y)=x$y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);
				
				Expression expression4 = ExpressionFactory.createExpression("IF(x,y)=x^y", ExpressionFactory.getCatalog(),customOperatorExpressionModel);
				
			}

			OperatorManager supOperatorManager = OperatorManagerFactory.getOperatorManager("supOperatorManager");

			if(supOperatorManager==null){
				supOperatorManager = OperatorManagerFactory.createOperatorManager("supOperatorManager");
				supOperatorManager.addOperatorImpl(new OperatorSupRealReal());
				supOperatorManager.addOperatorImpl(new OperatorPlussRealReal());
				supOperatorManager.addOperatorImpl(new OperatorMinusRealReal());
				supOperatorManager.addOperatorImpl(new OperatorDivRealReal());
				supOperatorManager.addOperatorImpl(new OperatorTimeRealReal());
				supOperatorManager.addOperatorImpl(new OperatorMaxRealReal());
				supOperatorManager.addOperatorImpl(new OperatorGreaterRealReal());
				supOperatorManager.addOperatorImpl(new OperatorIFRealReal());
			}

			String userexpression = contractResourcePrice.getComponentDetail().replaceAll(" ", "");

			if (StringUtils.isTrimEmpty(userexpression)) {
				return new Pair("",new BigDecimal("0"));
			}
			
			
			if (userexpression != null && userexpression.startsWith("-")) {
				userexpression = "0" + userexpression;
			}

			userexpression = userexpression.toUpperCase();

			StringTokenizer st = new StringTokenizer(userexpression, "(,)+-*/>");

			Vector<String> elements = new Vector<String>();
			while (st.hasMoreElements()) {
				String element = st.nextToken().trim();
				if (!element.equals("ROUND") && !element.equals("MAX")&& !element.equals("IF")) {
					Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");
					if (!pattern.matcher(element).matches()) {
						elements.addElement(element);
					}
				}
			}

			String expreessionString = "f(";
			Parameters parameters = ExpressionFactory.createParameters();
			
			// 按照字符串长度倒序排序
			Collections.sort(elements, new Comparator<String>() {
				public int compare(String a, String b) {
					a.compareTo(b);
					if (a.length() >= b.length()) {
						return -1;
					} else {
						return 1;
					}
				}
			});

			String calculateExpreession = contractResourcePrice.getComponentDetail().replaceAll(" ", "").toUpperCase();
			
			for (int i = 0; i < elements.size(); i++) {
				if (i == 0) {
					expreessionString = expreessionString + elements.get(i).replaceAll("<", "less");
				} else {
					expreessionString = expreessionString + "," + elements.get(i).replaceAll("<", "less");
				}

				BigDecimal elementCostValue = getCostPriceDetailValue(contractResourcePrice,
						elements.get(i).toString());
				MathematicalElement elementValue;
				if (elementCostValue != null) {
					elementValue = NumberFactory.createReal(elementCostValue.doubleValue());
				} else {
					elementValue = getMKTValue(contractResourcePrice, ParameterPeriod, elements.get(i).toString());
				}
				parameters.addParameter((String) elements.get(i).replaceAll("<", "less"), elementValue);
				calculateExpreession = calculateExpreession.replace(elements.get(i).toString(), elementValue.toString());
			}

//			System.out.println("calculateExpreession"+calculateExpreession);
			userexpression = userexpression.replaceAll(",-", ",0-");
			
			expreessionString = expreessionString + ")=" + userexpression.replaceAll("<", "less");

			Expression expression2 = ExpressionFactory.createExpression(expreessionString,
					ExpressionFactory.getCatalog(), customOperatorExpressionModel);

			MathematicalElement result = expression2.evaluate(supOperatorManager, parameters);

			//消除浮点计算8位以后不准的问题
			return new Pair(calculateExpreession,new BigDecimal(result.getRealValue()).setScale(8, BigDecimal.ROUND_HALF_UP));

		} catch (ParsingException | EvalException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (ModelException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return new Pair("",new BigDecimal("0"));

	}
	
	public BigDecimal getCostPriceDetailValue(ContractResourcePrice contractResourcePrice, String indexName) {

		PriceIndex priceIndex = priceComponentRepository.findByCode(indexName);

		ContractCostPriceDetail costPriceDetailValue = contractCostPriceDetailRepository
				.findByResourcePriceAndPriceIndex(contractResourcePrice, priceIndex);

		if (costPriceDetailValue == null || costPriceDetailValue.getPriceIndexValue().compareTo(new BigDecimal("0"))==0)
			return null;
		return costPriceDetailValue.getPriceIndexValue();
	}

	public MathematicalElement getMartetValue(ContractResourcePriceForcast forcast, String indexName,CommodityMarketValue commodityMarketValue){
		BigDecimal value = new BigDecimal("0");
		
		if(indexName.equalsIgnoreCase("Discount")){
			if(commodityMarketValue.getDiscount()!=null){
				return NumberFactory.createReal(commodityMarketValue.getDiscount().doubleValue());
			}else{
				return NumberFactory.createReal(value.doubleValue());
			}
		}
		
		if(indexName.equalsIgnoreCase("LPDiscount")){
			if(commodityMarketValue.getLpDiscount()!=null){
				return NumberFactory.createReal(commodityMarketValue.getLpDiscount().doubleValue());
			}else{
				return NumberFactory.createReal(value.doubleValue());
			}
		}
		
		PriceIndex priceIndex = priceComponentRepository.findByCode(indexName);
		if (priceIndex == null) {
			MathematicalElement me = NumberFactory.createReal(value.doubleValue());
			return me;
		}
		
		
		if (priceIndex.getComponentType().getId() == 15 || priceIndex.getComponentType().getId() == 256 ) {
				List<ResourceComponent> resourceComponentlist = resourceComponentRepository
						.findByContractresourceAndComponentValueStageAndPriceComponent(
								forcast.getContractresource(), "Contract Value", priceIndex);
				if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
					value = resourceComponentlist.get(0).getValue();
				}
		} else if (priceIndex.getComponentType().getId() == 14) {
			Date startDay;
			Date endDay;
			if(commodityMarketValue.getMainQP().startsWith("NOR")){				
				if (forcast.getNorDate() == null) {
					MathematicalElement me = NumberFactory.createReal(value.doubleValue());
					return me;
				}
				GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
				gcLast.setTime(forcast.getNorDate());
				gcLast.add(Calendar.MONTH, 0);
				gcLast.set(Calendar.DAY_OF_MONTH, 1);
				startDay = gcLast.getTime();
				gcLast.add(Calendar.MONTH, 1);
				gcLast.add(Calendar.DATE, -1);
				endDay = gcLast.getTime();
			}else{
				Date loadDate = null;
				
				List<Ladingbill> bl = blResourceMappingService.findBLByResource(forcast.getContractresource());
				if (bl.size() > 0) {
					loadDate = bl.get(0).getIssueDate();
				} else if (forcast.getContractresource().getLaycanEndDate() != null) {
					loadDate = forcast.getContractresource().getLaycanEndDate();
				} else if (forcast.getContractresource().getLatestShipmentDate() != null) {
					loadDate = forcast.getContractresource().getLatestShipmentDate();
				}
				
				if(loadDate!=null){
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(forcast.getNorDate());
					gcLast.add(Calendar.MONTH, 2);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
				}else{
					return NumberFactory.createReal(value.doubleValue());
				}
			}
		
			value = marketFutureElementRepository.findByElementAndPeriod(priceIndex, startDay, endDay);
			if (value == null) {
				value = new BigDecimal(0);
			}
			value = value.setScale(2, BigDecimal.ROUND_HALF_UP);
		}

		MathematicalElement me = NumberFactory.createReal(value.doubleValue());
		return me;
	}
	
	public MathematicalElement getValue(ContractResourcePrice contractResourcePrice, String ParameterPeriod,
			String indexName) {
		BigDecimal value = new BigDecimal("0");

		PriceIndex priceIndex = priceComponentRepository.findByCode(indexName);
		if (priceIndex == null) {
			MathematicalElement me = NumberFactory.createReal(value.doubleValue());
			return me;
		}
		if (priceIndex.getComponentType().getId() == 13 || priceIndex.getComponentType().getId() == 15 || priceIndex.getComponentType().getId() == 256 ) {
			// 装港水分需要特殊计算
			if (priceIndex.getComponentCode().equalsIgnoreCase(StringConstants.LP_MOISTURE)) {
				PriceIndex priceWaterIndex = new PriceIndex();
				priceWaterIndex.setId(ItemConstants.PRICE_INDEX_Moisture);
				if (ParameterPeriod.equalsIgnoreCase(StringConstants.CONTRACT_CREATE)) {
					List<ResourceComponent> resourceComponentlist = resourceComponentRepository
							.findByContractresourceAndComponentValueStageAndPriceComponent(
									contractResourcePrice.getContractResource(), ParameterPeriod, priceWaterIndex);
					if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
						value = resourceComponentlist.get(0).getValue();
					}
				} else {
					List<ResourceComponent> resourceComponentlist = resourceComponentRepository
							.findByContractresourceAndComponentValueStageAndPriceComponent(
									contractResourcePrice.getContractResource(), ParameterPeriod, priceWaterIndex);
					if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
						List<ResourceComponent> LPMComponentlists = resourceComponentRepository
								.findByContractresourceAndEventAndBlAndDisportDeclarationAndPriceComponent(
										contractResourcePrice.getContractResource(), null,
										resourceComponentlist.get(0).getBl(), null, priceWaterIndex);
						if (LPMComponentlists != null && LPMComponentlists.size() > 0){
							value = LPMComponentlists.get(0).getValue();
						}else{
							Ladingbill bl = resourceComponentlist.get(0).getBl();
							BLMapping blmapping = blMappingService.findByChildBL(bl);
							if(blmapping!=null){
								LPMComponentlists = resourceComponentRepository
										.findByContractresourceAndEventAndBlAndDisportDeclarationAndPriceComponent(
												contractResourcePrice.getContractResource(), null,blmapping.getParentBL(), null, priceWaterIndex);
								if (LPMComponentlists != null && LPMComponentlists.size() > 0)
									value = LPMComponentlists.get(0).getValue();
							}
						}
					}
				}
			} else {
				List<ResourceComponent> resourceComponentlist = resourceComponentRepository
						.findByContractresourceAndComponentValueStageAndPriceComponent(
								contractResourcePrice.getContractResource(), ParameterPeriod, priceIndex);
				if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
					value = resourceComponentlist.get(0).getValue();
				}
			}
		} else if (priceIndex.getComponentType().getId() == 14) {
			Date startDay = new Date();
			Date endDay = new Date();
			Integer precisionValue = 0;
			ResourcePriceQp resourcePriceQp = resourcePriceQPRepository
					.findByContractResourcePriceAndPriceIndexName(contractResourcePrice, priceIndex.getComponentCode());
			if (resourcePriceQp == null) {
				resourcePriceQp = getResourcePriceQp(contractResourcePrice, priceIndex.getComponentCode());
				if (resourcePriceQp == null) {
					MathematicalElement me = NumberFactory.createReal(value.doubleValue());
					return me;
				}
			}
			Date eventDate = getEventDate(resourcePriceQp);
			if (resourcePriceQp != null) {
				if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_Month) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 0);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
					value = marketElementSvc.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus1) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 1);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
					value = marketElementSvc.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus2) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 2);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
					value = marketElementSvc.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus3) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 3);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
					value = marketElementSvc.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus4) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 4);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
					value = marketElementSvc.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Index) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					if(resourcePriceQp.getDayBefore()==null){
						resourcePriceQp.setDayBefore(0);
					}
					if(resourcePriceQp.getDayAfter()==null){
						resourcePriceQp.setDayAfter(0);
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + 1);

					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
					List<MarketElement> elementLists = new Vector();
					elementLists.addAll(marketElementRepository.findByElementAndBeforeIndex(priceIndex.getId(),
							sdf.format(eventDate), resourcePriceQp.getDayBefore()));
					elementLists.add(marketElementRepository.findByDateAndAlement(sdf.format(eventDate), priceIndex));
					elementLists.addAll(marketElementRepository.findByElementAndAfterIndex(priceIndex.getId(),
							sdf.format(gcLast.getTime()), resourcePriceQp.getDayAfter()));

					BigDecimal totalValue = new BigDecimal(0);
					for (MarketElement element : elementLists) {
						if(element!=null&&element.getValue()!=null)
							totalValue = totalValue.add(element.getValue());
					}
					if (elementLists.size() > 0) {
						value = totalValue.divide(new BigDecimal(elementLists.size()),
								resourcePriceQp.getPrecisionValue(), BigDecimal.ROUND_HALF_UP);
					}
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Index) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + 1);

					List<MarketElement> elementLists = new Vector();
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
					elementLists.addAll(marketElementRepository.findByElementAndBeforeIndex(priceIndex.getId(),
							sdf.format(eventDate), resourcePriceQp.getDayBefore()));
					elementLists.addAll(marketElementRepository.findByElementAndAfterIndex(priceIndex.getId(),
							sdf.format(gcLast.getTime()), resourcePriceQp.getDayAfter()));

					BigDecimal totalValue = new BigDecimal(0);
					for (MarketElement element : elementLists) {
						if(element!=null&element.getValue()!=null)
							totalValue = totalValue.add(element.getValue());
					}
					if (elementLists.size() > 0) {
						value = totalValue.divide(new BigDecimal(elementLists.size()),
								resourcePriceQp.getPrecisionValue(), BigDecimal.ROUND_HALF_UP);
					}
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Period) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore());
					startDay = gcLast.getTime();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + resourcePriceQp.getDayAfter());
					endDay = gcLast.getTime();
					value = marketElementSvc.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Date_Range) {
					if (resourcePriceQp.getStartDay() != null)
						startDay = resourcePriceQp.getStartDay();
					if (resourcePriceQp.getEndDay() != null)
						endDay = resourcePriceQp.getEndDay();
					value = marketElementSvc.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Period) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore());
					startDay = gcLast.getTime();
					endDay = eventDate;
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore());
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + 1);
					Date startDay2 = gcLast.getTime();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + resourcePriceQp.getDayAfter());
					endDay = gcLast.getTime();

					value = marketElementSvc.findValueByElementAndUnContinuePeriod(priceIndex, startDay, endDay,
							eventDate, startDay2);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
					eventDate = resourcePriceQp.getContractResourcePrice().getContractResource().getLaycanStartDate();
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore() + 1);

					List<MarketElement> elementLists = new Vector();
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
					elementLists.addAll(marketElementRepository.findByElementAndBeforeIndex(priceIndex.getId(),
							sdf.format(gcLast.getTime()), 1));

					BigDecimal totalValue = new BigDecimal(0);
					for (MarketElement element : elementLists) {
						if(element!=null&element.getValue()!=null)
							totalValue = totalValue.add(element.getValue());
					}
					if (elementLists.size() > 0) {
						value = totalValue.divide(new BigDecimal(elementLists.size()),
								resourcePriceQp.getPrecisionValue(), BigDecimal.ROUND_HALF_UP);
					}
				}
				precisionValue = resourcePriceQp.getPrecisionValue();
			}
			if (value == null) {
				value = new BigDecimal(0);
			}
			value = value.setScale(precisionValue, BigDecimal.ROUND_HALF_UP);

		}

		if (value == null) {
			value = new BigDecimal("0");
		}
		MathematicalElement me = NumberFactory.createReal(value.doubleValue());
		return me;

	}
	
	public MathematicalElement getMonthValue(ContractResourcePrice contractResourcePrice, String ParameterPeriod,
			String indexName,Date date) {
		BigDecimal value = new BigDecimal("0");

		PriceIndex priceIndex = priceComponentRepository.findByCode(indexName);
		if (priceIndex == null) {
			MathematicalElement me = NumberFactory.createReal(value.doubleValue());
			return me;
		}
		if (priceIndex.getComponentType().getId() == 15 || priceIndex.getComponentType().getId() == 256 ) {
			// 装港水分需要特殊计算
			if (priceIndex.getComponentCode().equalsIgnoreCase(StringConstants.LP_MOISTURE)) {
				PriceIndex priceWaterIndex = new PriceIndex();
				priceWaterIndex.setId(ItemConstants.PRICE_INDEX_Moisture);
				if (ParameterPeriod.equalsIgnoreCase(StringConstants.CONTRACT_CREATE)) {
					List<ResourceComponent> resourceComponentlist = resourceComponentRepository
							.findByContractresourceAndComponentValueStageAndPriceComponent(
									contractResourcePrice.getContractResource(), ParameterPeriod, priceWaterIndex);
					if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
						value = resourceComponentlist.get(0).getValue();
					}
				} else {
					List<ResourceComponent> resourceComponentlist = resourceComponentRepository
							.findByContractresourceAndComponentValueStageAndPriceComponent(
									contractResourcePrice.getContractResource(), ParameterPeriod, priceWaterIndex);
					if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
						List<ResourceComponent> LPMComponentlists = resourceComponentRepository
								.findByContractresourceAndEventAndBlAndDisportDeclarationAndPriceComponent(
										contractResourcePrice.getContractResource(), null,
										resourceComponentlist.get(0).getBl(), null, priceWaterIndex);
						if (LPMComponentlists != null && LPMComponentlists.size() > 0){
							value = LPMComponentlists.get(0).getValue();
						}else{
							Ladingbill bl = resourceComponentlist.get(0).getBl();
							BLMapping blmapping = blMappingService.findByChildBL(bl);
							if(blmapping!=null){
								LPMComponentlists = resourceComponentRepository
										.findByContractresourceAndEventAndBlAndDisportDeclarationAndPriceComponent(
												contractResourcePrice.getContractResource(), null,blmapping.getParentBL(), null, priceWaterIndex);
								if (LPMComponentlists != null && LPMComponentlists.size() > 0)
									value = LPMComponentlists.get(0).getValue();
							}
						}
					}
				}
			} else {
				List<ResourceComponent> resourceComponentlist = resourceComponentRepository
						.findByContractresourceAndComponentValueStageAndPriceComponent(
								contractResourcePrice.getContractResource(), ParameterPeriod, priceIndex);
				if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
					value = resourceComponentlist.get(0).getValue();
				}
			}
		} else if (priceIndex.getComponentType().getId() == 14) {
			Date startDay = new Date();
			Date endDay = new Date();
			Integer precisionValue = 4;

			Date eventDate = date;
			
			GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
			gcLast.setTime(eventDate);
			gcLast.set(Calendar.DAY_OF_MONTH, 1);
			startDay = gcLast.getTime();
			gcLast.add(Calendar.MONTH, 1);
			endDay = gcLast.getTime();
			value = marketFutureElementRepository.findByElementAndPeriod(priceIndex, startDay, endDay);
			
			if (value == null) {
				value = new BigDecimal(0);
			}
			
			value = value.setScale(precisionValue, BigDecimal.ROUND_HALF_UP);

		}

		if (value == null) {
			value = new BigDecimal("0");
		}
		
		MathematicalElement me = NumberFactory.createReal(value.doubleValue());
		return me;

	}
	
	public MathematicalElement getCurrentValue(ContractResourcePrice contractResourcePrice, String ParameterPeriod,
			String indexName) {
		BigDecimal value = new BigDecimal("0");

		PriceIndex priceIndex = priceComponentRepository.findByCode(indexName);
		if (priceIndex == null) {
			MathematicalElement me = NumberFactory.createReal(value.doubleValue());
			return me;
		}
		if (priceIndex.getComponentType().getId() == 15 || priceIndex.getComponentType().getId() == 256 ) {
			// 装港水分需要特殊计算
			if (priceIndex.getComponentCode().equalsIgnoreCase(StringConstants.LP_MOISTURE)) {
				PriceIndex priceWaterIndex = new PriceIndex();
				priceWaterIndex.setId(ItemConstants.PRICE_INDEX_Moisture);
				if (ParameterPeriod.equalsIgnoreCase(StringConstants.CONTRACT_CREATE)) {
					List<ResourceComponent> resourceComponentlist = resourceComponentRepository
							.findByContractresourceAndComponentValueStageAndPriceComponent(
									contractResourcePrice.getContractResource(), ParameterPeriod, priceWaterIndex);
					if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
						value = resourceComponentlist.get(0).getValue();
					}
				} else {
					List<ResourceComponent> resourceComponentlist = resourceComponentRepository
							.findByContractresourceAndComponentValueStageAndPriceComponent(
									contractResourcePrice.getContractResource(), ParameterPeriod, priceWaterIndex);
					if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
						List<ResourceComponent> LPMComponentlists = resourceComponentRepository
								.findByContractresourceAndEventAndBlAndDisportDeclarationAndPriceComponent(
										contractResourcePrice.getContractResource(), null,
										resourceComponentlist.get(0).getBl(), null, priceWaterIndex);
						if (LPMComponentlists != null && LPMComponentlists.size() > 0){
							value = LPMComponentlists.get(0).getValue();
						}else{
							Ladingbill bl = resourceComponentlist.get(0).getBl();
							BLMapping blmapping = blMappingService.findByChildBL(bl);
							if(blmapping!=null){
								LPMComponentlists = resourceComponentRepository
										.findByContractresourceAndEventAndBlAndDisportDeclarationAndPriceComponent(
												contractResourcePrice.getContractResource(), null,blmapping.getParentBL(), null, priceWaterIndex);
								if (LPMComponentlists != null && LPMComponentlists.size() > 0)
									value = LPMComponentlists.get(0).getValue();
							}
						}
					}
				}
			} else {
				List<ResourceComponent> resourceComponentlist = resourceComponentRepository
						.findByContractresourceAndComponentValueStageAndPriceComponent(
								contractResourcePrice.getContractResource(), ParameterPeriod, priceIndex);
				if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
					value = resourceComponentlist.get(0).getValue();
				}
			}
		} else if (priceIndex.getComponentType().getId() == 14) {
			Date startDay = new Date();
			Date endDay = new Date();
			Integer precisionValue = 4;

			Date eventDate = new Date();
			
			GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
			gcLast.setTime(eventDate);
			gcLast.set(Calendar.DAY_OF_MONTH, 1);
			startDay = gcLast.getTime();
			gcLast.add(Calendar.MONTH, 1);
			endDay = gcLast.getTime();
			value = marketElementSvc.findByElementAndPeriod(priceIndex, startDay, endDay);
			
			if (value == null) {
				value = new BigDecimal(0);
			}
			
			value = value.setScale(precisionValue, BigDecimal.ROUND_HALF_UP);

		}

		if (value == null) {
			value = new BigDecimal("0");
		}
		
		MathematicalElement me = NumberFactory.createReal(value.doubleValue());
		return me;

	}

	public MathematicalElement geEstProtValue(ContractResourcePrice contractResourcePrice, String ParameterPeriod,
			String indexName) {
		BigDecimal value = new BigDecimal("0");

		PriceIndex priceIndex = priceComponentRepository.findByCode(indexName);
		if (priceIndex == null) {
			MathematicalElement me = NumberFactory.createReal(value.doubleValue());
			return me;
		}
		if (priceIndex.getComponentType().getId() == 15 || priceIndex.getComponentType().getId() == 256 ) {
			// 装港水分需要特殊计算
			if (priceIndex.getComponentCode().equalsIgnoreCase(StringConstants.LP_MOISTURE)) {
				PriceIndex priceWaterIndex = new PriceIndex();
				priceWaterIndex.setId(ItemConstants.PRICE_INDEX_Moisture);
				if (ParameterPeriod.equalsIgnoreCase(StringConstants.CONTRACT_CREATE)) {
					List<ResourceComponent> resourceComponentlist = resourceComponentRepository
							.findByContractresourceAndComponentValueStageAndPriceComponent(
									contractResourcePrice.getContractResource(), ParameterPeriod, priceWaterIndex);
					if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
						value = resourceComponentlist.get(0).getValue();
					}
				} else {
					List<ResourceComponent> resourceComponentlist = resourceComponentRepository
							.findByContractresourceAndComponentValueStageAndPriceComponent(
									contractResourcePrice.getContractResource(), ParameterPeriod, priceWaterIndex);
					if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
						List<ResourceComponent> LPMComponentlists = resourceComponentRepository
								.findByContractresourceAndEventAndBlAndDisportDeclarationAndPriceComponent(
										contractResourcePrice.getContractResource(), null,
										resourceComponentlist.get(0).getBl(), null, priceWaterIndex);
						if (LPMComponentlists != null && LPMComponentlists.size() > 0){
							value = LPMComponentlists.get(0).getValue();
						}else{
							Ladingbill bl = resourceComponentlist.get(0).getBl();
							BLMapping blmapping = blMappingService.findByChildBL(bl);
							if(blmapping!=null){
								LPMComponentlists = resourceComponentRepository
										.findByContractresourceAndEventAndBlAndDisportDeclarationAndPriceComponent(
												contractResourcePrice.getContractResource(), null,blmapping.getParentBL(), null, priceWaterIndex);
								if (LPMComponentlists != null && LPMComponentlists.size() > 0)
									value = LPMComponentlists.get(0).getValue();
							}
						}
					}
				}
			} else {
				List<ResourceComponent> resourceComponentlist = resourceComponentRepository
						.findByContractresourceAndComponentValueStageAndPriceComponent(
								contractResourcePrice.getContractResource(), ParameterPeriod, priceIndex);
				if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
					value = resourceComponentlist.get(0).getValue();
				}
			}
		} else if (priceIndex.getComponentType().getId() == 14) {
			Date startDay = new Date();
			Date endDay = new Date();
			Integer precisionValue = 0;
			ResourcePriceQp resourcePriceQp = resourcePriceQPRepository
					.findByContractResourcePriceAndPriceIndexName(contractResourcePrice, priceIndex.getComponentCode());
			if (resourcePriceQp == null) {
				resourcePriceQp = getResourcePriceQp(contractResourcePrice, priceIndex.getComponentCode());
				if (resourcePriceQp == null) {
					MathematicalElement me = NumberFactory.createReal(value.doubleValue());
					return me;
				}
			}
			Date eventDate = getEventDate(resourcePriceQp);
			if (resourcePriceQp != null) {
				if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_Month) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 0);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
					value = marketElementSvc.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus1) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 1);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
					value = marketElementSvc.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus2) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 2);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
					value = marketElementSvc.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus3) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 3);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
					value = marketElementSvc.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus4) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 4);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
					value = marketElementSvc.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Index) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					if(resourcePriceQp.getDayBefore()==null){
						resourcePriceQp.setDayBefore(0);
					}
					if(resourcePriceQp.getDayAfter()==null){
						resourcePriceQp.setDayAfter(0);
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + 1);

					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
					List<MarketElement> elementLists = new Vector();
					elementLists.addAll(marketElementRepository.findByElementAndBeforeIndex(priceIndex.getId(),
							sdf.format(eventDate), resourcePriceQp.getDayBefore()));
					elementLists.add(marketElementRepository.findByDateAndAlement(sdf.format(eventDate), priceIndex));
					elementLists.addAll(marketElementRepository.findByElementAndAfterIndex(priceIndex.getId(),
							sdf.format(gcLast.getTime()), resourcePriceQp.getDayAfter()));

					BigDecimal totalValue = new BigDecimal(0);
					for (MarketElement element : elementLists) {
						if(element!=null&&element.getValue()!=null)
							totalValue = totalValue.add(element.getValue());
					}
					if (elementLists.size() > 0) {
						value = totalValue.divide(new BigDecimal(elementLists.size()),
								resourcePriceQp.getPrecisionValue(), BigDecimal.ROUND_HALF_UP);
					}
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Index) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + 1);

					List<MarketElement> elementLists = new Vector();
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
					elementLists.addAll(marketElementRepository.findByElementAndBeforeIndex(priceIndex.getId(),
							sdf.format(eventDate), resourcePriceQp.getDayBefore()));
					elementLists.addAll(marketElementRepository.findByElementAndAfterIndex(priceIndex.getId(),
							sdf.format(gcLast.getTime()), resourcePriceQp.getDayAfter()));

					BigDecimal totalValue = new BigDecimal(0);
					for (MarketElement element : elementLists) {
						if(element!=null&element.getValue()!=null)
							totalValue = totalValue.add(element.getValue());
					}
					if (elementLists.size() > 0) {
						value = totalValue.divide(new BigDecimal(elementLists.size()),
								resourcePriceQp.getPrecisionValue(), BigDecimal.ROUND_HALF_UP);
					}
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Period) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore());
					startDay = gcLast.getTime();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + resourcePriceQp.getDayAfter());
					endDay = gcLast.getTime();
					value = marketElementSvc.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Date_Range) {
					if (resourcePriceQp.getStartDay() != null)
						startDay = resourcePriceQp.getStartDay();
					if (resourcePriceQp.getEndDay() != null)
						endDay = resourcePriceQp.getEndDay();
					value = marketElementSvc.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Period) {
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore());
					startDay = gcLast.getTime();
					endDay = eventDate;
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore());
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + 1);
					Date startDay2 = gcLast.getTime();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + resourcePriceQp.getDayAfter());
					endDay = gcLast.getTime();

					value = marketElementSvc.findValueByElementAndUnContinuePeriod(priceIndex, startDay, endDay,
							eventDate, startDay2);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
					eventDate = resourcePriceQp.getContractResourcePrice().getContractResource().getLaycanStartDate();
					if (eventDate == null) {
						MathematicalElement me = NumberFactory.createReal(value.doubleValue());
						return me;
					}
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore() + 1);

					List<MarketElement> elementLists = new Vector();
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
					elementLists.addAll(marketElementRepository.findByElementAndBeforeIndex(priceIndex.getId(),
							sdf.format(gcLast.getTime()), 1));

					BigDecimal totalValue = new BigDecimal(0);
					for (MarketElement element : elementLists) {
						if(element!=null&element.getValue()!=null)
							totalValue = totalValue.add(element.getValue());
					}
					if (elementLists.size() > 0) {
						value = totalValue.divide(new BigDecimal(elementLists.size()),
								resourcePriceQp.getPrecisionValue(), BigDecimal.ROUND_HALF_UP);
					}
				}
				precisionValue = resourcePriceQp.getPrecisionValue();
			}
			if (value == null) {
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				List<MarketElement> elementLists = new Vector();
				elementLists.addAll(marketElementRepository.findByElementAndBeforeIndex(priceIndex.getId(),
						sdf.format(new Date()), 1));
				BigDecimal totalValue = new BigDecimal(0);
				for (MarketElement element : elementLists) {
					if(element!=null&element.getValue()!=null)
						totalValue = totalValue.add(element.getValue());
				}
				if (elementLists.size() > 0) {
					value = totalValue.divide(new BigDecimal(elementLists.size()),
							resourcePriceQp.getPrecisionValue(), BigDecimal.ROUND_HALF_UP);
				}else {
					value = new BigDecimal("0");
				}
			}
			value = value.setScale(precisionValue, BigDecimal.ROUND_HALF_UP);

		}

		if (value == null) {
			value = new BigDecimal("0");
		}
		MathematicalElement me = NumberFactory.createReal(value.doubleValue());
		return me;

	}
	
	private Date getEventDate(ResourcePriceQp elementData) {
		List<ContractShipmentEvent> contractShipmentEvent = new Vector();
		Date LabelValue = new Date();
		if (elementData.getReferenceEventId() == null) {
			return null;
		}
		
		if(elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Settlement_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndEventId(elementData.getContractResourcePrice().getContractResource(), 
					itemService.findById(ItemConstants.ITEM_Settlement_event_date));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			}else{
				LabelValue = null;
			}
		}
		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Load_Port_Nor_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
					elementData.getContractResourcePrice().getContractResource(),
					itemService.findById(ItemConstants.ITEM_Load_Port_Nor));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			} else if (elementData.getContractResourcePrice().getContractResource().getCounterpartyResource() != null) {
				contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
						elementData.getContractResourcePrice().getContractResource().getCounterpartyResource(),
						itemService.findById(ItemConstants.ITEM_Load_Port_Nor));
				if (contractShipmentEvent.size() > 0) {
					LabelValue = contractShipmentEvent.get(0).getEventTime();
				} else {
					LabelValue = null;
				}
			}
		}
		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Discharge_Port_Nor_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
					elementData.getContractResourcePrice().getContractResource(),
					itemService.findById(ItemConstants.ITEM_Discharge_Port_Nor));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			} else if (elementData.getContractResourcePrice().getContractResource().getCounterpartyResource() != null) {
				contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
						elementData.getContractResourcePrice().getContractResource().getCounterpartyResource(),
						itemService.findById(ItemConstants.ITEM_Discharge_Port_Nor));
				if (contractShipmentEvent.size() > 0) {
					LabelValue = contractShipmentEvent.get(0).getEventTime();
				} else {
					LabelValue = null;
				}
			}else{
				LabelValue = null;
			}
		}
		
		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_BL_date) {
			List<Ladingbill> bl = billLadingService
					.findByResource(elementData.getContractResourcePrice().getContractResource());
			if (bl.size() > 0) {
				LabelValue = bl.get(0).getIssueDate();
			} else {
				LabelValue = null;
			}
		}
		

		if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
			LabelValue = elementData.getContractResourcePrice().getContractResource().getLaycanStartDate();
		}
		
		if(LabelValue==null) {
			return null;
		}
		
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(LabelValue);
		// 时
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		// 分
		calendar.set(Calendar.MINUTE, 0);
		// 秒
		calendar.set(Calendar.SECOND, 0);
		// 毫秒
		calendar.set(Calendar.MILLISECOND, 0);
		
		LabelValue = calendar.getTime();
		
		return LabelValue;
	}

	private Date getMTKEventDate(ResourcePriceQp elementData) {
		List<ContractShipmentEvent> contractShipmentEvent = new Vector();
		Date LabelValue = new Date();
		if (elementData.getReferenceEventId() == null) {
			return null;
		}

		if(elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Settlement_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndEventId(elementData.getContractResourcePrice().getContractResource(), 
					itemService.findById(ItemConstants.ITEM_Settlement_event_date));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			}else{
				LabelValue = null;
			}
		}
		
		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Load_Port_Nor_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
					elementData.getContractResourcePrice().getContractResource(),
					itemService.findById(ItemConstants.ITEM_Load_Port_Nor));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			} else if (elementData.getContractResourcePrice().getContractResource().getCounterpartyResource() != null) {
				contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
						elementData.getContractResourcePrice().getContractResource().getCounterpartyResource(),
						itemService.findById(ItemConstants.ITEM_Load_Port_Nor));
				if (contractShipmentEvent.size() > 0) {
					LabelValue = contractShipmentEvent.get(0).getEventTime();
				} else {
					LabelValue = null;
				}
			}
		}
		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_Discharge_Port_Nor_date) {
			contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
					elementData.getContractResourcePrice().getContractResource(),
					itemService.findById(ItemConstants.ITEM_Discharge_Port_Nor));
			if (contractShipmentEvent.size() > 0) {
				LabelValue = contractShipmentEvent.get(0).getEventTime();
			} else if (elementData.getContractResourcePrice().getContractResource().getCounterpartyResource() != null) {
				contractShipmentEvent = contractShipmentEventService.findByContractresourceAndSubeventType(
						elementData.getContractResourcePrice().getContractResource().getCounterpartyResource(),
						itemService.findById(ItemConstants.ITEM_Discharge_Port_Nor));
				if (contractShipmentEvent.size() > 0) {
					LabelValue = contractShipmentEvent.get(0).getEventTime();
				} else {
					List<Ladingbill> bl = billLadingService
							.findByResource(elementData.getContractResourcePrice().getContractResource());
					if (bl.size() > 0) {
						Date blDate = bl.get(0).getIssueDate();
						Country country = commodityService.findById(elementData.getContractResourcePrice().getContractResource().getCommodityId())
								.getCountry();
						if (country.getName().equalsIgnoreCase("BRAZIL") || country.getName().equalsIgnoreCase("CHILE")
								|| country.getName().equalsIgnoreCase("PERU")) {
							GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
							gcLast.setTime(blDate);
							gcLast.add(Calendar.DATE, 45);
							LabelValue = gcLast.getTime();
						} else {
							GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
							gcLast.setTime(blDate);
							gcLast.add(Calendar.DATE, 15);
							LabelValue = gcLast.getTime();
						}
					} else {
						LabelValue = null;
					}
				}
			}else {
				LabelValue = null;
			}
		}

		if (elementData.getReferenceEventId().getId() == ItemConstants.ITEM_BL_date) {
			List<Ladingbill> bl = billLadingService
					.findByResource(elementData.getContractResourcePrice().getContractResource());
			if (bl.size() > 0) {
				LabelValue = bl.get(0).getIssueDate();
			} else {
				LabelValue = null;
			}
		}
		if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
			LabelValue = elementData.getContractResourcePrice().getContractResource().getLaycanStartDate();
		}
		return LabelValue;
	}
	
	private ResourcePriceQp getResourcePriceQp(ContractResourcePrice contractResourcePrice, String indexName) {

		List<ResourcePriceQp> resourcePriceQps = contractResourcePrice.getResourcePriceQps();
		for (ResourcePriceQp resourcePriceQp : resourcePriceQps) {
			if (resourcePriceQp.getPriceIndexName().equalsIgnoreCase(indexName)) {
				return resourcePriceQp;
			}
		}
		return null;
	}

	public MathematicalElement getMKTValue(ContractResourcePrice contractResourcePrice, String ParameterPeriod,
			String indexName) {
		BigDecimal value = new BigDecimal(0);

		PriceIndex priceIndex = priceComponentRepository.findByCode(indexName);

		if (priceIndex == null) {
			MathematicalElement me = NumberFactory.createReal(value.doubleValue());
			return me;
		}

		if (priceIndex.getComponentType().getId() == 15 || priceIndex.getComponentType().getId() == 256 ) {
			// 装港水分需要特殊计算
			if (priceIndex.getComponentCode().equalsIgnoreCase(StringConstants.LP_MOISTURE)) {
				PriceIndex priceWaterIndex = new PriceIndex();
				priceWaterIndex.setId(ItemConstants.PRICE_INDEX_Moisture);
				if (ParameterPeriod.equalsIgnoreCase(StringConstants.CONTRACT_CREATE)) {
					List<ResourceComponent> resourceComponentlist = resourceComponentRepository
							.findByContractresourceAndComponentValueStageAndPriceComponent(
									contractResourcePrice.getContractResource(), ParameterPeriod, priceWaterIndex);
					if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
						value = resourceComponentlist.get(0).getValue();
					}
				} else {
					List<ResourceComponent> resourceComponentlist = resourceComponentRepository
							.findByContractresourceAndComponentValueStageAndPriceComponent(
									contractResourcePrice.getContractResource(), ParameterPeriod, priceWaterIndex);
					if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
						List<ResourceComponent> LPMComponentlists = resourceComponentRepository
								.findByContractresourceAndEventAndBlAndDisportDeclarationAndPriceComponent(
										contractResourcePrice.getContractResource(), null,
										resourceComponentlist.get(0).getBl(), null, priceWaterIndex);
						if (LPMComponentlists != null && LPMComponentlists.size() > 0){
							value = LPMComponentlists.get(0).getValue();
						}else{
							Ladingbill bl = resourceComponentlist.get(0).getBl();
							BLMapping blmapping = blMappingService.findByChildBL(bl);
							if(blmapping!=null){
								LPMComponentlists = resourceComponentRepository
										.findByContractresourceAndEventAndBlAndDisportDeclarationAndPriceComponent(
												contractResourcePrice.getContractResource(), null,blmapping.getParentBL(), null, priceWaterIndex);
								if (LPMComponentlists != null && LPMComponentlists.size() > 0)
									value = LPMComponentlists.get(0).getValue();
							}
						}
					}
				}
			} else {
				List<ResourceComponent> resourceComponentlist = resourceComponentRepository
						.findByContractresourceAndComponentValueStageAndPriceComponent(
								contractResourcePrice.getContractResource(), ParameterPeriod, priceIndex);
				if (resourceComponentlist != null && resourceComponentlist.size() > 0) {
					value = resourceComponentlist.get(0).getValue();
				}
			}
		} else if (priceIndex.getComponentType().getId() == 14) {
					
			Date startDay = new Date();
			Date endDay = new Date();
			Integer precisionValue = 0;
			ResourcePriceQp resourcePriceQp = resourcePriceQPRepository
					.findByContractResourcePriceAndPriceIndexName(contractResourcePrice, priceIndex.getComponentCode());
			
			Date eventDate = getEventDate(resourcePriceQp);
			
			if(eventDate!=null) {
				if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_Month) {
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 0);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
					value = marketFutureElementRepository.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus1) {
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 1);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
					value = marketFutureElementRepository.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus2) {
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 2);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
					value = marketFutureElementRepository.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus3) {
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 3);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
					value = marketFutureElementRepository.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus4) {
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.add(Calendar.MONTH, 4);
					gcLast.set(Calendar.DAY_OF_MONTH, 1);
					startDay = gcLast.getTime();
					gcLast.add(Calendar.MONTH, 1);
					gcLast.add(Calendar.DATE, -1);
					endDay = gcLast.getTime();
					value = marketFutureElementRepository.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Period || resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Period || resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Index || resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Index) {
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore());
					startDay = gcLast.getTime();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) + resourcePriceQp.getDayAfter() + 1);
					endDay = gcLast.getTime();
					value = marketFutureElementRepository.findByElementAndPeriod(priceIndex, startDay, endDay);
				} else if (resourcePriceQp.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
					GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
					gcLast.setTime(eventDate);
					gcLast.set(Calendar.DATE, gcLast.get(Calendar.DATE) - resourcePriceQp.getDayBefore() + 1);

					List<MarketFutureElement> elementLists = new Vector();
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
					elementLists.addAll(marketFutureElementRepository.findByElementAndBeforeIndex(priceIndex.getId(),
							sdf.format(gcLast.getTime()), 1));

					BigDecimal totalValue = new BigDecimal(0);
					for (MarketFutureElement element : elementLists) {
						if(element!=null&element.getValue()!=null)
							totalValue = totalValue.add(element.getValue());
					}
					if (elementLists.size() > 0) {
						value = totalValue.divide(new BigDecimal(elementLists.size()),
								resourcePriceQp.getPrecisionValue(), BigDecimal.ROUND_HALF_UP);
					}
				}
			}else {
				if(resourcePriceQp.getQpstartDay()!=null&&resourcePriceQp.getQpendDay()!=null){
					startDay = resourcePriceQp.getQpstartDay();
					endDay 	= resourcePriceQp.getQpendDay();
					value = marketFutureElementRepository.findByElementAndPeriod(priceIndex, startDay, endDay);
					precisionValue = resourcePriceQp.getPrecisionValue();
				}else{
					ContractResourcePriceForcast priceForcast = contractResourcePriceForcastRepository.findByContractresource(contractResourcePrice.getContractResource());
					if (resourcePriceQp != null && priceForcast !=null) {
						startDay = priceForcast.getQpStart();
						endDay = priceForcast.getQpEnd();
						value = marketFutureElementRepository.findByElementAndPeriod(priceIndex, startDay, endDay);
						precisionValue = resourcePriceQp.getPrecisionValue();
					}
				}
				
				value = marketFutureElementRepository.findByElementAndPeriod(priceIndex, startDay, endDay);
			}
			

			precisionValue = resourcePriceQp.getPrecisionValue();
			
			if (value == null) {
				value = new BigDecimal(0);
			}
			value = value.setScale(precisionValue, BigDecimal.ROUND_HALF_UP);
		}

		if (value == null) {
			value = new BigDecimal(0);
		}

		MathematicalElement me = NumberFactory.createReal(value.doubleValue());
		return me;
	}

	
}

