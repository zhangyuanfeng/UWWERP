package com.bpt.ui.view.physical.Contract.Event.LoadingQuantity;

import java.math.BigDecimal;
import java.util.Map;

import com.bpt.entity.Ladingbill;

public interface LadingbillSelect {

	public void setLading(Map<Ladingbill, BigDecimal> tempMap);
}
