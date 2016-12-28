package com.bpt.util.calculate;
import java.math.BigDecimal;

import fr.expression4j.basic.MathematicalElement;
import fr.expression4j.basic.OperatorImpl;
import fr.expression4j.core.exception.EvalException;
import fr.expression4j.factory.NumberFactory;
import fr.expression4j.sample.custom.operator.BooleanMathematicalElement;

public class OperatorDivRealReal implements OperatorImpl {
	public OperatorDivRealReal() {
        super();
	}
	


	public MathematicalElement compute(MathematicalElement leftElement, MathematicalElement rightElement) throws EvalException {
		double tmpValue = leftElement.getRealValue(); 
		double roundValue = rightElement.getRealValue();
		double result = tmpValue/roundValue;
		return NumberFactory.createReal(result);
	}

	public int getLeftOperandeType() {
        return 1;
	}

	public String getOperatorName() {
        //this name must be the same 
		//as the name given in the operator.
        return "div";
	}

	public int getRightOperandeType() {
        return 1;
	}

	public boolean isUnaryOperator() {
        return false;
	}

}
