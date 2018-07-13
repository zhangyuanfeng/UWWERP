package com.bpt.activiti.view;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferDetail;
import com.bpt.entity.BLTransferMapping;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.User;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BLTransferDetailService;
import com.bpt.service.BLTransferMappingService;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FtpService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.util.ERPPanel;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ConfirmBLTransferView extends CustomComponent {
	@Autowired
	private BLTransferDetailService bLTransferDetailService;
	@Autowired
	private BLTransferMappingService blTransferMappingService;
	@Autowired
	private BLResourceMappingService blResourceMappingService;
	@Autowired
	private BLMappingService blMappingService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private FtpService ftpService;

	private Label transferRefValue;
	private Label contractRefValue;
	private Label operationUserValue;
	private Label finaceUserValue;
	private Label statusValue;
	private Label sendDateValue;
	private Label transferTypeValue;
	private Label dhlNoValue;
	private Label notesValue;
	private Label counterPartyValue;

	private SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd");
	private BeanItemContainer<BLTransferDetail> container;
	private BeanItemContainer<BLTransferMapping> blTransferMappingContainer;

	public void initData(BLTransfer bLTransfer) {
		transferRefValue.setValue(bLTransfer.getTransferRef());

		if (bLTransfer.getOperationUser() != null) {
			User user = bLTransfer.getOperationUser();
			operationUserValue.setValue(user.getLastname() + user.getFirstname());
		} else
			operationUserValue.setValue("");

		if (bLTransfer.getFinaceUser() != null) {
			User user = bLTransfer.getFinaceUser();
			finaceUserValue.setValue(user.getLastname() + user.getFirstname());
		} else
			finaceUserValue.setValue("");

		if (bLTransfer.getStatus() != null)
			statusValue.setValue(bLTransfer.getStatus().getName());
		else
			statusValue.setValue("");

		if (bLTransfer.getSendDate() != null) {
			SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd");
			sendDateValue.setValue(formater.format(bLTransfer.getSendDate()));
		} else
			sendDateValue.setValue("");

		if (bLTransfer.getTransferType() != null)
			transferTypeValue.setValue(bLTransfer.getTransferType().getName());
		else
			transferTypeValue.setValue("");

		if (bLTransfer.getContract() != null && bLTransfer.getContract().getCounterpartyId() != null) {
			counterPartyValue.setValue(bLTransfer.getContract().getCounterpartyId().getCompanyCode());
		} else {
			counterPartyValue.setValue("");
		}

		if (bLTransfer.getDhlNo() != null)
			dhlNoValue.setValue(bLTransfer.getDhlNo());
		else
			dhlNoValue.setValue("");

		notesValue.setValue(StringUtils.ObjectToString(bLTransfer.getNotes()));

		Item vnEvent = ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem();

		blTransferMappingContainer.removeAllItems();
		List<BLTransferMapping> maps = blTransferMappingService.findByBLTransferMapping(bLTransfer);
		
		Set<String> resourceNoSet = new HashSet<String>();
		
		for (BLTransferMapping map : maps) {
			List<Ladingbill> blList = blMappingService.findByParentBL(map.getLadingBillId());
			if(blList.size()>0){
				Ladingbill sellbl = blList.get(0);
				BLResourceMapping bl = blResourceMappingService.findByLadingbill(sellbl);
				if (bl != null && bl.getContractResource() != null) {
					map.setCommodity(commodityService.findById(bl.getContractResource().getCommodityId()));

					List<ContractShipmentEvent> mvList = contractShipmentEventService
							.findByContractresourceAndEventId(bl.getContractResource(), vnEvent);
					if (!ObjectUtils.isEmpty(mvList))
						for (ContractShipmentEvent event : mvList) {
							if (map.getVessel() == null && event.getVessel() != null) {
								map.setVessel(event.getVessel());
							}
						}
					resourceNoSet.add(bl.getContractResource().getContract().getContractId());
					
					if (bl.getContractResource().getContract().getCounterpartyId() != null) {
						counterPartyValue.setValue(bl.getContractResource().getContract().getCounterpartyId().getCompanyCode());
					} else {
						counterPartyValue.setValue("");
					}
				}
			}
			blTransferMappingContainer.addItem(map);
		}

		StringJoiner resourceJoiner = new StringJoiner("/");
		resourceNoSet.forEach(resourceJoiner::add);
		contractRefValue.setValue(resourceJoiner.toString());
		container.addAll(bLTransferDetailService.findByBLTransfer(bLTransfer));
	}

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		Panel panel = new Panel();
		setCompositionRoot(panel);
		panel.addStyleName("erp-p-0 erp-nobackground erp-noshadow erp-noborder");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("1200px");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		// 输入组件
		ERPPanel infoPanel = new ERPPanel();
		infoPanel.setHeader(StringConstants.BLTransfer);
		mainLayout.addComponent(infoPanel);

		GridLayout gridLayout = buildGridLayout();
		infoPanel.addBodyContent(gridLayout);

		Table laindTable = buildLaindTable();
		mainLayout.addComponents(laindTable);

		Table table = buildTable();
		mainLayout.addComponents(table);
	}

	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(4, 8);
		gridLayout.setWidth("100%");
		gridLayout.addStyleName("erp-form-view");

		// 编号
		Label transferRefLabel = new Label(StringConstants.BLTRANSFER_REF);
		transferRefLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(transferRefLabel, 0, 0);

		transferRefValue = new Label();
		transferRefValue.addStyleName("erp-form-control");
		gridLayout.addComponent(transferRefValue, 1, 0);

		// 合同号
		Label contractRefLabel = new Label(StringConstants.CONTRACT_REF);
		contractRefLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(contractRefLabel, 2, 0);

		contractRefValue = new Label();
		contractRefValue.addStyleName("erp-form-control");
		gridLayout.addComponent(contractRefValue, 3, 0);

		// 操作人员
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		operationUserLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(operationUserLabel, 0, 1);

		operationUserValue = new Label();
		operationUserValue.addStyleName("erp-form-control");
		gridLayout.addComponent(operationUserValue, 1, 1);

		// 操作人员
		Label finaceUserLabel = new Label(StringConstants.FINACE_USER);
		finaceUserLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(finaceUserLabel, 2, 1);

		finaceUserValue = new Label();
		finaceUserValue.addStyleName("erp-form-control");
		gridLayout.addComponent(finaceUserValue, 3, 1);

		// 状态
		Label statusLabel = new Label(StringConstants.STATUS);
		statusLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(statusLabel, 0, 2);

		statusValue = new Label();
		statusValue.addStyleName("erp-form-control");
		gridLayout.addComponent(statusValue, 1, 2);

		// 发送日期
		Label sendDateLabel = new Label(StringConstants.SEND_DATE);
		sendDateLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(sendDateLabel, 2, 2);

		sendDateValue = new Label();
		sendDateValue.addStyleName("erp-form-control");
		gridLayout.addComponent(sendDateValue, 3, 2);

		// 类型
		Label transferTypeLabel = new Label(StringConstants.TRANSFER_TYPE);
		transferTypeLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(transferTypeLabel, 0, 3);

		transferTypeValue = new Label();
		transferTypeValue.addStyleName("erp-form-control");
		gridLayout.addComponent(transferTypeValue, 1, 3);

		// dhl_no
		Label dhlNoLabel = new Label(StringConstants.DHL_NO);
		dhlNoLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(dhlNoLabel, 2, 3);

		dhlNoValue = new Label();
		dhlNoValue.addStyleName("erp-form-control");
		gridLayout.addComponent(dhlNoValue, 3, 3);

		// counterparty
		Label counterPartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counterPartyLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(counterPartyLabel, 0, 4);

		counterPartyValue = new Label();
		counterPartyValue.addStyleName("erp-form-control");
		gridLayout.addComponent(counterPartyValue, 1, 4, 3, 4);

		// notes
		Label notesLabel = new Label(StringConstants.Notes);
		notesLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(notesLabel, 0, 5);

		notesValue = new Label();
		notesValue.addStyleName("erp-form-control");
		gridLayout.addComponent(notesValue, 1, 5, 3, 5);

		return gridLayout;
	}

	private Table buildTable() {
		Table table = new Table();
		table.setWidth("100%");
		table.setPageLength(5);
		table.addStyleName("erp-table erp-table-striped");

		container = new BeanItemContainer<>(BLTransferDetail.class);
		table.setContainerDataSource(container);
		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferDetail bLTransferDetail = (BLTransferDetail) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();
				Button download = new Button(StringConstants.DOWNLOAD);
				download.addStyleName("link");
				operationLayout.addComponent(download);

				ContractEventFile contractEventFile = bLTransferDetail.getContractEventFile();
				// 为组件绑定下载事件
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
				fileDownloader.extend(download);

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
		table.addGeneratedColumn("fileName", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferDetail bLTransferDetail = (BLTransferDetail) itemId;
				if (bLTransferDetail.getContractEventFile().getFileName() == null)
					return null;
				return new Label(bLTransferDetail.getContractEventFile().getFileName());
			}
		});
		table.addGeneratedColumn("fileDescription", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferDetail bLTransferDetail = (BLTransferDetail) itemId;
				if (bLTransferDetail.getContractEventFile().getFileDescription() == null)
					return null;
				return new Label(bLTransferDetail.getContractEventFile().getFileDescription());
			}
		});
		table.addGeneratedColumn("uploadTime", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferDetail bLTransferDetail = (BLTransferDetail) itemId;
				if (bLTransferDetail.getContractEventFile().getUploadTime() == null)
					return null;
				return new Label(formater.format(bLTransferDetail.getContractEventFile().getUploadTime()));
			}
		});

		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("fileDescription", StringConstants.DESCRIPTION);
		table.setColumnHeader("uploadTime", StringConstants.DATE);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.setVisibleColumns("fileName", "fileDescription", "uploadTime", "action");
		return table;
	}

	private Table buildLaindTable() {
		Table lbTable = new Table();
		lbTable.setWidth("100%");
		lbTable.setPageLength(5);
		lbTable.addStyleName("erp-table erp-table-striped");

		blTransferMappingContainer = new BeanItemContainer<>(BLTransferMapping.class);
		lbTable.setContainerDataSource(blTransferMappingContainer);

		lbTable.addGeneratedColumn("ladingBillRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				return new Label(blTransferMapping.getLadingBillId().getBlRef());
			}
		});

		lbTable.addGeneratedColumn("commodity", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getCommodity() == null)
					return null;
				else
					return new Label(blTransferMapping.getCommodity().getName());
			}
		});

		lbTable.addGeneratedColumn("vessel", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getVessel() == null)
					return null;
				else
					return new Label(blTransferMapping.getVessel().getName());
			}
		});

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		lbTable.addGeneratedColumn("issueDate", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getLadingBillId().getIssueDate() == null)
					return null;
				else
					return new Label(sdf.format(blTransferMapping.getLadingBillId().getIssueDate()));
			}
		});

		lbTable.addGeneratedColumn("weight", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getLadingBillId().getWeight() == null)
					return null;
				else
					return new Label(FormatUtil.formatBigDecimal(blTransferMapping.getLadingBillId().getWeight()));
			}
		});

		lbTable.addGeneratedColumn("dischargePort", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getLadingBillId().getDischargePort() == null)
					return null;
				else
					return new Label(blTransferMapping.getLadingBillId().getDischargePort().getName());
			}
		});

		lbTable.addGeneratedColumn("loadingPort", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getLadingBillId().getLoadingPort() == null)
					return null;
				else
					return new Label(blTransferMapping.getLadingBillId().getLoadingPort().getName());
			}
		});

		lbTable.setColumnHeader("ladingBillRef", StringConstants.LADING_BILL_REF);
		lbTable.setColumnHeader("commodity", StringConstants.COMMODITY);
		lbTable.setColumnHeader("vessel", StringConstants.Vessel);
		lbTable.setColumnHeader("issueDate", StringConstants.ISSUE_DATE);
		lbTable.setColumnHeader("weight", StringConstants.BL_WEIGHT);
		lbTable.setColumnHeader("dischargePort", StringConstants.BL_DISCHARGE_PORT);
		lbTable.setColumnHeader("loadingPort", StringConstants.LOADING_PORT);
		lbTable.setColumnHeader("action", StringConstants.ACTION);

		lbTable.setVisibleColumns("ladingBillRef", "commodity", "vessel", "issueDate", "weight", "dischargePort",
				"loadingPort");

		return lbTable;

	}

}
