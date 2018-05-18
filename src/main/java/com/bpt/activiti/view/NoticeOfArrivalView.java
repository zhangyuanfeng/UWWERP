package com.bpt.activiti.view;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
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
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@Component
@UIScope
public class NoticeOfArrivalView extends CustomComponent {

	private Label eventTypeLabel;
	private Label EventNameLabel;
	private Label EventTimeLabel;
	private Label resourceLabel;
	private Label lastPaymentDateLabel;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	@Autowired
	private ApplicationContext context;
	@Autowired
	private FtpService ftpService;

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {

		// 垂直布局放在Panel中
		VerticalLayout main = new VerticalLayout();
		main.setWidth("800px");

		HorizontalLayout mainLayout = new HorizontalLayout();

		mainLayout.setWidth("100%");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(2, 5);
		gridLayout.setCaption("Detail");
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");
		mainLayout.addComponent(gridLayout);

		Label eventType = new Label(StringConstants.Event_Type);
		eventType.addStyleName("erp-control-label");
		gridLayout.addComponent(eventType, 0, 0);
		gridLayout.setComponentAlignment(eventType, Alignment.MIDDLE_CENTER);
		eventTypeLabel = new Label();
		eventTypeLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(eventTypeLabel, 1, 0);

		Label EventName = new Label(StringConstants.Event_Name);
		EventName.addStyleName("erp-control-label");
		gridLayout.addComponent(EventName, 0, 1);
		gridLayout.setComponentAlignment(EventName, Alignment.MIDDLE_CENTER);
		EventNameLabel = new Label();
		EventNameLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(EventNameLabel, 1, 1);

		Label EventTime = new Label(StringConstants.Event_Time);
		EventTime.addStyleName("erp-control-label");
		gridLayout.addComponent(EventTime, 0, 2);
		gridLayout.setComponentAlignment(EventTime, Alignment.MIDDLE_CENTER);
		EventTimeLabel = new Label();
		EventTimeLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(EventTimeLabel, 1, 2);

		Label resource = new Label(StringConstants.Contract + ":");
		resource.addStyleName("erp-control-label");
		gridLayout.addComponent(resource, 0, 3);
		gridLayout.setComponentAlignment(resource, Alignment.MIDDLE_CENTER);
		resourceLabel = new Label();
		resourceLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(resourceLabel, 1, 3);

		Label lastPaymentDate = new Label(StringConstants.LAST_PAYMENT_DATE + ":");
		lastPaymentDate.addStyleName("erp-control-label");
		gridLayout.addComponent(lastPaymentDate, 0, 4);
		gridLayout.setComponentAlignment(lastPaymentDate, Alignment.MIDDLE_CENTER);
		lastPaymentDateLabel = new Label();
		lastPaymentDateLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(lastPaymentDateLabel, 1, 4);

		Table table = new Table();
		table.setCaption("Attachment");
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(5);
		table.setWidth("100%");
		// Right
		mainLayout.addComponent(table);
		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("fileDescription", StringConstants.File_Description);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.setWidth("100%");
		table.addGeneratedColumn("action", new ColumnGenerator() {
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
		table.setVisibleColumns("fileName", "fileDescription", "action");

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setCompositionRoot(panel);
	}

	public void initBrowseData(ContractShipmentEvent contractShipmentEvent, ArrivalNotice arrivalNotice) {

		SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd");
		if (contractShipmentEvent.getEventId() != null)
			eventTypeLabel.setValue(contractShipmentEvent.getEventId().getName());
		else
			eventTypeLabel.setValue("");

		if (contractShipmentEvent.getEventName() != null)
			EventNameLabel.setValue(contractShipmentEvent.getEventName());
		else
			EventNameLabel.setValue("");

		if (contractShipmentEvent.getEventTime() != null)
			EventTimeLabel.setValue(contractShipmentEvent.getEventTime().toString());
		else
			EventTimeLabel.setValue("");

		if (contractShipmentEvent.getContract() != null)
			resourceLabel.setValue(contractShipmentEvent.getContract().getContractId());
		else
			resourceLabel.setValue("");

		if (arrivalNotice != null)
			lastPaymentDateLabel.setValue(formater.format(arrivalNotice.getPaymentDueDate()));
		else
			lastPaymentDateLabel.setValue("");

		// 清除list之前的值
		contractEventFileList.clear();
		// 附件
		if (contractShipmentEvent.getContractEventFileList() != null) {
			for (ContractEventFile contractEventFile : contractShipmentEvent.getContractEventFileList()) {
				contractEventFileList.add(contractEventFile);
				contractEventFileContainer.removeAllItems();
				contractEventFileContainer.addAll(contractEventFileList);
			}
		}
	}
}
