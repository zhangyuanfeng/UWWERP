package com.bpt.ui.view.physical.Contract.Event;

import java.util.HashSet;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpSource;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowseContractEventWindow extends Window {

	private Label eventTypeLabel;
	private Label EventNameLabel;
	private Label EventTimeLabel;
	private Label resourceLabel;
	private Label operatorLabel;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	@Autowired
	private ApplicationContext context;

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setModal(true);
		center();
		setCaption(StringConstants.Browse);

		// 主布局panel
		Panel panel = new Panel();
		setContent(panel);

		// 垂直布局放在Panel中
		VerticalLayout main = new VerticalLayout();
		main.setWidth("800px");

		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setWidth("100%");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(main);

		VerticalLayout btnLayout = new VerticalLayout();
		btnLayout.setWidth("100%");
		Button btnClose = new Button(StringConstants.Close);
		btnClose.setWidth("100px");
		btnClose.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(btnClose);
		btnLayout.setComponentAlignment(btnClose, Alignment.MIDDLE_CENTER);
		btnClose.addStyleName("crm-btn crm-dark");
		btnClose.addClickListener(e -> {
			close();
		});
		main.addComponents(mainLayout, btnLayout);
		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(2, 5);
		gridLayout.addStyleName("crm-form-view");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		mainLayout.addComponent(gridLayout);

		Label eventType = new Label(StringConstants.Event_Type);
		eventType.addStyleName("crm-control-label");
		gridLayout.addComponent(eventType, 0, 0);
		gridLayout.setComponentAlignment(eventType, Alignment.MIDDLE_CENTER);
		eventTypeLabel = new Label();
		eventTypeLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(eventTypeLabel, 1, 0);

		Label EventName = new Label(StringConstants.Event_Name);
		EventName.addStyleName("crm-control-label");
		gridLayout.addComponent(EventName, 0, 1);
		gridLayout.setComponentAlignment(EventName, Alignment.MIDDLE_CENTER);
		EventNameLabel = new Label();
		EventNameLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(EventNameLabel, 1, 1);

		Label EventTime = new Label(StringConstants.Event_Time);
		EventTime.addStyleName("crm-control-label");
		gridLayout.addComponent(EventTime, 0, 2);
		gridLayout.setComponentAlignment(EventTime, Alignment.MIDDLE_CENTER);
		EventTimeLabel = new Label();
		EventTimeLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(EventTimeLabel, 1, 2);

		Label resource = new Label(StringConstants.RESOURCE_REF);
		resource.addStyleName("crm-control-label");
		gridLayout.addComponent(resource, 0, 3);
		gridLayout.setComponentAlignment(resource, Alignment.MIDDLE_CENTER);
		resourceLabel = new Label();
		resourceLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(resourceLabel, 1, 3);

		Label operator = new Label(StringConstants.OPERATION_USER);
		operator.addStyleName("crm-control-label");
		gridLayout.addComponent(operator, 0, 4);
		gridLayout.setComponentAlignment(operator, Alignment.MIDDLE_CENTER);
		operatorLabel = new Label();
		operatorLabel.addStyleName("crm-form-control");
		gridLayout.addComponent(operatorLabel, 1, 4);

		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(5);
		table.setWidth("100%");
		// Right
		mainLayout.addComponent(table);
		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("fileDescription", StringConstants.File_Description);
		table.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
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
					FileDownloader fileDownloader = new FileDownloader(
							new StreamResource(context.getBean(FtpSource.class, newName), oldname));
					fileDownloader.extend(downloadButton);
				});
				operationLayout.addComponents(downloadButton);
				return operationLayout;
			}
		});
		table.setVisibleColumns("fileName", "fileDescription", "upLoadUser", "action");
	}

	public void initBrowseData(ContractShipmentEvent contractShipmentEvent) {

		if (contractShipmentEvent.getEventId() != null)
			eventTypeLabel.setValue(contractShipmentEvent.getEventId().getName());
		if (contractShipmentEvent.getEventName() != null)
			EventNameLabel.setValue(contractShipmentEvent.getEventName());
		if (contractShipmentEvent.getEventTime() != null)
			EventTimeLabel.setValue(contractShipmentEvent.getEventTime().toString());
		if (contractShipmentEvent.getContractresource() != null)
			resourceLabel.setValue(contractShipmentEvent.getContractresource().getResourceRef());
		if (contractShipmentEvent.getCreateBy() != null)
			operatorLabel.setValue(contractShipmentEvent.getCreateBy().getLastname()
					+ contractShipmentEvent.getCreateBy().getFirstname());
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
