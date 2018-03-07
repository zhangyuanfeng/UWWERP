package com.bpt.util.calculate;

import java.math.BigDecimal;

import fr.expression4j.basic.MathematicalElement;
import fr.expression4j.basic.OperatorImpl;
import fr.expression4j.core.exception.EvalException;
import fr.expression4j.factory.NumberFactory;
import fr.expression4j.sample.custom.operator.BooleanMathematicalElement;

public class OperatorGreaterRealReal implements OperatorImpl {
	public OperatorGreaterRealReal() {
		super();
	}

	public MathematicalElement compute(MathematicalElement leftElement, MathematicalElement rightElement)
			throws EvalException {
		BigDecimal leftValue = new BigDecimal(leftElement.toString());
		BigDecimal rightValue = new BigDecimal(rightElement.toString());
		return NumberFactory.createReal(leftValue.compareTo(rightValue));
	}

	public int getLeftOperandeType() {
		return 1;
	}

	public String getOperatorName() {
		// this name must be the same
		// as the name given in the operator.
		return "greater";
	}

	public int getRightOperandeType() {
		return 1;
	}

	public boolean isUnaryOperator() {
		return false;
	}

}
