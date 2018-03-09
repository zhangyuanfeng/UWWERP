package com.bpt.util.calculate;

import java.math.BigDecimal;
import java.util.List;

import fr.expression4j.basic.MathematicalElement;
import fr.expression4j.basic.OperatorManager;
import fr.expression4j.core.Catalog;
import fr.expression4j.core.ExpressionModel;
import fr.expression4j.core.Parameters;
import fr.expression4j.core.exception.EvalException;
import fr.expression4j.core.exception.ParametersException;
import fr.expression4j.core.predefine.AbstractFunction;
import fr.expression4j.factory.ExpressionFactory;
import fr.expression4j.factory.NumberFactory;
import fr.expression4j.util.ParameterUtil;

public class Factoriel extends AbstractFunction {

	 
	 private double round(double x,int y) {
		 BigDecimal b = new BigDecimal(x);
		 double f1 = b.setScale(y, BigDecimal.ROUND_HALF_UP).doubleValue();
		 return f1;
	 }
	 
	 /**
	  * evaluation method called by the Expression4j when needed.
	  * 
	  * @param parameters parameter given to the function for the evaluation.
	  */
	 public MathematicalElement evaluate(Parameters parameters) 
		throws EvalException {
		try {
			MathematicalElement me = parameters.getParameter("x");
			//MathematicalElement me2 = parameters.getParameter("y");
			double tmpValue = me.getRealValue(); 
			//int roundValue = new Double(me2.getRealValue()).intValue();
			if (tmpValue < 0) {
				throw new EvalException(
					"Cannot evaluate fact of " + 
					"negativ number.");
			}
			double result = round(tmpValue,2);
			return NumberFactory.createReal(result);
		}
		catch (ParametersException pe) {
			throw new EvalException("Cannot evaluate round(x,y). " + pe);
		}
	}

	public MathematicalElement evaluate(OperatorManager operatorManager,
				Parameters parameters) throws EvalException {
		return evaluate(parameters);
	}

	public Catalog getCatalog() {
		return ExpressionFactory.getCatalog();
	}

	/**
	 * get the function name
	 */
	public String getName() {
		return "rounds";
	}

	/**
	 * get parameter list of the function.
	 */
	public List getParameters() {
		//this util method get one parameter "x".
		return ParameterUtil.generateXParameters();
	}

	public ExpressionModel getExpressionModel() {
		// TODO Auto-generated method stub
		return null;
	}
}
