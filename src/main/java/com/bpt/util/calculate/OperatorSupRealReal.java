package com.bpt.util.calculate;
import java.math.BigDecimal;

import fr.expression4j.basic.MathematicalElement;
import fr.expression4j.basic.OperatorImpl;
import fr.expression4j.core.exception.EvalException;
import fr.expression4j.factory.NumberFactory;
import fr.expression4j.sample.custom.operator.BooleanMathematicalElement;

public class OperatorSupRealReal implements OperatorImpl {
	public OperatorSupRealReal() {
        super();
	}
	
	 private double round(double x,int y) {
		 BigDecimal b = new BigDecimal(x);
		 double f1 = b.setScale(y, BigDecimal.ROUND_HALF_UP).doubleValue();
		 return f1;
	 }
	 

	public MathematicalElement compute(MathematicalElement leftElement, MathematicalElement rightElement) throws EvalException {
		double tmpValue = leftElement.getRealValue(); 
		int roundValue = new Double(rightElement.getRealValue()).intValue();
		double result = round(tmpValue,roundValue);
		return NumberFactory.createReal(result);
	}

	public int getLeftOperandeType() {
        return 1;
	}

	public String getOperatorName() {
        //this name must be the same 
		//as the name given in the operator.
        return "sup";
	}

	public int getRightOperandeType() {
        return 1;
	}

	public boolean isUnaryOperator() {
        return false;
	}

}
