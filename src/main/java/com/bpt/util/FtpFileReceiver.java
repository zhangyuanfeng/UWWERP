package com.bpt.util;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.UUID;

import com.vaadin.v7.ui.Upload.Receiver;

/**
 * 用于文件上传的接收器
 * 
 */
@SuppressWarnings("serial")
public class FtpFileReceiver implements Receiver {

	// 创建输出流，用于写入数据
	ByteArrayOutputStream fos;

	private String oldName;

	private String newName;

	public String getOldName() {
		return oldName;
	}

	public String getNewName() {
		return newName;
	}

	public ByteArrayOutputStream getFos() {
		return fos;
	}

	public FtpFileReceiver() {

	}

	@Override
	public OutputStream receiveUpload(String filename, String mimeType) {
		this.oldName = filename;
		this.newName = UUID.randomUUID().toString() + "." + FileUtil.getExtensionName(filename);
		fos = new ByteArrayOutputStream();
		return fos;
	}

}
