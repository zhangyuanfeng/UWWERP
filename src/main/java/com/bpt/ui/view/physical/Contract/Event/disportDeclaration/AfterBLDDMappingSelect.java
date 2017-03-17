package com.bpt.ui.view.physical.Contract.Event.disportDeclaration;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.bpt.entity.BLDDMapping;

public interface AfterBLDDMappingSelect {

	public void afterSelected(List<BLDDMapping> BLDDMappings, Map<Integer, BigDecimal[]> countQtyBill);
}
