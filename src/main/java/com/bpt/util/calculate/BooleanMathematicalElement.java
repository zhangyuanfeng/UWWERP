package com.bpt.util.calculate;

import java.util.Properties;

import fr.expression4j.basic.MathematicalElement;
import fr.expression4j.basic.MathematicalException;

public class BooleanMathematicalElement implements MathematicalElement {
	//parameter value used to store element in a config file.
    public final static String BOOLEAN_VALUE = "BoleanValue"; 

    private Boolean booleanValue;
    
    public BooleanMathematicalElement(boolean value) {
            super();
            this.booleanValue = Boolean.valueOf(value);
    }

    public double getComplexValue() throws MathematicalException {
            //no used
            return 0;
    }

    public Properties getProperties() {
            //used to store objet in xml file 
	//(used by configuration manager)
            Properties result = new Properties();
            result.put(BOOLEAN_VALUE,booleanValue.toString());
            return result;
    }

    public double getRealValue() {
            //not used
            return 0;
    }

    public int getType() {
            //create a new constant for Boolean type.
            return 6;
    }

    public Object getValue() {
            //get the value of the String as an Object.
            return booleanValue;
    }

    public void setProperties(Properties properties) {
            //used to store objet in xml file 
	//(used by configuration manager)
            booleanValue = Boolean.valueOf(
		properties.getProperty(BOOLEAN_VALUE));
    }
}
