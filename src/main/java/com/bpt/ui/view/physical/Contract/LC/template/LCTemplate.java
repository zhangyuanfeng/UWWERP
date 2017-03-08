package com.bpt.ui.view.physical.Contract.LC.template;

import java.util.Map;

import com.vaadin.server.StreamResource.StreamSource;

public interface LCTemplate extends StreamSource {

	public void initData(Map<String, Object> map, String templateName);
}
