package com.bpt.ui.view.physical.Contract.Event.disportDeclaration;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.ContractEventFile;
import com.bpt.service.FtpService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
public class AttachmentCard extends CustomComponent {

	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private FtpService ftpService;

	public AttachmentCard(@Autowired ApplicationContext context) {
		ftpService = context.getBean(FtpService.class);
		Table table = new Table();
		setCompositionRoot(table);

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);

		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(5);
		table.setWidth("100%");

		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("fileDescription", StringConstants.File_Description);
		table.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUpLoadUser() == null)
					return null;
				else
					return new Label(contractEventFile.getUpLoadUser().getUserid());
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() { // or instead
																	// of
																	// "Action"
																	// you can
																	// add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				downloadButton.addClickListener(e -> {
					String oldname = contractEventFile.getFileName();
					String newName = contractEventFile.getFileLocation();

					StreamSource streamSource = new StreamSource() {

						@Override
						public InputStream getStream() {
							ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
							try {
								ftpService.retrieveFile("EventFile", newName, outputStream);
								return new ByteArrayInputStream(outputStream.toByteArray());
							} catch (Exception e) {
								NotificationUtil.error(e.getMessage());
								return null;
							}
							
						}
					};
					FileDownloader fileDownloader = new FileDownloader(new StreamResource(streamSource, oldname));
					fileDownloader.extend(downloadButton);
				});
				operationLayout.addComponents(downloadButton);

				if (contractEventFile.getFileName().endsWith(".eml")) {
					Button filePreviewBtn = new Button(FontAwesome.SEARCH);
					operationLayout.addComponent(filePreviewBtn);
					filePreviewBtn.addClickListener((e) -> {
						UI.getCurrent().addWindow(context.getBean(FilePreviewWindow.class, contractEventFile));
					});
				}
				return operationLayout;
			}
		});

		table.setVisibleColumns("fileName", "fileDescription", "upLoadUser", "action");
	}

	public void init(Set<ContractEventFile> contractEventFileList) {
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
	}
}
