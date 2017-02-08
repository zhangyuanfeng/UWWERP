package com.bpt.util;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.UUID;

import com.vaadin.server.Page;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Upload.Receiver;

/**
 * 用于文件上传的接收器
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
public class FileReceiver implements Receiver {
	/**
	 * 存储上传资源的主文件夹"src/main/resources/"
	 */
	private static final String RESOURCES_PATH = "." + File.pathSeparator;

	/**
	 * 存放上传文件的主文件夹
	 */
	private File resourcesDirectory;

	/**
	 * 当前上传的文件
	 */
	private File file;

	/**
	 * 上传资源到resources目录 :"src/main/resources/"
	 * 
	 * @param directory
	 */
	public FileReceiver(String directory) {

		if (directory == null)
			throw new RuntimeException("请输入何时的子目录");

		// 如果不存在该文件夹，则创建
		resourcesDirectory = new File(RESOURCES_PATH + directory);
		if (!resourcesDirectory.exists()) {
			resourcesDirectory.mkdir();
		}
	}

	@Override
	public OutputStream receiveUpload(String filename, String mimeType) {

		// 创建输出流，用于写入数据
		FileOutputStream fos = null;

		try {
			String name = UUID.randomUUID().toString() + "." + FileUtil.getExtensionName(filename);
			// 创建文件，为了防止文件名重复，加上唯一标识符
			file = new File(resourcesDirectory, name);
			if (!file.exists()) {
				file.createNewFile();
			}
			fos = new FileOutputStream(file);
		} catch (IOException e) {
			new Notification("创建临时文件失败", e.getMessage(), Notification.Type.ERROR_MESSAGE).show(Page.getCurrent());
		}
		return fos;
	}

	public File getFile() {
		return file;
	}

}
