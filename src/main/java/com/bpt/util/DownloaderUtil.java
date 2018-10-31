package com.bpt.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import org.springframework.context.ApplicationContext;

import com.bpt.service.FtpService;
import com.bpt.util.downloader.StreamSourceAsExcelTemplate;
import com.bpt.util.downloader.StreamSourceAsWordTemplate;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.ui.AbstractComponent;

public class DownloaderUtil {

	private FileDownloader fileDownloader;
	private FtpService ftpService;

	public DownloaderUtil(ApplicationContext context, String templateRemote, String filename) {
		ftpService = context.getBean(FtpService.class);

		@SuppressWarnings("serial")
		StreamSource streamSource = new StreamSource() {
			@Override
			public InputStream getStream() {
				ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
				try {
					ftpService.retrieveFile("EventFile", templateRemote, outputStream);

					return new ByteArrayInputStream(outputStream.toByteArray());
				} catch (Exception e) {
					NotificationUtil.error(e.getMessage());
					return null;
				}
			}
		};
		StreamResource streamResource = new StreamResource(streamSource, filename);
		fileDownloader = new FileDownloader(streamResource);
	}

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
	
	public void setResource(StreamResource streamResource){
		fileDownloader.setFileDownloadResource(streamResource);
	}
	
}
