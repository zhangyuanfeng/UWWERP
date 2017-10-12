package com.bpt.util;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import com.vaadin.v7.ui.Upload.Receiver;

@SuppressWarnings("serial")
public class ImageReceiver implements Receiver {

	private ByteArrayOutputStream outputStream;

	private String filename;

	private String mimeType;

	public ByteArrayOutputStream getOutputStream() {
		return outputStream;
	}

	public void setOutputStream(ByteArrayOutputStream outputStream) {
		this.outputStream = outputStream;
	}

	public String getFilename() {
		return filename;
	}

	public void setFilename(String filename) {
		this.filename = filename;
	}

	public String getMimeType() {
		return mimeType;
	}

	public void setMimeType(String mimeType) {
		this.mimeType = mimeType;
	}

	@Override
	public OutputStream receiveUpload(String filename, String mimeType) {
		this.outputStream = new ByteArrayOutputStream();
		this.filename = filename;
		this.mimeType = mimeType;
		return outputStream;
	}

}
