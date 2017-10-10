package com.bpt.ui.component;
import com.vaadin.v7.shared.ui.combobox.FilteringMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.v7.ui.Label;

@SuppressWarnings("serial")
public class CustomComboBox extends CustomAbstractField {

	/**
	 * 输入组件
	 */
	private ComboBox field;

	public CustomComboBox() {
		CssLayout group = new CssLayout();
		group.addStyleName("crm-form-group crm-mr-10");

		title = new Label();
		title.addStyleName("crm-form-label");

		field = new ComboBox();
		field.setFilteringMode(FilteringMode.CONTAINS);
		field.addStyleName("crm-form-control");

		info = new Label();
		info.addStyleName("crm-form-label crm-txt-red");

		group.addComponents(title, field, info);
		setCompositionRoot(group);
	}
	
	public CustomComboBox(String caption){
		this();
		title.setValue(caption);
	}

	public ComboBox getField() {
		return field;
	}

	public void setField(ComboBox field) {
		this.field = field;
	}

}
