package com.bpt.ui.view.physical.Contract.AttachmentBrowseCenter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FtpService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowseCenterView extends CustomComponent {

	private ApplicationContext context;

	private BeanItemContainer<ContractEventFile> contractEventFileContainer;

	private ContractShipmentEventService contractShipmentEventService;
	
	private ContractEventFileService contractEventFileService;

	private List<ContractEventFile> allContractEventFile = new ArrayList<ContractEventFile>();

	private Table table;

	private FtpService ftpService;

	public BrowseCenterView(@Autowired ApplicationContext context) {
		this.context = context;
		setCaption(StringConstants.Attachment_Center);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		ftpService = context.getBean(FtpService.class);
		setSizeFull();

		// main
		VerticalLayout main = new VerticalLayout();
		main.setSizeFull();
		main.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(main);

		// 表格
		table = new Table();
		table.setSizeFull();
		table.addStyleName("erp-table erp-table-striped");
		main.addComponent(table);
		main.setExpandRatio(table, 1.0f);

		// table.setPageLength(7);

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		table.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		table.setColumnHeader("fileDescription", StringConstants.DESCRIPTION);
		table.setColumnHeader("eventLinkType", StringConstants.Event_Type);
		table.setColumnHeader("attachmentType", StringConstants.Attachment_Type);
		table.setColumnHeader("action", StringConstants.ACTION);
		table.setWidth("100%");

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
		
		
		table.addGeneratedColumn("attachmentType", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getAttachmentType() == null)
					return null;
				else
					return new Label(contractEventFile.getAttachmentType().getName());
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
		table.setVisibleColumns("fileName", "upLoadUser", "uploadTime", "fileDescription","eventLinkType","attachmentType", "action");
		setCompositionRoot(main);

	}

	public void initDate(Contract contract) {
		allContractEventFile.clear();

		List<ContractShipmentEvent> contractEventList = contractShipmentEventService.findEventByContract(contract);

		for (ContractShipmentEvent contractEvent : contractEventList) {

			if (contractEvent.getContractEventFileList() != null) {

				allContractEventFile.addAll(contractEvent.getContractEventFileList());

			}
		}
		
		if(contract.getLongTermContract()!=null) {
			allContractEventFile.addAll(contractEventFileService.findByEventLinkTypeAndEventLinkId("Long Term Contract", contract.getLongTermContract().getId()));
		}
		
		
		contractEventFileContainer.removeAllItems();

		contractEventFileContainer.addAll(allContractEventFile);

	}

}
