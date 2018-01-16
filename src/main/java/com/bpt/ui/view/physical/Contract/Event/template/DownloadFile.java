package com.bpt.ui.view.physical.Contract.Event.template;

import java.io.ByteArrayInputStream;

public class DownloadFile {

	private String filename;

	private ByteArrayInputStream inputStream;

	public DownloadFile() {

	}

	public DownloadFile(String filename, ByteArrayInputStream inputStream) {
		super();
		this.filename = filename;
		this.inputStream = inputStream;
	}

	public String getFilename() {
		return filename;
	}

	public void setFilename(String filename) {
		this.filename = filename;
	}

	public ByteArrayInputStream getInputStream() {
		return inputStream;
	}

	public void setInputStream(ByteArrayInputStream inputStream) {
		this.inputStream = inputStream;
	}

}
