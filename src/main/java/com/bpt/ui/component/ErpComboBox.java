package com.bpt.ui.component;

import com.vaadin.v7.shared.ui.combobox.FilteringMode;
import com.vaadin.v7.ui.ComboBox;

@SuppressWarnings({ "serial", "deprecation", "hiding" })
public class ErpComboBox<FilteringCaption> extends ComboBox {

	public ErpComboBox() {
		super();
		setItemCaptionMode(ItemCaptionMode.PROPERTY);
		setItemCaptionPropertyId("caption");
		setFilteringMode(FilteringMode.CONTAINS);
	}
}
