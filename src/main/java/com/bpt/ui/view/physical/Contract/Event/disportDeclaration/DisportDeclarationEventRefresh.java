package com.bpt.ui.view.physical.Contract.Event.disportDeclaration;

import java.math.BigDecimal;
import java.util.Map;

public interface DisportDeclarationEventRefresh {

	public void refreshCards(DisportDeclarationCard card);
	
	public void refreshCountQtyBill(Map<Integer, BigDecimal> alterQtyBill);
	
	/**
	 * 刷新所有DisportDeclarationCard中的Disport Declaration选择项
	 */
	public void refreshDisportDeclaration();
}
