package com.bpt.ui.component;

import com.vaadin.event.FieldEvents.TextChangeEvent;
import com.vaadin.event.FieldEvents.TextChangeListener;
import com.vaadin.ui.TextField;

@SuppressWarnings("serial")
public class DoubleField<T> extends TextField implements TextChangeListener {
	private T entity;

	public T getEntity() {
		return entity;
	}

	public void setEntity(T entity) {
		this.entity = entity;
	}

	public DoubleField(T t, String textVal) {
		setImmediate(true);
		setTextChangeEventMode(TextChangeEventMode.EAGER);
		addTextChangeListener(this);
		setConverter(Double.class);
		setConversionError("Number Only");
		setEntity(t);
		setValue(textVal);
	}

	@Override
	public void textChange(TextChangeEvent event) {
		event.getText();
	}

}
