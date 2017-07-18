package com.bpt.util.downloader;

import java.util.Map;

import com.vaadin.server.StreamResource.StreamSource;

public interface StreamSourceAsWordTemplate extends StreamSource {
	public void initData(Map<String, String> map, String templateName);
}
