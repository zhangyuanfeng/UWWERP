package com.bpt.util.calculate;
import java.util.Date;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;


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
	
//	@Autowired
//	private ElementDataRepository elementDataRepository;
//	@Autowired
//	private ElementRepository elementRepository;
//	@Autowired
//	private TestTradePriceRepository testTradePriceRepository;
//	
//	public double getPrice(int tradeId,Date startDate,Date endDate,String type,String Calexpression){
//		
//		TestTradePrice trade = testTradePriceRepository.findById(tradeId);
//        
//        try {
//        	
//            ExpressionModel customOperatorExpressionModel = 
//            		ExpressionModelFactory
//            			.createExpressionModel("CustomOperatorExpressionModel");
//            	                        
//            	      //create the new operator
//            	      Operator supOperator = 
//            			OperatorFactory.createOperator("sup","#",false);
//            	      Operator plusOperator = 
//            			OperatorFactory.createOperator("plus","+",false);
//            	      Operator minusOperator = 
//            			OperatorFactory.createOperator("minus","-",false);
//            	      Operator divOperator = 
//            			OperatorFactory.createOperator("div","/",false);
//            	      Operator timeOperator = 
//            			OperatorFactory.createOperator("time","*",false);
//            	      //add binary operator supported by the specific expression model
//            	      customOperatorExpressionModel.addBinaryOperator(supOperator,1);
//            	      customOperatorExpressionModel.addBinaryOperator(plusOperator,2);
//            	      customOperatorExpressionModel.addBinaryOperator(minusOperator,3);
//            	      customOperatorExpressionModel.addBinaryOperator(divOperator,4);
//            	      customOperatorExpressionModel.addBinaryOperator(timeOperator,5);
//            	      
//            	      //add standardexpression element
//            	      customOperatorExpressionModel.addExpressionElement(
//            				new ComplexOrRealExpressionElement(),1);
//            	      customOperatorExpressionModel.addExpressionElement(
//            				new FunctionExpressionElement(),2);
//            	      customOperatorExpressionModel.addExpressionElement(
//            				new ConstantOrVariableExpressionElement(),3);
//            	      customOperatorExpressionModel.addExpressionElement(
//            				new ParenthesisExpressionElement(),4);
//            	      
//
//            OperatorManager supOperatorManager = 
//      		OperatorManagerFactory
//      		  .createOperatorManager("supOperatorManager");
//        	
//            
//
//            supOperatorManager.addOperatorImpl(new OperatorSupRealReal());
//            supOperatorManager.addOperatorImpl(new OperatorPlussRealReal());
//            supOperatorManager.addOperatorImpl(new OperatorMinusRealReal());
//            supOperatorManager.addOperatorImpl(new OperatorDivRealReal());
//            supOperatorManager.addOperatorImpl(new OperatorTimeRealReal());
//
//
//    		Expression  expression = ExpressionFactory.createExpression("Round(x,y)=x#y",
//    	              ExpressionFactory.getCatalog(),customOperatorExpressionModel);
//    		
//    		String userexpression = Calexpression;
//    		
//    		StringTokenizer st = new StringTokenizer(userexpression, "(,)+-*/"); 
//    		
//    		Vector elements = new Vector();
//    		while( st.hasMoreElements() ){
//    		    String element = st.nextToken().trim();
//    		    if(!element.equals("Round")){
//    		    	Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?"); 		    	
//    		    	if(!pattern.matcher(element).matches()){
//    		    		elements.addElement(element);
//    	    		    System.out.println(element);
//    		    	}
//    		    }
//    		}
//    		String expreessionString = "f(";
//    		Parameters parameters = ExpressionFactory.createParameters();
//    		
//    		for(int i = 0;i<elements.size();i++){
//    			if(i==0){
//    				expreessionString = expreessionString + elements.get(i);  				
//    			}else{
//    				expreessionString = expreessionString + "," + elements.get(i);
//    			}
//    			
//    			parameters.addParameter((String) elements.get(i),getValue(trade,elements.get(i).toString(),type,startDate,endDate));
//    		}
//    		
//    		expreessionString = expreessionString + ")=" + userexpression;
//    		
//    		System.out.println(expreessionString);
//    		
//    		Expression  expression2 = ExpressionFactory.createExpression(expreessionString
//    				,ExpressionFactory.getCatalog(),customOperatorExpressionModel);
//
//    		 		
//    		MathematicalElement result = expression2.evaluate(supOperatorManager,parameters);
//    		
//    		return result.getRealValue();
//    				
//		} catch (ParsingException | EvalException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		} catch (ModelException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}  
//		
//		return 0;
//	}
//
//    
//    private MathematicalElement getValue(TestTradePrice trade,String paraname,String Type, Date StartTime, Date EndTime){
//    	double value = 0;
//    	List<Element> elements = elementRepository.findByElementName(paraname);
//    	for(Element element:elements){
//    		if(element.getElementType().equals("指数")){
//    			value = elementDataRepository.findByElement_ElementNameAndDate(element,StartTime,EndTime);
//    		}
//    		if(element.getElementType().equals(Type)){
//    			if(Type.equals("装港指标")&&element.getElementName().equals("Fe")){
//    				value = trade.getLoadingFe();
//    			}
//    			if(Type.equals("装港指标")&&element.getElementName().equals("WMT")){
//    				value = trade.getLoadingWMT();
//    			}
//    			if(Type.equals("装港指标")&&element.getElementName().equals("Moisture")){
//    				value = trade.getLoadMoisture();
//    			}
//    			if(Type.equals("卸港指标")&&element.getElementName().equals("Fe")){
//    				value = trade.getUnloadingFe();
//    			}
//    			if(Type.equals("卸港指标")&&element.getElementName().equals("WMT")){
//    				value = trade.getUnloadingWMT();
//    			}
//    			if(Type.equals("卸港指标")&&element.getElementName().equals("Moisture")){
//    				value = trade.getUnloadMoisture();
//    			}
//    			
//    		}
//    	}
//
//    	MathematicalElement me = NumberFactory.createReal(value);
//		return me;
//    	
//    }
}
