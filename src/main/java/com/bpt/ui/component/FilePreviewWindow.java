package com.bpt.ui.component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpHelper;
import com.bpt.entity.ContractEventFile;
import com.bpt.util.NotificationUtil;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class FilePreviewWindow extends Window {

	@Autowired
	private ApplicationContext context;

	private ContractEventFile contractEventFile;

	private AbstractFilePreview abstractFilePreview;

	public FilePreviewWindow(ContractEventFile contractEventFile) {
		this.contractEventFile = contractEventFile;

		center();
		setModal(true);
		setWidth("1000px");
		setHeight("500px");

		setCaption(contractEventFile.getFileName());

		if (contractEventFile.getFileName().endsWith(".eml")) {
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
	private InputStream getDataSource() throws IOException {
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		FtpHelper ftpHelper = context.getBean(FtpHelper.class, "/ERP/EventFile/");
		ftpHelper.retrieveFile(contractEventFile.getFileLocation(), outputStream);
		InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
		outputStream.close();
		return inputStream;
	}

}
