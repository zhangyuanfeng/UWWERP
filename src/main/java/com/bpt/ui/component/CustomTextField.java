package com.bpt.ui.component;

import com.vaadin.ui.CssLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;

@SuppressWarnings("serial")
public class CustomTextField extends CustomAbstractField {

	/**
	 * 输入组件
	 */
	private TextField field;

	public CustomTextField() {

		CssLayout group = new CssLayout();
		group.addStyleName("crm-form-group crm-mr-10 ");

		title = new Label();
		title.addStyleName("crm-form-label");

		field = new TextField();
		field.addStyleName("crm-form-control");

		info = new Label();
		info.addStyleName("crm-form-label crm-txt-red");

		group.addComponents(title, field, info);
		setCompositionRoot(group);
	}

	public CustomTextField(String caption) {
		this();
		title.setValue(caption);
	}

	public TextField getField() {
		return field;
	}

	public void setField(TextField field) {
		this.field = field;
	}

}
