package com.bpt.util.calculate;
import java.math.BigDecimal;

import fr.expression4j.basic.MathematicalElement;
import fr.expression4j.basic.OperatorImpl;
import fr.expression4j.core.exception.EvalException;
import fr.expression4j.factory.NumberFactory;
import fr.expression4j.sample.custom.operator.BooleanMathematicalElement;

public class OperatorIFRealReal implements OperatorImpl {
	public OperatorIFRealReal() {
        super();
	}
	
	 private double ifs(double x,double y) {
		 if(x > 0){ 
			 return y;
		 }
		 else{
			 return 0;
		 }
	 }
	 

	public MathematicalElement compute(MathematicalElement leftElement, MathematicalElement rightElement) throws EvalException {
		double leftValue = leftElement.getRealValue(); 
		double rightValue = rightElement.getRealValue();
		double result = ifs(leftValue,rightValue);
		return NumberFactory.createReal(result);
	}

	public int getLeftOperandeType() {
        return 1;
	}

	public String getOperatorName() {
        //this name must be the same 
		//as the name given in the operator.
        return "if";
	}

	public int getRightOperandeType() {
        return 1;
	}

	public boolean isUnaryOperator() {
        return false;
	}

}
