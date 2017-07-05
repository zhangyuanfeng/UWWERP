package com.bpt.util;

import com.bpt.util.downloader.StreamSourceAsExcelTemplate;
import com.bpt.util.downloader.StreamSourceAsWordTemplate;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.StreamResource;
import com.vaadin.ui.AbstractComponent;

public class DownloaderUtil {
	
	private FileDownloader fileDownloader;
	
	public DownloaderUtil(StreamSourceAsExcelTemplate streamSource, String filename) {
		StreamResource streamResource = new StreamResource(streamSource, filename);
		fileDownloader = new FileDownloader(streamResource);
	}
	
	public DownloaderUtil(StreamSourceAsWordTemplate streamSource, String filename) {
		StreamResource streamResource = new StreamResource(streamSource, filename);
		fileDownloader = new FileDownloader(streamResource);
	}

	public void extend(AbstractComponent target) {
		fileDownloader.extend(target);
    }
}
