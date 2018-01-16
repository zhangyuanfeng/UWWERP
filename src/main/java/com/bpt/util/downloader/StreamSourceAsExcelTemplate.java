package com.bpt.util.downloader;

import java.util.Map;

import com.vaadin.server.StreamResource.StreamSource;

public interface StreamSourceAsExcelTemplate extends StreamSource {
	public void initData(Map<String, Object> map, String templateName);
	
	public void initData(Map<String, Object> map, String templateName, String waterRemark);
	
	public void initData(Map<String, Object> map, String templateName, String waterRemark, int startXCol_Cert, int startYRow_Cert);
}
