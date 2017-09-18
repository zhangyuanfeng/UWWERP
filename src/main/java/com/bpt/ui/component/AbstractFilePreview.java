package com.bpt.ui.component;

import java.io.InputStream;

import com.vaadin.ui.CustomComponent;

@SuppressWarnings("serial")
public abstract class AbstractFilePreview extends CustomComponent {

	public abstract void loadData(InputStream inputStream) throws Exception;

}
