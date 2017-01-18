package com.bpt.util;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Map;

public abstract class ObjectUtils
{

    public ObjectUtils()
    {
    }

    public static boolean isNull(Object o)
    {
        return o == null;
    }

    public static boolean notNull(Object o)
    {
        return !isNull(o);
    }

    @SuppressWarnings("rawtypes")
	public static boolean isEmpty(Object o)
    {
        if(isNull(o))
            return true;
        if(o instanceof String)
            return "".equals(o.toString());
        if(o instanceof Collection)
            return ((Collection)o).isEmpty();
        if(o instanceof Map)
            return ((Map)o).isEmpty();
        if(o.getClass().isArray())
            return Array.getLength(o) == 0;
        else
            return false;
    }

    public static boolean notEmpty(Object o)
    {
        return !isEmpty(o);
    }

    public static Object nullSafe(Object actual, Object safe)
    {
        return actual != null ? actual : safe;
    }

    public static final Object NULL = null;

}
