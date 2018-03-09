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
	
	 private BigDecimal round(BigDecimal x,int y) {
		 return x.setScale(y, BigDecimal.ROUND_HALF_UP);
	 }
	 

	public MathematicalElement compute(MathematicalElement leftElement, MathematicalElement rightElement) throws EvalException {
		BigDecimal tmpValue = new BigDecimal(leftElement.toString()); 
		Integer roundValue = new Double(rightElement.toString()).intValue();
		BigDecimal result = round(tmpValue,roundValue);
		return NumberFactory.createReal(result.doubleValue());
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
