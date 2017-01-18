package com.bpt.util;

import java.util.regex.Pattern;

public abstract class NumberUtils
{
    public NumberUtils()
    {
    }
    
    public static int parseInt(Integer i)
    {
        int value;
        try
        {
        	if (i == null)
        	{
        		value = 0;
        	}
        	else
        	{
        		value = i;
        	}
        }
        catch(Exception e)
        {
            value = 0;
        }
        return value;
    }

    public static int parseInt(Object s)
    {
        return parseInt(s+"");
    }
    public static int parseInt(String s)
    {
        int value;
        try
        {
            value =  s == null ? 0 : Integer.parseInt(s.trim());
        }
        catch(Exception e)
        {
            value = 0;
        }
        return value;
    }

    public static long parseLong(Object s)
    {
        return parseLong(s+"");
    }
    public static long parseLong(String s)
    {
        long value;
        try
        {
            value = s == null ? 0 : Long.parseLong(s.trim());
        }
        catch(Exception e)
        {
            value = 0L;
        }
        return value;
    }

    public static float parseFloat(String s)
    {
        float value;
        try
        {
            value = s == null ? 0F : Float.parseFloat(s.trim());
        }
        catch(Exception e)
        {
            value = 0.0F;
        }
        return value;
    }

    public static double parseDouble(String s)
    {
        double value;
        try
        {
            value =  s == null ? 0D : Double.parseDouble(s.trim());
        }
        catch(Exception e)
        {
            value = 0.0D;
        }
        return value;
    }
    
    public static boolean isIntegerNumber(String str)
    { 
    	if (StringUtils.isTrimEmpty(str))
    	{
    		return false;
    	}
    	
    	str = str.trim();
    	
    	Pattern pattern = Pattern.compile("-?[0-9]+"); 
    	
    	return pattern.matcher(str).matches(); 
    } 
    
    public static boolean isFloatNumber(String str)
    { 
    	if (StringUtils.isTrimEmpty(str))
    	{
    		return false;
    	}
    	
    	str = str.trim();
    	
    	Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?"); 
    	
    	return pattern.matcher(str).matches(); 
    }  
}
