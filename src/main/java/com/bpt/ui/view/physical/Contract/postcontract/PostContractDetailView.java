package com.bpt.ui.view.physical.Contract.postcontract;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FtpService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.MainDetail.ViewPriceComponentWindow;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.VerticalLayout;

/*
 * old contract 类型的contract添加资源的界面
 * 
 */

@SuppressWarnings("serial")
@SpringView(name = PostContractDetailView.POSTCONTRACTDETAIL_VIEW)
public class PostContractDetailView extends CustomComponent implements BaseView {

	public final static String POSTCONTRACTDETAIL_VIEW = "amendContractDetailView";

	private Label refName;
	private Label additionalRemarksLabel;
	private Label strategyLabel;
	private Label paymentTermsRemarksLabel;
	private Label ciqDueDateLabel;
	private Label offerConfirmationDate;
	private Label status;
	private Label offerCounterparty;
	private Label role;
	private Label contractDate;
	private Label contractType;
	private Label counterparty;
	private Label scounterparty;
	private Label trader;
	private Label costCenter;
	private Label operationUser;
	private Label icounterparty;
	private Label broker;
	private Label counterpartyRef;
	private Label paymentTerm;
	private Label regardCounterparty;
	private Label paymentDueDate;

	private Button addCommodityBtn;
	private Button submitBtn;
	private Button editBtn;

	private VerticalLayout resourceLayout;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private Upload upload;
	private Table table;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;

	private AddPostContractResourceWindow addAmendContractResourceWindow;

	private Contract contract;

	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;

	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;
	@Autowired
	private ResourcePriceQPService resourcePriceQPService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private CommodityService commodityService;
	
	@PostConstruct
	public void init() {
		initUI();
		initEvent();
	}

	public void initUI() {
		setSizeFull();
		Panel panel = new Panel();
		panel.setSizeFull();

		panel.addStyleName("erp-p-0 erp-nobackground erp-noshadow erp-noborder");

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		panel.setContent(mainLayout);

		// 合同信息显示布局
		ERPPanel mainPanel = buildMainInfo();
		mainLayout.addComponent(mainPanel);

		submitBtn = new Button(StringConstants.SUBMIT_CONTRACT);
		submitBtn.addStyleName("erp-btn erp-primary ");
		mainPanel.addHeaderComponents(submitBtn);

		editBtn = new Button(StringConstants.EDIT_CONTRACT);
		editBtn.addStyleName("erp-btn erp-primary ");
		mainPanel.addHeaderComponents(editBtn);

		// 添加资源按钮
		addCommodityBtn = new Button(StringConstants.ADD_COMMODITY);
		addCommodityBtn.addStyleName("erp-btn erp-primary ");
		mainPanel.addBottomComponents(addCommodityBtn, "left");

		// 上传文件布局
		VerticalLayout upLaodLayout = buildUpLoad();
		mainLayout.addComponent(upLaodLayout);

		// 资源显示布局
		resourceLayout = new VerticalLayout();
		mainLayout.addComponent(resourceLayout);

		setCompositionRoot(panel);

	}

	public VerticalLayout buildUpLoad() {
		VerticalLayout upLayout = new VerticalLayout();
		Label filename = new Label("Attachment upload");

		FtpFileReceiver receiver = new FtpFileReceiver();
		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");

		// upload.setEnabled(false);
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");

		// 配置文件列表
		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		table.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		table.setColumnHeader("action", StringConstants.ACTION);
		table.setPageLength(3);
		table.setWidth("100%");
		// 文件列表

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

				// Delete Button
				ConfirmButton deleteBtn = new ConfirmButton(FontAwesome.TRASH_O, StringConstants.CONFIRM_DELETE);
				deleteBtn.addClickListener(e -> {
					try {
						ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
					} catch (Exception e1) {
						NotificationUtil.error(e1.getMessage());
						return;
					}
					// 删除
					if (contractEventFile.getId() != null) {
						contractEventFileService.delete(contractEventFile);
					}
					contractEventFileList.remove(contractEventFile);
					contractEventFileContainer.removeAllItems();
					contractEventFileContainer.addAll(contractEventFileList);
					table.setPageLength(table.getItemIds().size());
				});
				operationLayout.addComponents(downloadButton, deleteBtn);

				// 只有草稿或者拒绝的合同状态能够删除附件，其他时候只能下载
				if (contractEventFile.getContractShipmentEvent().getContract().getStatusId()
						.getId() == ItemConstants.CONTRACT_STATUS_ContractDraft
						|| contractEventFile.getContractShipmentEvent().getContract().getStatusId()
								.getId() == ItemConstants.CONTRACT_STATUS_ContractRejected) {
					deleteBtn.setVisible(true);
				} else {
					deleteBtn.setVisible(false);
				}

				if (contractEventFile.getContractShipmentEvent().getContract().getStatusId()
						.getId() == ItemConstants.CONTRACT_STATUS_ContractPosted)
					deleteBtn.setVisible(false);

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

		table.setVisibleColumns("fileName", "upLoadUser", "uploadTime", "action");

		upLayout.addComponents(filename, upload, table);

		// 点击上传
		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {
				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setEventLinkType("Contract");
				contractEventFile.setUpLoadUser(getCurrentUser());
				contractEventFile.setEventLinkId(contract.getId());
				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {

					try {
						ftpService.storeFile("EventFile", receiver.getNewName(),
								new ByteArrayInputStream(receiver.getFos().toByteArray()));
						
						Item contractEvent = new Item();
						contractEvent.setId(ItemConstants.ITEM_CONTRACT);

						ContractShipmentEvent contractShipEvent = contractShipmentEventService
								.findByContractAndEventId(contract, contractEvent);
						contractEventFile.setContractShipmentEvent(contractShipEvent);
						contractEventFileList.clear();
						contractEventFileList.add(contractEventFile);
						contractShipmentEventService.save(contractShipEvent, contractEventFileList);
						contractEventFileContainer.removeAllItems();
						contractEventFileList.clear();
						contractEventFileList = contractEventFileService.findByContractShipmentEvent(contractShipEvent);
						contractEventFileContainer.addAll(contractEventFileList);
						table.setPageLength(table.getItemIds().size());
					} catch (Exception e) {
						NotificationUtil.error(e.getMessage());
						return;
					}					
				} else {
					NotificationUtil.error("Please select the correct file upload ");
				}

			}
		});
		return upLayout;

	}

	public void initEvent() {
		editBtn.addClickListener(e -> {
			EditPostContractWindow window = context.getBean(EditPostContractWindow.class);
			window.initData(contract);
			UI.getCurrent().addWindow(window);
		});

		addCommodityBtn.addClickListener(e -> {
			addAmendContractResourceWindow = context.getBean(AddPostContractResourceWindow.class);
			Contractresource resourceItem = new Contractresource();
			addAmendContractResourceWindow.setWidth("1000");
			resourceItem.setContract(contract);
			resourceItem.setQuantity(new BigDecimal(0));
			resourceItem.setTolerancePlus(new BigDecimal(10));
			resourceItem.setToleranceMinus(new BigDecimal(10));
			addAmendContractResourceWindow.initNewData(resourceItem);
			UI.getCurrent().addWindow(addAmendContractResourceWindow);
		});

		submitBtn.addClickListener(e -> {
			if (resourceLayout == null || resourceLayout.getComponentCount() == 0) {
				NotificationUtil.error("The Contract has no resources.");
				return;
			}

			if (contractType.getValue() == null) {
				NotificationUtil.error("Contract Type can not be null.");
				return;
			}

			if (paymentTerm.getValue() == null) {
				NotificationUtil.error("Payment Terms can not be null.");
				return;
			}

			// 判断资源是否有必填项未填
			if (!checkResource(contract)) {
				return;
			}

			// 合同状态直接改为confirm
			ContractStatus status = new ContractStatus();
			status.setId(ItemConstants.CONTRACT_STATUS_ContractConfirmed);
			contract.setStatusId(status);
			contractService.save(contract);
			// 刷新列表界面
			UI.getCurrent().getNavigator().navigateTo(PostContractView.POSTCONTRACT_VIEW);
			PostContractView view = (PostContractView) UI.getCurrent().getNavigator().getCurrentView();
			view.refresh();
		});

	}

	public void initData(Contract contract) {
		this.contract = contract;
		// 初始化主项信息
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		refName.setValue(contract.getContractId());

		if (contract.getRoleId() != null)
			role.setValue(contract.getRoleId().getName());

		status.setValue(contract.getStatusId().getStatusName());
		counterpartyRef.setValue(contract.getCounterpartyRef());

		offerCounterparty.setValue(null);
		if (contract.getOfferCounterparty() != null)
			offerCounterparty.setValue(contract.getOfferCounterparty().getCompanyCode());

		counterparty.setValue(null);
		if (contract.getCounterpartyId() != null)
			counterparty.setValue(contract.getCounterpartyId().getCompanyCode());

		scounterparty.setValue(null);
		if (contract.getShipCounterpartyId() != null)
			scounterparty.setValue(contract.getShipCounterpartyId().getCompanyCode());

		icounterparty.setValue(null);
		if (contract.getInvoiceCounterpartyId() != null)
			icounterparty.setValue(contract.getInvoiceCounterpartyId().getCompanyCode());

		regardCounterparty.setValue(null);
		if (contract.getRegardCounterpartyId() != null) {
			regardCounterparty.setValue(contract.getRegardCounterpartyId().getCompanyNameCn());

			if (StringUtils.isTrimEmpty(contract.getRegardCounterpartyId().getCompanyNameCn()))
				regardCounterparty.setValue(contract.getRegardCounterpartyId().getCompanyName());
		}

		broker.setValue(null);
		if (contract.getBroker() != null)
			broker.setValue(contract.getBroker().getCompanyCode());

		contractDate.setValue(null);
		if (contract.getContractDate() != null)
			contractDate.setValue(sdf.format(contract.getContractDate()));

		offerConfirmationDate.setValue(null);
		if (contract.getOfferConfirmationDate() != null)
			offerConfirmationDate.setValue(sdf.format(contract.getOfferConfirmationDate()));

		contractType.setValue(null);
		if (contract.getContractTypeId() != null)
			contractType.setValue(contract.getContractTypeId().getName());

		ciqDueDateLabel.setValue(null);
		if (contract.getCiqDueDate() != null)
			ciqDueDateLabel.setValue(contract.getCiqDueDate().toString());

		trader.setValue(null);
		if (contract.getTraderId() != null)
			trader.setValue(contract.getTraderId().getUserid());

		costCenter.setValue(null);
		if (contract.getCostCenter() != null)
			costCenter.setValue(contract.getCostCenter().getName());

		operationUser.setValue(null);
		if (contract.getOperationUserId() != null)
			operationUser.setValue(contract.getOperationUserId().getUserid());

		paymentDueDate.setValue(null);
		if (contract.getPaymentDueDate() != null) {
			String name = contract.getPaymentDueDate();
			String preName = name.substring(0, 2);
			String lastName = name.substring(2, name.length());
			;
			if (preName.equals("LD")) {
				paymentDueDate.setValue(lastName + " days after B/L Issue Date");
			} else if (preName.equals("CD")) {
				paymentDueDate.setValue(lastName + " days after Contract Date");
			} else if (preName.equals("DD")) {
				paymentDueDate.setValue("Determine the date " + lastName);
			}
		}

		paymentTerm.setValue(null);
		if (contract.getPaymentTermId() != null)
			paymentTerm.setValue(contract.getPaymentTermId().getName());

		paymentTermsRemarksLabel.setValue(null);
		if (contract.getPaymentTermsRemarks() != null)
			paymentTermsRemarksLabel.setValue(contract.getPaymentTermsRemarks());

		strategyLabel.setValue(null);
		if (contract.getStrategy() != null)
			strategyLabel.setValue(contract.getStrategy());

		additionalRemarksLabel.setValue(null);
		if (contract.getAdditionalRemarks() != null)
			additionalRemarksLabel.setValue(contract.getAdditionalRemarks());

		Item contractEvent = new Item();
		contractEvent.setId(ItemConstants.ITEM_CONTRACT);

		ContractShipmentEvent contractShipmentEvent = contractShipmentEventService.findByContractAndEventId(contract,
				contractEvent);

		contractEventFileList.clear();

		if (contractShipmentEvent != null && contractShipmentEvent.getContractEventFileList() != null) {
			for (ContractEventFile contractEventFile : contractShipmentEvent.getContractEventFileList()) {
				contractEventFileList.add(contractEventFile);
			}
			contractEventFileContainer.removeAllItems();
			contractEventFileContainer.addAll(contractEventFileList);
		} else {
			contractEventFileContainer.removeAllItems();
		}

		table.setPageLength(table.getItemIds().size());

		initResource(contract);
	}

	public void initResource(Contract contract) {
		// 初始化子项资源
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		resourceLayout.removeAllComponents();
		if (resourceList.size() > 0) {
			int i = 1;
			for (Contractresource resourceItem : resourceList) {
				SimpleDateFormat sdfhms = new SimpleDateFormat("yyyy-MM-dd");
				// 自定义容器
				ERPPanel commodityInfoPanel = new ERPPanel();
				// commodityInfoPanel.addStyleName("erp-mr-10");
				if (contract.getRoleId() != null && contract.getRoleId().getName().equals("Seller")) {
					StringBuffer sb = new StringBuffer();
					sb.append("Batch").append(i).append(":").append(resourceItem.getResourceRef())
							.append(" ResourceID: <").append(resourceItem.getCounterpartyResource() == null ? ""
									: resourceItem.getCounterpartyResource().getResourceRef())
							.append(">");

					commodityInfoPanel.setHeader(sb.toString());
				} else
					commodityInfoPanel.setHeader("Resource" + i + ": " + resourceItem.getResourceRef());
				resourceLayout.addComponent(commodityInfoPanel);

				// gridview
				GridLayout commodityInfo = new GridLayout(4, 20);
				commodityInfo.addStyleName("erp-form-view");
				commodityInfo.setWidth("100%");
				// commodityInfo.setSpacing(true);
				commodityInfoPanel.addBodyContent(commodityInfo);

				// ************* Line 1 *****************
				Label Commodity = new Label(StringConstants.COMMODITY);
				Commodity.addStyleName("erp-control-label");
				Label CommodityValue = new Label();
				Commodity commodity = commodityService.findById(resourceItem.getCommodityId());
				if (commodity != null && commodity.getGroup() != null)
					CommodityValue.setValue(commodity.getGroup().getName());
				CommodityValue.addStyleName("erp-form-control");

				Label Brand = new Label(StringConstants.Brand);
				Brand.addStyleName("erp-control-label");
				Label BrandValue = new Label();
				if (commodity != null)
					BrandValue.setValue(commodity.getName());
				BrandValue.addStyleName("erp-form-control");

				// ************* Line 2 *****************
				Label Quantity = new Label(StringConstants.QUANTITY);
				Quantity.addStyleName("erp-control-label");
				Label QuantityValue = new Label(resourceItem.getQuantity().toString());
				QuantityValue.addStyleName("erp-form-control");
				Label Tolerance = new Label("+" + resourceItem.getTolerancePlus().toString() + "%/-"
						+ resourceItem.getToleranceMinus().toString() + "%");
				Tolerance.addStyleName("erp-form-control");

				// ************* Line 3 *****************
				Label unitform = new Label(StringConstants.Unit);
				unitform.addStyleName("erp-control-label");
				Label unit = new Label(resourceItem.getUint() == null ? "" : resourceItem.getUint().getName());
				unit.addStyleName("erp-form-control");

				Label currency = new Label(StringConstants.Currency);
				currency.addStyleName("erp-control-label");
				Label cuurencyValue = new Label(
						resourceItem.getCurrency() == null ? "" : resourceItem.getCurrency().getName());
				cuurencyValue.addStyleName("erp-form-control");

				// ************* Line 4 *****************

				Label priceshortform = new Label(StringConstants.Price_Short_Form);
				priceshortform.addStyleName("erp-control-label");
				Label priceshortformValue = new Label(resourceItem.getPriceDetail());
				priceshortformValue.addStyleName("erp-form-control");

				// ************* Line 5 *****************
				Label priceformula = new Label(StringConstants.Price_Detail);
				priceformula.addStyleName("erp-control-label");
				Label priceformulaValue = new Label(resourceItem.getPriceFormula());
				priceformulaValue.addStyleName("erp-form-control");

				// ************* Line 6 *****************
				// Laycan Start Date
				Label laycanStartDateLabel = new Label(StringConstants.Laycan_Start_Date);
				laycanStartDateLabel.addStyleName("erp-control-label");

				Label laycanStartDateValue;
				if (resourceItem.getLaycanStartDate() != null)
					laycanStartDateValue = new Label(sdfhms.format(resourceItem.getLaycanStartDate()));
				else
					laycanStartDateValue = new Label();
				laycanStartDateValue.addStyleName("erp-form-control");

				// Laycan End Date
				Label laycanEndDateLabel = new Label(StringConstants.Laycan_End_Date);
				laycanEndDateLabel.addStyleName("erp-control-label");
				Label laycanEndDateValue;
				if (resourceItem.getLaycanEndDate() != null)
					laycanEndDateValue = new Label(sdfhms.format(resourceItem.getLaycanEndDate()));
				else
					laycanEndDateValue = new Label();
				laycanEndDateValue.addStyleName("erp-form-control");

				// ************* Line 7 *****************
				// Load Port
				Label loadPortLabel = new Label(StringConstants.Load_Port);
				loadPortLabel.addStyleName("erp-control-label");
				Label loadPortValue = new Label(
						resourceItem.getLoadPort() == null ? "" : resourceItem.getLoadPort().getName());
				loadPortValue.addStyleName("erp-form-control");

				// Discharging Port
				Label dischargingPortLabel = new Label(StringConstants.Discharging_Port);
				dischargingPortLabel.addStyleName("erp-control-label");
				Label dischargingPortValue = new Label(
						resourceItem.getDischargingPort() == null ? "" : resourceItem.getDischargingPort().getName());
				dischargingPortValue.addStyleName("erp-form-control");

				// ************* Line 8 *****************
				// Incoterms
				Label incotermsLabel = new Label(StringConstants.Incoterms);
				incotermsLabel.addStyleName("erp-control-label");
				Label incotermsValue = new Label(
						resourceItem.getIncoterms() == null ? "" : resourceItem.getIncoterms().getName());
				incotermsValue.addStyleName("erp-form-control");
				incotermsValue.setWidth("100%");

				// Settlement
				Label settlementLabel = new Label(StringConstants.Weight_Settlement);
				settlementLabel.addStyleName("erp-control-label");
				Label settlementValue = new Label(
						resourceItem.getSettlement() == null ? "" : resourceItem.getSettlement().getName());
				settlementValue.addStyleName("erp-form-control");
				settlementValue.setWidth("100%");

				Label priceUintLabel = new Label(StringConstants.Unit_Settlement);
				priceUintLabel.addStyleName("erp-control-label");
				Label priceUintValue = new Label(
						resourceItem.getPriceUint() == null ? "" : resourceItem.getPriceUint().getName());
				priceUintValue.addStyleName("erp-form-control");
				priceUintValue.setWidth("100%");

				Label feSettlementLabel = new Label(StringConstants.Fe_Settlement);
				feSettlementLabel.addStyleName("erp-control-label");
				Label feSettlementValue = new Label(
						resourceItem.getFeSettlement() == null ? "" : resourceItem.getFeSettlement().getName());
				feSettlementValue.addStyleName("erp-form-control");
				feSettlementValue.setWidth("100%");

				Label chemicalSettlementLabel = new Label(StringConstants.Chemical_Settlement);
				chemicalSettlementLabel.addStyleName("erp-control-label");
				Label chemicalSettlementValue = new Label(resourceItem.getChemicalSettlement() == null ? ""
						: resourceItem.getChemicalSettlement().getName());
				chemicalSettlementValue.addStyleName("erp-form-control");
				chemicalSettlementValue.setWidth("100%");

				// ************* Line 10 *****************
				// Floor Price Applicable:
				Label isFloorPriceLabel = new Label(StringConstants.Floor_Price_Applicable);
				isFloorPriceLabel.addStyleName("erp-control-label");
				CheckBox isFloorPriceValue = new CheckBox();
				isFloorPriceValue.setEnabled(false);
				isFloorPriceValue.addStyleName("erp-checkbox");
				isFloorPriceValue.setWidth("100%");
				isFloorPriceValue
						.setValue(resourceItem.getIsFloorPrice() == null ? false : resourceItem.getIsFloorPrice());

				// ************* Line 11 *****************
				// Floor Price Details
				Label floorPriceDetailsLabel = new Label(StringConstants.Floor_Price_Details);
				floorPriceDetailsLabel.addStyleName("erp-control-label");
				Label floorPriceDetailsValue = new Label(
						resourceItem.getFloorPriceDetails() == null ? "" : resourceItem.getFloorPriceDetails());
				floorPriceDetailsValue.addStyleName("erp-form-control");
				floorPriceDetailsValue.setWidth("100%");

				// ************* Line 12 *****************
				// Notes
				Label memoLabel = new Label(StringConstants.Notes);
				memoLabel.addStyleName("erp-control-label");
				Label memoValue = new Label(resourceItem.getMemo() == null ? "" : resourceItem.getMemo());
				memoValue.addStyleName("erp-form-control");
				memoValue.setWidth("100%");

				// Turntime
				Label turntimeLabel = new Label(StringConstants.Turntime);
				turntimeLabel.addStyleName("erp-control-label");
				Label turntimeValue = new Label(resourceItem.getTurntime() == null ? "" : resourceItem.getTurntime());
				turntimeLabel.addStyleName("erp-form-control");

				// Demurrage Rate
				Label demurrageRateLabel = new Label(StringConstants.Demurrage_Rate);
				demurrageRateLabel.addStyleName("erp-control-label");
				Label demurrageRateValue = new Label(
						resourceItem.getDemurrageRate() == null ? "" : resourceItem.getDemurrageRate().toString());
				demurrageRateLabel.addStyleName("erp-form-control");

				// Latest shipment Date
				Label latestShipmentDateLabel = new Label(StringConstants.Latest_shipment_Date);
				latestShipmentDateLabel.addStyleName("erp-control-label");
				Label latestShipmentDateValue;
				if (resourceItem.getLatestShipmentDate() != null)
					latestShipmentDateValue = new Label(sdfhms.format(resourceItem.getLatestShipmentDate()));
				else
					latestShipmentDateValue = new Label();
				latestShipmentDateValue.addStyleName("erp-form-control");

				// Latest Arrival Date
				Label latestArrivalPeriodDateLabel = new Label(StringConstants.Latest_Arrival_Date);
				latestArrivalPeriodDateLabel.addStyleName("erp-control-label");
				Label latestArrivalPeriodDateValue;
				if (resourceItem.getLatestArrivalPeriodDate() != null)
					latestArrivalPeriodDateValue = new Label(sdfhms.format(resourceItem.getLatestArrivalPeriodDate()));
				else
					latestArrivalPeriodDateValue = new Label();
				latestArrivalPeriodDateValue.addStyleName("erp-form-control");

				/*
				 * // latestLcDate Label latestLcDateLabel = new
				 * Label(StringConstants.LATEST_LC_DATE);
				 * latestLcDateLabel.addStyleName("erp-control-label"); Label
				 * latestLcDateValue; if (resourceItem.getLatestLcDate() ==
				 * null) { latestLcDateValue = new Label(); } else {
				 * latestLcDateValue = new
				 * Label(sdfhms.format(resourceItem.getLatestLcDate())); }
				 * latestLcDateValue.addStyleName("erp-form-control");
				 */

				// latestLcDateDesc
				Label latestLcDateDescLabel = new Label(StringConstants.LATEST_LC_DATE_DESC);
				latestLcDateDescLabel.addStyleName("erp-control-label");
				Label latestLcDateDescValue = new Label(
						resourceItem.getLatestLcDateDesc() == null ? "" : resourceItem.getLatestLcDateDesc());
				latestLcDateDescValue.addStyleName("erp-form-control");

				/*
				 * // latestCiqDate Label latestCiqDateLabel = new
				 * Label(StringConstants.LATEST_CIQ_DATE);
				 * latestCiqDateLabel.addStyleName("erp-control-label"); Label
				 * latestCiqDateValue; if (resourceItem.getLatestCiqDate() ==
				 * null) { latestCiqDateValue = new Label(); } else {
				 * latestCiqDateValue = new
				 * Label(sdfhms.format(resourceItem.getLatestCiqDate())); }
				 * latestCiqDateValue.addStyleName("erp-form-control");
				 */

				// latestCiqDateDesc
				Label latestCiqDateDescLabel = new Label(StringConstants.LATEST_CIQ_DATE_DESC);
				latestCiqDateDescLabel.addStyleName("erp-control-label");
				Label latestCiqDateDescValue = new Label(
						resourceItem.getLatestCiqDateDesc() == null ? "" : resourceItem.getLatestCiqDateDesc());
				latestCiqDateDescValue.addStyleName("erp-form-control");

				// preInsurance
				Label preInsuranceLabel = new Label(StringConstants.PRE_INSURANCE);
				preInsuranceLabel.addStyleName("erp-control-label");

				Label preInsuranceGroupValue = new Label();
				preInsuranceGroupValue.addStyleName("erp-form-control");
				if (resourceItem.getPreInsurance() != null && !resourceItem.getPreInsurance().equals("")) {
					if (resourceItem.getPreInsurance().equals("Yes")) {
						preInsuranceGroupValue.setValue("Yes");
					} else if (resourceItem.getPreInsurance().equals("No")) {
						preInsuranceGroupValue.setValue("No");
					}
				}

				commodityInfo.addComponent(Commodity, 0, 0);
				commodityInfo.addComponent(CommodityValue, 1, 0);
				commodityInfo.addComponent(Brand, 2, 0);
				commodityInfo.addComponent(BrandValue, 3, 0);
				commodityInfo.addComponent(Quantity, 0, 1);
				commodityInfo.addComponent(QuantityValue, 1, 1);
				commodityInfo.addComponent(Tolerance, 2, 1, 3, 1);
				commodityInfo.addComponent(unitform, 0, 2);
				commodityInfo.addComponent(unit, 1, 2);
				commodityInfo.addComponent(currency, 2, 2);
				commodityInfo.addComponent(cuurencyValue, 3, 2);
				commodityInfo.addComponent(priceshortform, 0, 3);
				commodityInfo.addComponent(priceshortformValue, 1, 3, 3, 3);
				commodityInfo.addComponent(priceformula, 0, 4);
				commodityInfo.addComponent(priceformulaValue, 1, 4, 3, 4);
				commodityInfo.addComponent(laycanStartDateLabel, 0, 5);
				commodityInfo.addComponent(laycanStartDateValue, 1, 5);
				commodityInfo.addComponent(laycanEndDateLabel, 2, 5);
				commodityInfo.addComponent(laycanEndDateValue, 3, 5);
				commodityInfo.addComponent(loadPortLabel, 0, 6);
				commodityInfo.addComponent(loadPortValue, 1, 6);
				commodityInfo.addComponent(latestShipmentDateLabel, 2, 6);
				commodityInfo.addComponent(latestShipmentDateValue, 3, 6);
				// commodityInfo.addComponent(loadStartDateValueLabel, 0, 9);
				// commodityInfo.addComponent(loadStartDateValue, 1, 9);
				// commodityInfo.addComponent(loadEndDateValueLabel, 2, 9);
				// commodityInfo.addComponent(loadEndDateValue, 3, 9);
				commodityInfo.addComponent(dischargingPortLabel, 0, 7);
				commodityInfo.addComponent(dischargingPortValue, 1, 7);
				// commodityInfo.addComponent(dischargeEndDateValueLabel, 2,
				// 10);
				// commodityInfo.addComponent(dischargeEndDateValue, 3, 10);
				commodityInfo.addComponent(latestArrivalPeriodDateLabel, 2, 7);
				commodityInfo.addComponent(latestArrivalPeriodDateValue, 3, 7);
				commodityInfo.addComponent(incotermsLabel, 0, 8);
				commodityInfo.addComponent(incotermsValue, 1, 8);
				commodityInfo.addComponent(settlementLabel, 0, 9);
				commodityInfo.addComponent(settlementValue, 1, 9);
				commodityInfo.addComponent(priceUintLabel, 2, 9);
				commodityInfo.addComponent(priceUintValue, 3, 9);
				commodityInfo.addComponent(feSettlementLabel, 0, 10);
				commodityInfo.addComponent(feSettlementValue, 1, 10);
				commodityInfo.addComponent(chemicalSettlementLabel, 2, 10);
				commodityInfo.addComponent(chemicalSettlementValue, 3, 10);
				commodityInfo.addComponent(isFloorPriceLabel, 0, 11);
				commodityInfo.addComponent(isFloorPriceValue, 1, 11, 3, 11);
				commodityInfo.addComponent(floorPriceDetailsLabel, 0, 12);
				commodityInfo.addComponent(floorPriceDetailsValue, 1, 12, 3, 12);
				commodityInfo.addComponent(memoLabel, 0, 13);
				commodityInfo.addComponent(memoValue, 1, 13, 3, 13);
				commodityInfo.addComponent(turntimeLabel, 0, 14);
				commodityInfo.addComponent(turntimeValue, 1, 14);
				commodityInfo.addComponent(demurrageRateLabel, 2, 14);
				commodityInfo.addComponent(demurrageRateValue, 3, 14);

				/*
				 * commodityInfo.addComponent(latestLcDateLabel, 0, 15);
				 * commodityInfo.addComponent(latestLcDateValue, 1, 15, 3, 15);
				 */
				commodityInfo.addComponent(latestLcDateDescLabel, 0, 15);
				commodityInfo.addComponent(latestLcDateDescValue, 1, 15, 3, 15);
				/*
				 * commodityInfo.addComponent(latestCiqDateLabel, 0, 17);
				 * commodityInfo.addComponent(latestCiqDateValue, 1, 17, 3, 17);
				 */
				commodityInfo.addComponent(latestCiqDateDescLabel, 0, 16);
				commodityInfo.addComponent(latestCiqDateDescValue, 1, 16, 3, 16);
				if (resourceItem.getContract().getRoleId().getId() == 2) {
					commodityInfo.addComponent(preInsuranceLabel, 0, 17);
					commodityInfo.addComponent(preInsuranceGroupValue, 1, 17);
				}

				Table provisionalPriceTable = new Table();
				provisionalPriceTable.addStyleName("erp-table erp-table-striped");
				provisionalPriceTable.setCaption("Provisional Price");
				provisionalPriceTable.setWidth("90%");
				BeanItemContainer<ContractResourcePrice> provisionalPriceContainer = new BeanItemContainer<ContractResourcePrice>(
						ContractResourcePrice.class);
				provisionalPriceTable.setContainerDataSource(provisionalPriceContainer);

				Item provisionalPriceType = new Item();
				provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
				provisionalPriceContainer.addAll(contractresourcePriceService
						.findByContractResourceAndPriceType(resourceItem, provisionalPriceType));
				provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());

				provisionalPriceTable.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
				provisionalPriceTable.setColumnHeader("componentDetail", StringConstants.Detail);
				provisionalPriceTable.setColumnHeader("uom", StringConstants.UOM);
				provisionalPriceTable.setColumnHeader("precision", StringConstants.PRECISION);
				provisionalPriceTable.setColumnHeader("action", StringConstants.ACTION);

				provisionalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						if (elementData.getUomType() == null)
							return new Label();
						else
							return new Label(elementData.getUomType().getName());
					}
				});

				provisionalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						HorizontalLayout operationLayout = new HorizontalLayout();
						Button editButton = new Button("View");
						editButton.addClickListener(e -> {
							ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
							editPriceComponentWindow.initValue(elementData);
							editPriceComponentWindow.setWidth("1500");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						editButton.setStyleName("link");
						operationLayout.addComponents(editButton);

						return operationLayout;
					}
				});
				provisionalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
						"action");

				resourceLayout.addComponents(provisionalPriceTable);

				Table finalPriceTable = new Table();
				finalPriceTable.addStyleName("erp-table erp-table-striped");
				finalPriceTable.setCaption("Final Price");
				finalPriceTable.setWidth("90%");
				BeanItemContainer<ContractResourcePrice> finalPriceContainer = new BeanItemContainer<ContractResourcePrice>(
						ContractResourcePrice.class);
				finalPriceTable.setContainerDataSource(finalPriceContainer);
				finalPriceTable.setColumnHeader("componentName", "Component Name");
				finalPriceTable.setColumnHeader("componentDetail", "Detail");
				finalPriceTable.setColumnHeader("uom", "UOM");
				finalPriceTable.setColumnHeader("precision", "Precision");
				finalPriceTable.setColumnHeader("action", "Action");

				Item finalPriceType = new Item();
				finalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);
				finalPriceContainer.addAll(
						contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, finalPriceType));
				finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());

				finalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						if (elementData.getUomType() != null)
							return new Label(elementData.getUomType().getName());
						else
							return new Label();
					}
				});

				finalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						HorizontalLayout operationLayout = new HorizontalLayout();
						Button editButton = new Button("View");
						editButton.addClickListener(e -> {
							ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
							editPriceComponentWindow.initValue(elementData);
							editPriceComponentWindow.setWidth("1500");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						editButton.setStyleName("link");
						operationLayout.addComponents(editButton);

						return operationLayout;
					}
				});
				finalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision", "action");

				resourceLayout.addComponents(finalPriceTable);

				Button commEdit = new Button("Edit");
				commodityInfoPanel.addHeaderComponents(commEdit);
				commEdit.addStyleName("erp-btn erp-primary");
				commEdit.addClickListener(e -> {
					addAmendContractResourceWindow = context.getBean(AddPostContractResourceWindow.class);
					addAmendContractResourceWindow.initData(resourceItem);
					addAmendContractResourceWindow.setWidth("1000");
					UI.getCurrent().addWindow(addAmendContractResourceWindow);
				});

				ConfirmButton commDel = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
				commodityInfoPanel.addHeaderComponents(commDel);
				commDel.addStyleName("erp-btn erp-secondary");
				commDel.addClickListener(e -> {
					deleteContractResource(resourceItem);
				});

				i++;
			}

		}
	}

	public Boolean checkResource(Contract contract) {
		Boolean cheResource = true;
		List<Contractresource> contractresourceList = contractresourceService.findByContract(contract);
		if (contractresourceList.size() < 1) {
			return cheResource = true;
		} else {
			for (Contractresource contractresource : contractresourceList) {
				if (contractresource.getCommodityId() == null) {
					NotificationUtil.error("Commodity of the resource  number " + contractresource.getResourceRef()
							+ " can not be null");
					return cheResource = false;
				}
				if (contractresource.getQuantity() == null || contractresource.getQuantity().equals("")) {
					NotificationUtil.error("Quantity of the resource  number " + contractresource.getResourceRef()
							+ " can not be null");
					return cheResource = false;
				}
				if (contractresource.getUint() == null) {
					NotificationUtil.error(
							"Unit of the resource  number " + contractresource.getResourceRef() + " can not be null");
					return cheResource = false;
				}
				if (contractresource.getCurrency() == null) {
					NotificationUtil.error("Currency of the resource  number " + contractresource.getResourceRef()
							+ " can not be null");
					return cheResource = false;
				}
				if (contractresource.getLoadPort() == null) {
					NotificationUtil.error("Load Port of the resource  number " + contractresource.getResourceRef()
							+ "  can not be null");
					return cheResource = false;
				}
				if (contractresource.getDischargingPort() == null) {
					NotificationUtil.error("Discharging Port  of the resource  number "
							+ contractresource.getResourceRef() + " can not be null");
					return cheResource = false;
				}
				if (contractresource.getSettlement() == null) {

					NotificationUtil.error("Settlement of the resource  number " + contractresource.getResourceRef()
							+ " can not be null");
					return cheResource = false;
				}
				if (contractresource.getDemurrageRate().equals("")) {
					NotificationUtil.error("DemurrageRate of the resource  number " + contractresource.getResourceRef()
							+ " can not be null");
					return cheResource = false;
				}
			}
		}
		return cheResource;

	}

	public void refreshCommodity() {

		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		resourceLayout.removeAllComponents();
		if (resourceList.size() > 0) {
			int i = 1;
			for (Contractresource resourceItem : resourceList) {
				SimpleDateFormat sdfhms = new SimpleDateFormat("yyyy-MM-dd");

				// 自定义容器
				ERPPanel commodityInfoPanel = new ERPPanel();
				// commodityInfoPanel.addStyleName("erp-mr-10");
				if (contract.getRoleId() != null && contract.getRoleId().getName().equals("Seller")) {
					StringBuffer sb = new StringBuffer();
					sb.append("Batch").append(i).append(":").append(resourceItem.getResourceRef())
							.append(" ResourceID: <").append(resourceItem.getCounterpartyResource() == null ? ""
									: resourceItem.getCounterpartyResource().getResourceRef())
							.append(">");

					commodityInfoPanel.setHeader(sb.toString());
				} else
					commodityInfoPanel.setHeader("Resource" + i + ": " + resourceItem.getResourceRef());
				resourceLayout.addComponent(commodityInfoPanel);

				// gridview
				GridLayout commodityInfo = new GridLayout(4, 20);
				commodityInfo.addStyleName("erp-form-view");
				commodityInfo.setWidth("100%");
				// commodityInfo.setSpacing(true);
				commodityInfoPanel.addBodyContent(commodityInfo);

				// ************* Line 1 *****************
				Label Commodity = new Label(StringConstants.COMMODITY);
				Commodity.addStyleName("erp-control-label");
				Commodity commodity = commodityService.findById(resourceItem.getCommodityId());
				Label CommodityValue = new Label(
						resourceItem.getCommodityId() == null ? "" : commodity.getGroup().getName());
				CommodityValue.addStyleName("erp-form-control");

				Label Brand = new Label(StringConstants.Brand);
				Brand.addStyleName("erp-control-label");
				Label BrandValue = new Label(
						commodity == null ? "" : commodity.getName());
				BrandValue.addStyleName("erp-form-control");

				// ************* Line 2 *****************
				Label Quantity = new Label(StringConstants.QUANTITY);
				Quantity.addStyleName("erp-control-label");
				Label QuantityValue = new Label(resourceItem.getQuantity().toString());
				QuantityValue.addStyleName("erp-form-control");
				Label Tolerance = new Label("+" + resourceItem.getTolerancePlus() == null ? "0"
						: resourceItem.getTolerancePlus().toString() + "%/-" + resourceItem.getToleranceMinus() == null
								? "0" : resourceItem.getToleranceMinus().toString() + "%");
				Tolerance.addStyleName("erp-form-control");

				// ************* Line 3 *****************
				Label unitform = new Label(StringConstants.Unit);
				unitform.addStyleName("erp-control-label");
				Label unit = new Label(resourceItem.getUint() == null ? "" : resourceItem.getUint().getName());
				unit.addStyleName("erp-form-control");

				Label currency = new Label(StringConstants.Currency);
				currency.addStyleName("erp-control-label");
				Label cuurencyValue = new Label(
						resourceItem.getCurrency() == null ? "" : resourceItem.getCurrency().getName());
				cuurencyValue.addStyleName("erp-form-control");

				// ************* Line 4 *****************

				Label priceshortform = new Label(StringConstants.Price_Short_Form);
				priceshortform.addStyleName("erp-control-label");
				Label priceshortformValue = new Label(resourceItem.getPriceDetail());
				priceshortformValue.addStyleName("erp-form-control");

				// ************* Line 5 *****************
				Label priceformula = new Label(StringConstants.Price_Details);
				priceformula.addStyleName("erp-control-label");
				Label priceformulaValue = new Label(resourceItem.getPriceFormula());
				priceformulaValue.addStyleName("erp-form-control");

				// ************* Line 6 *****************
				// Laycan Start Date
				Label laycanStartDateLabel = new Label(StringConstants.Laycan_Start_Date);
				laycanStartDateLabel.addStyleName("erp-control-label");

				Label laycanStartDateValue;
				if (resourceItem.getLaycanStartDate() != null)
					laycanStartDateValue = new Label(sdfhms.format(resourceItem.getLaycanStartDate()));
				else
					laycanStartDateValue = new Label();
				laycanStartDateValue.addStyleName("erp-form-control");

				// Laycan End Date
				Label laycanEndDateLabel = new Label(StringConstants.Laycan_End_Date);
				laycanEndDateLabel.addStyleName("erp-control-label");
				Label laycanEndDateValue;
				if (resourceItem.getLaycanEndDate() != null)
					laycanEndDateValue = new Label(sdfhms.format(resourceItem.getLaycanEndDate()));
				else
					laycanEndDateValue = new Label();
				laycanEndDateValue.addStyleName("erp-form-control");

				// ************* Line 7 *****************
				// Load Port
				Label loadPortLabel = new Label(StringConstants.Load_Port);
				loadPortLabel.addStyleName("erp-control-label");
				Label loadPortValue = new Label(
						resourceItem.getLoadPort() == null ? "" : resourceItem.getLoadPort().getName());
				loadPortValue.addStyleName("erp-form-control");

				// Discharging Port
				Label dischargingPortLabel = new Label(StringConstants.Discharging_Port);
				dischargingPortLabel.addStyleName("erp-control-label");
				Label dischargingPortValue = new Label(
						resourceItem.getDischargingPort() == null ? "" : resourceItem.getDischargingPort().getName());
				dischargingPortValue.addStyleName("erp-form-control");

				// ************* Line 8 *****************
				// Incoterms
				Label incotermsLabel = new Label(StringConstants.Incoterms);
				incotermsLabel.addStyleName("erp-control-label");
				Label incotermsValue = new Label(
						resourceItem.getIncoterms() == null ? "" : resourceItem.getIncoterms().getName());
				incotermsValue.addStyleName("erp-form-control");
				incotermsValue.setWidth("100%");

				// Settlement
				Label settlementLabel = new Label(StringConstants.Weight_Settlement);
				settlementLabel.addStyleName("erp-control-label");
				Label settlementValue = new Label(
						resourceItem.getSettlement() == null ? "" : resourceItem.getSettlement().getName());
				settlementValue.addStyleName("erp-form-control");
				settlementValue.setWidth("100%");

				Label priceUintLabel = new Label(StringConstants.Unit_Settlement);
				priceUintLabel.addStyleName("erp-control-label");
				Label priceUintValue = new Label(
						resourceItem.getPriceUint() == null ? "" : resourceItem.getPriceUint().getName());
				priceUintValue.addStyleName("erp-form-control");
				priceUintValue.setWidth("100%");

				Label feSettlementLabel = new Label(StringConstants.Fe_Settlement);
				feSettlementLabel.addStyleName("erp-control-label");
				Label feSettlementValue = new Label(
						resourceItem.getFeSettlement() == null ? "" : resourceItem.getFeSettlement().getName());
				feSettlementValue.addStyleName("erp-form-control");
				feSettlementValue.setWidth("100%");

				Label chemicalSettlementLabel = new Label(StringConstants.Chemical_Settlement);
				chemicalSettlementLabel.addStyleName("erp-control-label");
				Label chemicalSettlementValue = new Label(resourceItem.getChemicalSettlement() == null ? ""
						: resourceItem.getChemicalSettlement().getName());
				chemicalSettlementValue.addStyleName("erp-form-control");
				chemicalSettlementValue.setWidth("100%");

				// ************* Line 10 *****************
				// Floor Price Applicable:
				Label isFloorPriceLabel = new Label(StringConstants.Floor_Price_Applicable);
				isFloorPriceLabel.addStyleName("erp-control-label");
				CheckBox isFloorPriceValue = new CheckBox();
				isFloorPriceValue.setEnabled(false);
				isFloorPriceValue.addStyleName("erp-checkbox");
				isFloorPriceValue.setWidth("100%");
				isFloorPriceValue
						.setValue(resourceItem.getIsFloorPrice() == null ? false : resourceItem.getIsFloorPrice());

				// ************* Line 11 *****************
				// Floor Price Details
				Label floorPriceDetailsLabel = new Label(StringConstants.Floor_Price_Details);
				floorPriceDetailsLabel.addStyleName("erp-control-label");
				Label floorPriceDetailsValue = new Label(
						resourceItem.getFloorPriceDetails() == null ? "" : resourceItem.getFloorPriceDetails());
				floorPriceDetailsValue.addStyleName("erp-form-control");
				floorPriceDetailsValue.setWidth("100%");

				// ************* Line 12 *****************
				// Notes
				Label memoLabel = new Label(StringConstants.Notes);
				memoLabel.addStyleName("erp-control-label");
				Label memoValue = new Label(resourceItem.getMemo() == null ? "" : resourceItem.getMemo());
				memoValue.addStyleName("erp-form-control");
				memoValue.setWidth("100%");

				// Turntime
				Label turntimeLabel = new Label(StringConstants.Turntime);
				turntimeLabel.addStyleName("erp-control-label");
				Label turntimeValue = new Label(resourceItem.getTurntime() == null ? "" : resourceItem.getTurntime());
				turntimeLabel.addStyleName("erp-form-control");

				// Demurrage Rate
				Label demurrageRateLabel = new Label(StringConstants.Demurrage_Rate);
				demurrageRateLabel.addStyleName("erp-control-label");
				Label demurrageRateValue = new Label(
						resourceItem.getDemurrageRate() == null ? "" : resourceItem.getDemurrageRate().toString());
				demurrageRateLabel.addStyleName("erp-form-control");

				// Latest shipment Date
				Label latestShipmentDateLabel = new Label(StringConstants.Latest_shipment_Date);
				latestShipmentDateLabel.addStyleName("erp-control-label");
				Label latestShipmentDateValue;
				if (resourceItem.getLatestShipmentDate() != null)
					latestShipmentDateValue = new Label(sdfhms.format(resourceItem.getLatestShipmentDate()));
				else
					latestShipmentDateValue = new Label();
				latestShipmentDateValue.addStyleName("erp-form-control");

				// Latest Arrival Date
				Label latestArrivalPeriodDateLabel = new Label(StringConstants.Latest_Arrival_Date);
				latestArrivalPeriodDateLabel.addStyleName("erp-control-label");
				Label latestArrivalPeriodDateValue;
				if (resourceItem.getLatestArrivalPeriodDate() != null)
					latestArrivalPeriodDateValue = new Label(sdfhms.format(resourceItem.getLatestArrivalPeriodDate()));
				else
					latestArrivalPeriodDateValue = new Label();
				latestArrivalPeriodDateValue.addStyleName("erp-form-control");

				// latestLcDate
				Label latestLcDateLabel = new Label(StringConstants.LATEST_LC_DATE);
				latestLcDateLabel.addStyleName("erp-control-label");
				Label latestLcDateValue;
				if (resourceItem.getLatestLcDate() == null) {
					latestLcDateValue = new Label();
				} else {
					latestLcDateValue = new Label(sdfhms.format(resourceItem.getLatestLcDate()));
				}
				latestLcDateValue.addStyleName("erp-form-control");

				// latestLcDateDesc
				Label latestLcDateDescLabel = new Label(StringConstants.LATEST_LC_DATE_DESC);
				latestLcDateDescLabel.addStyleName("erp-control-label");
				Label latestLcDateDescValue = new Label(
						resourceItem.getLatestLcDateDesc() == null ? "" : resourceItem.getLatestLcDateDesc());
				latestLcDateDescValue.addStyleName("erp-form-control");

				// latestCiqDate
				Label latestCiqDateLabel = new Label(StringConstants.LATEST_CIQ_DATE);
				latestCiqDateLabel.addStyleName("erp-control-label");
				Label latestCiqDateValue;
				if (resourceItem.getLatestCiqDate() == null) {
					latestCiqDateValue = new Label();
				} else {
					latestCiqDateValue = new Label(sdfhms.format(resourceItem.getLatestCiqDate()));
				}
				latestCiqDateValue.addStyleName("erp-form-control");

				// latestCiqDateDesc
				Label latestCiqDateDescLabel = new Label(StringConstants.LATEST_CIQ_DATE_DESC);
				latestCiqDateDescLabel.addStyleName("erp-control-label");
				Label latestCiqDateDescValue = new Label(
						resourceItem.getLatestCiqDateDesc() == null ? "" : resourceItem.getLatestCiqDateDesc());
				latestCiqDateDescValue.addStyleName("erp-form-control");

				// preInsurance
				Label preInsuranceLabel = new Label(StringConstants.PRE_INSURANCE);
				preInsuranceLabel.addStyleName("erp-control-label");

				Label preInsuranceGroupValue = new Label();
				preInsuranceGroupValue.addStyleName("erp-form-control");
				if (resourceItem.getPreInsurance() != null && !resourceItem.getPreInsurance().equals("")) {
					if (resourceItem.getPreInsurance().equals("Yes")) {
						preInsuranceGroupValue.setValue("Yes");
					} else if (resourceItem.getPreInsurance().equals("No")) {
						preInsuranceGroupValue.setValue("No");
					}
				}

				commodityInfo.addComponent(Commodity, 0, 0);
				commodityInfo.addComponent(CommodityValue, 1, 0);
				commodityInfo.addComponent(Brand, 2, 0);
				commodityInfo.addComponent(BrandValue, 3, 0);
				commodityInfo.addComponent(Quantity, 0, 1);
				commodityInfo.addComponent(QuantityValue, 1, 1);
				commodityInfo.addComponent(Tolerance, 2, 1, 3, 1);
				commodityInfo.addComponent(unitform, 0, 2);
				commodityInfo.addComponent(unit, 1, 2);
				commodityInfo.addComponent(currency, 2, 2);
				commodityInfo.addComponent(cuurencyValue, 3, 2);
				commodityInfo.addComponent(priceshortform, 0, 3);
				commodityInfo.addComponent(priceshortformValue, 1, 3, 3, 3);
				commodityInfo.addComponent(priceformula, 0, 4);
				commodityInfo.addComponent(priceformulaValue, 1, 4, 3, 4);
				commodityInfo.addComponent(laycanStartDateLabel, 0, 5);
				commodityInfo.addComponent(laycanStartDateValue, 1, 5);
				commodityInfo.addComponent(laycanEndDateLabel, 2, 5);
				commodityInfo.addComponent(laycanEndDateValue, 3, 5);
				commodityInfo.addComponent(loadPortLabel, 0, 6);
				commodityInfo.addComponent(loadPortValue, 1, 6);
				commodityInfo.addComponent(latestShipmentDateLabel, 2, 6);
				commodityInfo.addComponent(latestShipmentDateValue, 3, 6);
				commodityInfo.addComponent(dischargingPortLabel, 0, 7);
				commodityInfo.addComponent(dischargingPortValue, 1, 7);
				commodityInfo.addComponent(latestArrivalPeriodDateLabel, 2, 7);
				commodityInfo.addComponent(latestArrivalPeriodDateValue, 3, 7);
				commodityInfo.addComponent(incotermsLabel, 0, 8);
				commodityInfo.addComponent(incotermsValue, 1, 8);
				commodityInfo.addComponent(settlementLabel, 0, 9);
				commodityInfo.addComponent(settlementValue, 1, 9);
				commodityInfo.addComponent(priceUintLabel, 2, 9);
				commodityInfo.addComponent(priceUintValue, 3, 9);
				commodityInfo.addComponent(feSettlementLabel, 0, 10);
				commodityInfo.addComponent(feSettlementValue, 1, 10);
				commodityInfo.addComponent(chemicalSettlementLabel, 2, 10);
				commodityInfo.addComponent(chemicalSettlementValue, 3, 10);
				commodityInfo.addComponent(isFloorPriceLabel, 0, 11);
				commodityInfo.addComponent(isFloorPriceValue, 1, 11, 3, 11);
				commodityInfo.addComponent(floorPriceDetailsLabel, 0, 12);
				commodityInfo.addComponent(floorPriceDetailsValue, 1, 12, 3, 12);
				commodityInfo.addComponent(memoLabel, 0, 13);
				commodityInfo.addComponent(memoValue, 1, 13, 3, 13);
				commodityInfo.addComponent(turntimeLabel, 0, 14);
				commodityInfo.addComponent(turntimeValue, 1, 14);
				commodityInfo.addComponent(demurrageRateLabel, 2, 14);
				commodityInfo.addComponent(demurrageRateValue, 3, 14);
				commodityInfo.addComponent(latestLcDateLabel, 0, 15);
				commodityInfo.addComponent(latestLcDateValue, 1, 15, 3, 15);
				commodityInfo.addComponent(latestLcDateDescLabel, 0, 16);
				commodityInfo.addComponent(latestLcDateDescValue, 1, 16, 3, 16);
				commodityInfo.addComponent(latestCiqDateLabel, 0, 17);
				commodityInfo.addComponent(latestCiqDateValue, 1, 17, 3, 17);
				commodityInfo.addComponent(latestCiqDateDescLabel, 0, 18);
				commodityInfo.addComponent(latestCiqDateDescValue, 1, 18, 3, 18);
				if (resourceItem.getContract().getRoleId().getId() == 2) {
					commodityInfo.addComponent(preInsuranceLabel, 0, 19);
					commodityInfo.addComponent(preInsuranceGroupValue, 1, 19);
				}
				Table provisionalPriceTable = new Table();
				provisionalPriceTable.addStyleName("erp-table erp-table-striped");
				provisionalPriceTable.setCaption("Provisional Price");
				provisionalPriceTable.setWidth("90%");
				BeanItemContainer<ContractResourcePrice> provisionalPriceContainer = new BeanItemContainer<ContractResourcePrice>(
						ContractResourcePrice.class);
				provisionalPriceTable.setContainerDataSource(provisionalPriceContainer);

				Item provisionalPriceType = new Item();
				provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
				provisionalPriceContainer.addAll(contractresourcePriceService
						.findByContractResourceAndPriceType(resourceItem, provisionalPriceType));
				provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());

				provisionalPriceTable.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
				provisionalPriceTable.setColumnHeader("componentDetail", StringConstants.Detail);
				provisionalPriceTable.setColumnHeader("uom", StringConstants.UOM);
				provisionalPriceTable.setColumnHeader("precision", StringConstants.PRECISION);
				provisionalPriceTable.setColumnHeader("action", StringConstants.ACTION);

				provisionalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						return new Label(elementData.getUomType() == null ? "" : elementData.getUomType().getName());
					}
				});

				provisionalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						HorizontalLayout operationLayout = new HorizontalLayout();
						Button editButton = new Button("View");
						editButton.addClickListener(e -> {
							ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
							editPriceComponentWindow.initValue(elementData);
							editPriceComponentWindow.setWidth("1500");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						editButton.setStyleName("link");
						operationLayout.addComponents(editButton);

						return operationLayout;
					}
				});
				provisionalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
						"action");

				resourceLayout.addComponents(provisionalPriceTable);

				Table finalPriceTable = new Table();
				finalPriceTable.addStyleName("erp-table erp-table-striped");
				finalPriceTable.setCaption("Final Price");
				finalPriceTable.setWidth("90%");
				BeanItemContainer<ContractResourcePrice> finalPriceContainer = new BeanItemContainer<ContractResourcePrice>(
						ContractResourcePrice.class);
				finalPriceTable.setContainerDataSource(finalPriceContainer);
				finalPriceTable.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
				finalPriceTable.setColumnHeader("componentDetail", StringConstants.Detail);
				finalPriceTable.setColumnHeader("uom", StringConstants.UOM);
				finalPriceTable.setColumnHeader("precision", StringConstants.PRECISION);
				finalPriceTable.setColumnHeader("action", StringConstants.ACTION);

				Item finalPriceType = new Item();
				finalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);
				finalPriceContainer.addAll(
						contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, finalPriceType));
				finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());

				finalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						return new Label(elementData.getUomType().getName());
					}
				});

				finalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						HorizontalLayout operationLayout = new HorizontalLayout();
						Button editButton = new Button("View");
						editButton.addClickListener(e -> {
							ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
							editPriceComponentWindow.initValue(elementData);
							editPriceComponentWindow.setWidth("1500");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						editButton.setStyleName("link");
						operationLayout.addComponents(editButton);

						return operationLayout;
					}
				});
				finalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision", "action");

				resourceLayout.addComponents(finalPriceTable);
				// 草稿状态的 合同/意向 下的资源增加 clone按钮、(草稿状态下clone按钮出现、其余状态下不出现)
				if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft) {
					ConfirmButton btnClone = new ConfirmButton(StringConstants.Clone, StringConstants.CONFIRM_CLONE);
					// commodityInfoPanel.addHeaderComponents(btnClone);
					btnClone.addStyleName("erp-btn erp-primary");
					// Clone按钮的点击事件、
					btnClone.addClickListener(e -> {
					});
				}
				Button commEdit = new Button(StringConstants.EDIT);
				commodityInfoPanel.addHeaderComponents(commEdit);
				commEdit.addStyleName("erp-btn erp-primary");
				commEdit.addClickListener(e -> {
					addAmendContractResourceWindow = context.getBean(AddPostContractResourceWindow.class);
					addAmendContractResourceWindow.initData(resourceItem);
					addAmendContractResourceWindow.setWidth("1000");
					UI.getCurrent().addWindow(addAmendContractResourceWindow);
				});

				ConfirmButton commDel = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
				commodityInfoPanel.addHeaderComponents(commDel);
				commDel.addStyleName("erp-btn erp-secondary");
				commDel.addClickListener(e -> {
					deleteContractResource(resourceItem);
				});

				i++;
			}

		}
	}

	public void deleteContractResource(Contractresource resourceItem) {

		BigDecimal useAmount = contractresourceService.findCounterPartyAmnout(resourceItem.getCounterpartyResource());
		if (useAmount != null) {
			NotificationUtil.show("This Resouce has been allocated, Cannot be delete!");
		} else {
			resourcePriceQPService.deleteByContractresource(resourceItem);
			resourceComponentService.deleteByContractresource(resourceItem);
			contractresourcePriceService.deleteByContractResource(resourceItem);
			contractresourceService.delete(resourceItem);
			if (resourceItem.getCounterpartyResource() != null) {
				BigDecimal CTuseAmount = contractresourceService
						.findCounterPartyAmnout(resourceItem.getCounterpartyResource());
				if (CTuseAmount != null) {
					resourceItem.getCounterpartyResource()
							.setBalQty(resourceItem.getCounterpartyResource().getQuantity().subtract(CTuseAmount));
				} else {
					resourceItem.getCounterpartyResource()
							.setBalQty(resourceItem.getCounterpartyResource().getQuantity());
				}
				contractresourceService.save(resourceItem.getCounterpartyResource());
			}

			refreshCommodity();
		}

	}

	private ERPPanel buildMainInfo() {
		// 自定义容器
		ERPPanel mainInfoPanel = new ERPPanel();
		mainInfoPanel.setHeader(StringConstants.Main_Detail);

		// gridview
		GridLayout mainInfo = new GridLayout(6, 10);
		mainInfo.addStyleName("erp-form-view");
		mainInfo.setWidth("100%");
		// mainInfo.setSpacing(true);
		mainInfoPanel.addBodyContent(mainInfo);
		// *********************** Line 1 **************************************
		// Contract Reference
		Label ContractReference = new Label(StringConstants.CONTRACT_REFERENCE);
		ContractReference.addStyleName("erp-control-label");
		refName = new Label();
		refName.addStyleName("erp-form-control");
		mainInfo.addComponent(ContractReference, 0, 0);
		mainInfo.addComponent(refName, 1, 0);

		// Role
		Label Role = new Label(StringConstants.BUY_SELL);
		Role.addStyleName("erp-control-label");
		role = new Label();
		role.addStyleName("erp-form-control");
		mainInfo.addComponent(Role, 2, 0);
		mainInfo.addComponent(role, 3, 0);

		// Status
		Label Status = new Label(StringConstants.STATUS);
		Status.addStyleName("erp-control-label");
		status = new Label();
		status.addStyleName("erp-form-control");
		mainInfo.addComponent(Status, 4, 0);
		mainInfo.addComponent(status, 5, 0);

		// *********************** Line 2 **************************************

		// Offer Counterparty
		Label OfferCounterparty = new Label(StringConstants.Offer_Counterparty);
		OfferCounterparty.addStyleName("erp-control-label");
		mainInfo.addComponent(OfferCounterparty, 0, 1);
		offerCounterparty = new Label();
		offerCounterparty.addStyleName("erp-form-control");
		mainInfo.addComponent(offerCounterparty, 1, 1);

		// Contract Counterparty
		Label Counterparty = new Label(StringConstants.Contract_Counterparty);
		Counterparty.addStyleName("erp-control-label");
		counterparty = new Label();
		counterparty.addStyleName("erp-form-control");
		mainInfo.addComponent(Counterparty, 2, 1);
		mainInfo.addComponent(counterparty, 3, 1);

		// LC issuer
		Label Scounterparty = new Label(StringConstants.LC_issuer);
		Scounterparty.addStyleName("erp-control-label");
		scounterparty = new Label();
		scounterparty.addStyleName("erp-form-control");
		mainInfo.addComponent(Scounterparty, 4, 1);
		mainInfo.addComponent(scounterparty, 5, 1);

		// *********************** Line 3 **************************************
		// Settlement Counterparty
		Label Icounterparty = new Label(StringConstants.Settlement_Counterparty);
		Icounterparty.addStyleName("erp-control-label");
		icounterparty = new Label();
		icounterparty.addStyleName("erp-form-control");
		mainInfo.addComponent(Icounterparty, 0, 2);
		mainInfo.addComponent(icounterparty, 1, 2);

		// Regard as Counterparty
		Label RegardCounterparty = new Label(StringConstants.Regard_as_Counterpart);
		RegardCounterparty.addStyleName("erp-control-label");
		regardCounterparty = new Label();
		regardCounterparty.addStyleName("erp-form-control");
		mainInfo.addComponent(RegardCounterparty, 2, 2);
		mainInfo.addComponent(regardCounterparty, 3, 2);

		// Broker
		Label Broker = new Label(StringConstants.Broker);
		Broker.addStyleName("erp-control-label");
		broker = new Label();
		broker.addStyleName("erp-form-control");
		mainInfo.addComponent(Broker, 4, 2);
		mainInfo.addComponent(broker, 5, 2);

		// *********************** Line 4 **************************************
		// Contract Date
		Label ContractDate = new Label(StringConstants.Contract_Date);
		ContractDate.addStyleName("erp-control-label");
		contractDate = new Label();
		contractDate.addStyleName("erp-form-control");
		mainInfo.addComponent(ContractDate, 0, 3);
		mainInfo.addComponent(contractDate, 1, 3);

		// Offer Confirmation Date
		Label OfferConfirmationDate = new Label(StringConstants.Offer_Confirmation_Date);
		OfferConfirmationDate.addStyleName("erp-control-label");
		mainInfo.addComponent(OfferConfirmationDate, 2, 3);
		offerConfirmationDate = new Label();
		offerConfirmationDate.addStyleName("erp-form-control");
		mainInfo.addComponent(offerConfirmationDate, 3, 3);

		// Contract Type
		Label ContractType = new Label(StringConstants.Contract_Type);
		ContractType.addStyleName("erp-control-label");
		contractType = new Label();
		contractType.addStyleName("erp-form-control");
		mainInfo.addComponent(ContractType, 4, 3);
		mainInfo.addComponent(contractType, 5, 3);

		// *********************** Line 5 **************************************
		// Counterparty Ref
		Label CounterpartyRef = new Label(StringConstants.Counterparty_Ref);
		CounterpartyRef.addStyleName("erp-control-label");
		counterpartyRef = new Label();
		counterpartyRef.addStyleName("erp-form-control");
		mainInfo.addComponent(CounterpartyRef, 0, 4);
		mainInfo.addComponent(counterpartyRef, 1, 4);

		// CIQ Due Date
		Label CiqDueDateLabel = new Label(StringConstants.CIQ_Due_Date);
		CiqDueDateLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(CiqDueDateLabel, 2, 4);
		ciqDueDateLabel = new Label();
		ciqDueDateLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(ciqDueDateLabel, 3, 4);

		// *********************** Line 6 **************************************
		// Trader
		Label Trader = new Label(StringConstants.Trader);
		Trader.addStyleName("erp-control-label");
		trader = new Label();
		trader.addStyleName("erp-form-control");
		mainInfo.addComponent(Trader, 0, 5);
		mainInfo.addComponent(trader, 1, 5);

		// Cost Center
		Label CostCenter = new Label(StringConstants.Int_BU);
		CostCenter.addStyleName("erp-control-label");
		costCenter = new Label();
		costCenter.addStyleName("erp-form-control");
		mainInfo.addComponent(CostCenter, 2, 5);
		mainInfo.addComponent(costCenter, 3, 5);

		// Operation User
		Label OperationUser = new Label(StringConstants.OPERATION_USER);
		OperationUser.addStyleName("erp-control-label");
		operationUser = new Label();
		operationUser.addStyleName("erp-form-control");
		mainInfo.addComponent(OperationUser, 4, 5);
		mainInfo.addComponent(operationUser, 5, 5);

		// *********************** Line 7 **************************************
		// PaymentDueDate
		Label PaymentDueDate = new Label(StringConstants.Payment_Due_Date);
		PaymentDueDate.addStyleName("erp-control-label");
		paymentDueDate = new Label();
		paymentDueDate.addStyleName("erp-form-control");
		mainInfo.addComponent(PaymentDueDate, 0, 6);
		mainInfo.addComponent(paymentDueDate, 1, 6);

		// Payment Terms
		Label PaymentTerms = new Label(StringConstants.Payment_Terms);
		PaymentTerms.addStyleName("erp-control-label");
		paymentTerm = new Label();
		paymentTerm.addStyleName("erp-form-control");
		mainInfo.addComponent(PaymentTerms, 2, 6);
		mainInfo.addComponent(paymentTerm, 3, 6);

		// *********************** Line 8 **************************************
		// Payment Terms Remarks
		Label PaymentTermsRemarksLabel = new Label(StringConstants.Payment_Terms_Remarks);
		PaymentTermsRemarksLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(PaymentTermsRemarksLabel, 0, 7);
		paymentTermsRemarksLabel = new Label();
		paymentTermsRemarksLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(paymentTermsRemarksLabel, 1, 7, 5, 7);

		// *********************** Line 9 **************************************
		// Strategy
		Label StrategyLabel = new Label(StringConstants.Strategy);
		StrategyLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(StrategyLabel, 0, 8);
		strategyLabel = new Label();
		strategyLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(strategyLabel, 1, 8, 5, 8);

		// *********************** Line 10 ************************************
		// Additional Remarks
		Label AdditionalRemarksLabel = new Label(StringConstants.Additional_Remarks);
		AdditionalRemarksLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(AdditionalRemarksLabel, 0, 9);
		additionalRemarksLabel = new Label();
		additionalRemarksLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(additionalRemarksLabel, 1, 9, 5, 9);
		return mainInfoPanel;

	}

	public AddPostContractResourceWindow getAddAmendContractResourceWindow() {
		return addAmendContractResourceWindow;

	}

	public AddPostContractResourceWindow setAddAmendContractResourceWindow(
			AddPostContractResourceWindow addAmendContractResourceWindow) {
		return this.addAmendContractResourceWindow = addAmendContractResourceWindow;

	}

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub

	}

	@Override
	public String getPathName() {
		// TODO Auto-generated method stub
		return StringConstants.Post_Contract_Detail;
	}

	@Override
	public FontAwesome getPathIcon() {
		// TODO Auto-generated method stub
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		// TODO Auto-generated method stub
		return POSTCONTRACTDETAIL_VIEW;
	}

	@Override
	public String getParentViewName() {
		// TODO Auto-generated method stub
		return PostContractView.POSTCONTRACT_VIEW;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
