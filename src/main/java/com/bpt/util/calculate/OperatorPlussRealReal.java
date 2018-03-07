package com.bpt.util.calculate;
import java.math.BigDecimal;

import fr.expression4j.basic.MathematicalElement;
import fr.expression4j.basic.OperatorImpl;
import fr.expression4j.core.exception.EvalException;
import fr.expression4j.factory.NumberFactory;
import fr.expression4j.sample.custom.operator.BooleanMathematicalElement;

public class OperatorPlussRealReal implements OperatorImpl {
	public OperatorPlussRealReal() {
        super();
	}
	


	public MathematicalElement compute(MathematicalElement leftElement, MathematicalElement rightElement) throws EvalException {
		BigDecimal tmpValue = new BigDecimal(leftElement.toString()); 
		BigDecimal roundValue = new BigDecimal(rightElement.toString());
		BigDecimal result = tmpValue.add(roundValue);
		return NumberFactory.createReal(result.doubleValue());
	}

	public int getLeftOperandeType() {
        return 1;
	}

	public String getOperatorName() {
        //this name must be the same 
		//as the name given in the operator.
        return "plus";
	}

	public int getRightOperandeType() {
        return 1;
	}

	public boolean isUnaryOperator() {
        return false;
	}

}
