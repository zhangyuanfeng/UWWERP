package com.bpt.ui.view.physical.Contract.Event.disportDeclaration;

import java.math.BigDecimal;
import java.util.Map;

public interface DisportDeclarationEventRefresh {

	public void refreshCards(DisportDeclarationCard card);
	
	public void refreshCountQtyBil(Map<Integer, BigDecimal[]> alterQtyBill);
}
