package com.bpt.ui.view.physical.Contract.blpool;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLTransferDetail;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.service.ContractShipmentEventService;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SelectFileByCounterpartyWindow extends Window {

	@Autowired
	private ContractShipmentEventService contractShipmentEventService;

	private List<BLTransferDetail> bLTransferDetails;
	private List<ContractEventFile> selectedFiles = new ArrayList<>();
	private BeanItemContainer<ContractEventFile> container;
	private Button submit;

	private ApplyBLTransferWindow window;

	public SelectFileByCounterpartyWindow(ApplyBLTransferWindow applyBLTransferWindow) {
		window = applyBLTransferWindow;
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		initData();
	}

	private void initData() {
		// 根据合同查询出相关的合同事件
		Company counterpartyId = window.getCounterparty();
		bLTransferDetails = window.getbLTransferDetails();
		List<ContractShipmentEvent> contractShipmentEvents = 
				contractShipmentEventService.findByContractCounterpartyOrderById(counterpartyId);
		// 从事件中取出相关的附件
		Set<ContractEventFile> files = new HashSet<>();
		for (ContractShipmentEvent contractShipmentEvent : contractShipmentEvents) {
			files.addAll(contractShipmentEvent.getContractEventFileList());
		}
		container.addAll(files);
	}

	private void initEvent() {
		submit.addClickListener(e -> {
			window.addFile(selectedFiles);
			this.close();
		});
	}

	private void initUI() {
		setModal(true);
		center();
		setWidth("800px");
		setCaption(StringConstants.BLTransferFile);

		Panel panel = new Panel();
		setContent(panel);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		Table table = buildTable();

		mainLayout.addComponent(table);

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponents(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
	}

	private Table buildTable() {
		Table table = new Table();
		table.setWidth("100%");
		table.setPageLength(5);
		table.addStyleName("erp-table erp-table-striped");

		container = new BeanItemContainer<>(ContractEventFile.class);
		table.setContainerDataSource(container);

		table.addGeneratedColumn("select", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile file = (ContractEventFile) itemId;
				CheckBox checkBox = new CheckBox();

				if (check(file)) {
					// 如果已经添加过
					checkBox.setEnabled(false);
					checkBox.setValue(true);
				} else {
					// 如果没有添加过
					checkBox.addValueChangeListener(e -> {
						if (checkBox.getValue())
							selectedFiles.add(file);
						else
							selectedFiles.remove(file);
					});
				}
				return checkBox;
			}
		});

		table.setColumnHeader("select", "");
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("fileDescription", StringConstants.DESCRIPTION);
		table.setColumnHeader("uploadTime", StringConstants.DATE);

		table.setVisibleColumns("select", "fileName", "fileDescription", "uploadTime");
		return table;
	}

	private boolean check(ContractEventFile file) {
		for (BLTransferDetail bLTransferDetail : bLTransferDetails) {
			if (bLTransferDetail.getContractEventFile().getId().equals(file.getId())) {
				return true;
			}
		}
		return false;
	}
}
