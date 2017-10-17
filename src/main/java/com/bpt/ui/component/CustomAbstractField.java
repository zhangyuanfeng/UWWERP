package com.bpt.ui.component;

import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;

@SuppressWarnings("serial")
public abstract class CustomAbstractField extends CustomComponent{

	/**
	 * 标题
	 */
	protected Label title;

	/**
	 * 提示信息
	 */
	protected Label info;

	public Label getTitle() {
		return title;
	}

	public void setTitle(Label title) {
		this.title = title;
	}

	public Label getInfo() {
		return info;
	}

	public void setInfo(Label info) {
		this.info = info;
	}

}
