package com.bpt.ui.view.physical.Contract.loi.template;

import java.util.Map;

import com.vaadin.server.StreamResource.StreamSource;

public interface WordStreamSource extends StreamSource {
	public void initData(Map<String, Object> map, String templateName);
}
