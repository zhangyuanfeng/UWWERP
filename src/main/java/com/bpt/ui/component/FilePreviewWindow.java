package com.bpt.ui.component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractEventFile;
import com.bpt.service.FtpService;
import com.bpt.util.NotificationUtil;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class FilePreviewWindow extends Window {

	@Autowired
	private FtpService ftpService;

	private ContractEventFile contractEventFile;

	private AbstractFilePreview abstractFilePreview;

	public FilePreviewWindow(ContractEventFile contractEventFile) {
		this.contractEventFile = contractEventFile;

		center();
		setModal(true);
		setWidth("1000px");
		setHeight("500px");

		setCaption(contractEventFile.getFileName());

		if (contractEventFile.getFileName().endsWith(".eml")||contractEventFile.getFileName().endsWith(".msg")) {
			abstractFilePreview = new EmailFilePreview();
		} else {
			NotificationUtil.error("Not support this kind file!");
		}

		setContent(abstractFilePreview);
	}

	@PostConstruct
	private void init() {
		if (abstractFilePreview == null)
			return;

		try {
			abstractFilePreview.loadData(getDataSource());
		} catch (Exception e) {
			NotificationUtil.error("Load data error!");
			return;
		}
		;
	}

	/**
	 * 读取ftp中的文件
	 * 
	 * @return
	 * @throws IOException
	 */
	private InputStream getDataSource() throws Exception {
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		ftpService.retrieveFile("EventFile", contractEventFile.getFileLocation(), outputStream);
		InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
		outputStream.close();
		return inputStream;
	}

}
