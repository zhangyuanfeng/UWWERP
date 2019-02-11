package com.bpt.activiti.view;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;
import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CommodityService;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.util.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@Component
@UIScope
@SuppressWarnings("serial")
public class IntentionApproveView extends CustomComponent {
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private UserService userService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private CommodityService commodityService;
	private Contract contract;
	private TextField intentionRef;
	private OptionGroup roleValueBox;
	private ComboBox counterpartyBox;
	private ComboBox traderBox;
	private ComboBox operationUserBox;
	private ComboBox brokerBox;
	private VerticalLayout mainLayout;
	private Button editBtn;
	private ComboBox costCenterBox;
	private BeanItemContainer<CompanyTeam> TeamContainer;
	private Label intentionRefLabel;
	private Label roleLLabel;
	private Label counterpartyLLabel;
	private Label traderLLabel;
	private Label operationUserLLabel;
	private Label brokerLLabel;
	private Label statusValueLabel;
	private Label costCenterLabel;
	private Label commissionRateValueLabel;
	private Label contractSignDueDate;
	private HorizontalLayout commodityLayout;
	private GridLayout infoGrid;
	private VerticalLayout fileLayout;

	// 2017-02-15 BE-40
	private ContractShipmentEventService contractShipmentEventService;
	private ContractStatusService contractStatusService;

	private CommodityTypicalValueService commodityTypicalValueService;

	private PriceIndexService priceComponentService;

	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private FormService formService;

	@Autowired
	private UserMemeberService userMemberService;

	// 意向容器
	private ERPPanel infoPanel;

	private ComboBox offerTypeBox;
	private DateField offerDateDateField;

	private Label paymentTermLLabel;
	private Label offerDateLLabel;
	private Label offerTypeLLabel;
	private ComboBox paymentTermBox;
	private TextField statusValue;

	// ftp想关
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	// 配置文件列表
	private BeanItemContainer<ContractEventFile> contractEventFileContainer = new BeanItemContainer<ContractEventFile>(
			ContractEventFile.class);
	private Table table;

	public IntentionApproveView(@Autowired ApplicationContext context) {
		contractService = context.getBean(ContractService.class);

		itemService = context.getBean(ItemService.class);

		companyService = context.getBean(CompanyService.class);

		userService = context.getBean(UserService.class);

		contractStatusService = context.getBean(ContractStatusService.class);

		userMemberService = context.getBean(UserMemeberService.class);

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

		priceComponentService = context.getBean(PriceIndexService.class);

		resourceComponentService = context.getBean(ResourceComponentService.class);

		commodityTypicalValueService = context.getBean(CommodityTypicalValueService.class);

		contractEventFileService = context.getBean(ContractEventFileService.class);

		setCaption(StringConstants.Offer);
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initEvent() {
	}

	public void initUI() {
		setSizeFull();
		// 水平主布局
		mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);
		//
		/*----------------------------意向详情----------------------------------------*/
		// 容器
		infoPanel = new ERPPanel();
		infoPanel.setWidth("");
		infoPanel.setHeader("Offer Detail");
		mainLayout.addComponent(infoPanel);

		// gridview
		infoGrid = new GridLayout(6, 4);
		infoGrid.addStyleName("erp-form-view");
		infoGrid.setSizeUndefined();
		// infoGrid.setSpacing(true);
		infoPanel.addBodyContent(infoGrid);

		// 附件
		fileLayout = new VerticalLayout();
		mainLayout.addComponent(fileLayout);

		/*----------------------------商品详情----------------------------------------*/
		// 容器
		// ERPPanel commodityPanel = new ERPPanel();
		// commodityPanel.setWidth("");
		// commodityPanel.setHeader("Commodity");
		// mainLayout.addComponent(commodityPanel);

		// 布局
		commodityLayout = new HorizontalLayout();
		commodityLayout.setSizeFull();
		commodityLayout.addStyleName("erp-scrollable-x");
		mainLayout.addComponent(commodityLayout);

	}

	// 编辑意向主项界面的创建
	public void editInfo() {
		infoGrid.removeAllComponents();
		infoGrid.removeStyleName("erp-form-view");
		infoGrid.setSpacing(true);
		infoGrid.removeStyleName("erp-form-view");
		infoGrid.addStyleName("erp-form");

		// 意向号
		Label ContractReference = new Label(StringConstants.OFFER_REF);
		ContractReference.addStyleName("erp-control-label");
		infoGrid.addComponent(ContractReference, 0, 0);
		intentionRef = new TextField();
		intentionRef.setEnabled(false);
		intentionRef.addStyleName("erp-form-control");
		infoGrid.addComponent(intentionRef, 1, 0);

		// 合同角色
		Label roleLabel = new Label(StringConstants.BUY_SELL);
		roleLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(roleLabel, 2, 0);
		roleValueBox = new OptionGroup();
		roleValueBox.addStyleName("erp-radio");
		roleValueBox.setRequired(true);
		roleValueBox.setRequiredError("Buy/Sell can not be null.");
		ItemGroup roleValueGroup = new ItemGroup();
		roleValueGroup.setId(ItemConstants.GROUP_CONTRACT_ROLE);
		List<Item> roleValueList = itemService.findByItemGroup(roleValueGroup);
		BeanItemContainer<Item> roleValueContainer = new BeanItemContainer<Item>(Item.class);
		roleValueContainer.addAll(roleValueList);
		roleValueBox.setContainerDataSource(roleValueContainer);
		roleValueBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		roleValueBox.setItemCaptionPropertyId("name");
		infoGrid.addComponent(roleValueBox, 3, 0);

		// Status
		Label status = new Label(StringConstants.STATUS);
		status.addStyleName("erp-control-label");
		infoGrid.addComponent(status, 4, 0);
		statusValue = new TextField();
		statusValue.addStyleName("erp-form-control");
		statusValue.setEnabled(false);
		infoGrid.addComponent(statusValueLabel, 5, 0);

		// Counterparty
		Label counterpartyLabel = new Label(StringConstants.OFFER_COUNTERY_PARTY);
		counterpartyLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(counterpartyLabel, 0, 1);
		counterpartyBox = new ComboBox();
		counterpartyBox.addStyleName("erp-form-control");
		counterpartyBox.setRequired(true);
		counterpartyBox.setRequiredError("Offer Counterparty can not be null.");
		List<Company> CounterpartyValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		counterpartyBox.setContainerDataSource(CounterpartyValueContainer);
		counterpartyBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterpartyBox.setItemCaptionPropertyId("companyCode");
		infoGrid.addComponent(counterpartyBox, 1, 1);

		// Trader
		Label traderLabel = new Label(StringConstants.Trader);
		traderLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(traderLabel, 2, 1);
		traderBox = new ComboBox();
		traderBox.addStyleName("erp-form-control");
		traderBox.setRequired(true);
		traderBox.setRequiredError("Trader can not be null.");
		List<User> TraderValueList = userService.findTrader();
		BeanItemContainer<User> TraderValueContainer = new BeanItemContainer<User>(User.class);
		TraderValueContainer.addAll(TraderValueList);
		traderBox.setContainerDataSource(TraderValueContainer);
		traderBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		traderBox.setItemCaptionPropertyId("userid");
		infoGrid.addComponent(traderBox, 3, 1);

		// Cost Center
		Label costCenter = new Label(StringConstants.Int_BU);
		costCenter.addStyleName("erp-control-label");
		infoGrid.addComponent(costCenter, 4, 1);
		costCenterBox = new ComboBox();
		costCenterBox.addStyleName("erp-form-control");
		costCenterBox.setRequired(true);
		costCenterBox.setRequiredError("Int. BU can not be null.");
		TeamContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		costCenterBox.setContainerDataSource(TeamContainer);
		costCenterBox.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		infoGrid.addComponent(costCenterBox, 5, 1);

		traderBox.addValueChangeListener(e -> {
			TeamContainer.removeAllItems();

			if (e.getProperty().getValue() == null) {
				// costCenterBox.setRequired(false);
			} else {
				User user = (User) e.getProperty().getValue();

				List<CompanyTeam> teamList = userMemberService.findTeamByUserAndDepartmentName(user,
						"Business Department");

				TeamContainer.removeAllItems();
				TeamContainer.addAll(teamList);

				// 设置标题
				for (CompanyTeam team : teamList) {
					String teamNmae = StringUtils.ObjectToString(team.getName());
					String companyCode = "";
					if (team.getDepartment() != null && team.getDepartment().getCompany() != null)
						companyCode = StringUtils.ObjectToString(team.getDepartment().getCompany().getCompanyCode());

					costCenterBox.setItemCaption(team, teamNmae + "(" + companyCode + ")");
				}

				// costCenterBox.setRequired(true);
			}
		});

		// Offer Type
		Label offerTypeLabel = new Label(StringConstants.Offer_Type);
		offerTypeLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(offerTypeLabel, 0, 2);
		offerTypeBox = new ComboBox();
		offerTypeBox.addStyleName("erp-form-control");
		offerTypeBox.setRequired(true);
		offerTypeBox.setRequiredError("Offer Type can not be null.");
		List<Item> OofferTypeList = itemService.findByGroup(ItemConstants.GROUP_OFFER_TYPE);
		BeanItemContainer<Item> offerTypeContainer = new BeanItemContainer<Item>(Item.class);
		offerTypeContainer.addAll(OofferTypeList);
		offerTypeBox.setContainerDataSource(offerTypeContainer);
		offerTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		offerTypeBox.setItemCaptionPropertyId("name");
		infoGrid.addComponent(offerTypeBox, 1, 2);

		// Offer Date
		Label offerDateLabel = new Label(StringConstants.OFFER_DATE);
		offerDateLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(offerDateLabel, 2, 2);
		offerDateDateField = new DateField();
		offerDateDateField.addStyleName("erp-form-control");
		offerDateDateField.setRequired(true);
		offerDateDateField.setRequiredError("Offer Date can not be null.");
		infoGrid.addComponent(offerDateDateField, 3, 2);

		// Operation User
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		operationUserLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(operationUserLabel, 4, 2);
		operationUserBox = new ComboBox();
		operationUserBox.addStyleName("erp-form-control");
		operationUserBox.setRequired(true);
		operationUserBox.setRequiredError("Operation User can not be null.");
		List<User> OperationUserValueList = userService.findAll();
		BeanItemContainer<User> OperationUserValueContainer = new BeanItemContainer<User>(User.class);
		OperationUserValueContainer.addAll(OperationUserValueList);
		operationUserBox.setContainerDataSource(OperationUserValueContainer);
		operationUserBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		operationUserBox.setItemCaptionPropertyId("userid");
		infoGrid.addComponent(operationUserBox, 5, 2);

		// Payment Type
		Label paymentTermLabel = new Label(StringConstants.Payment_Type);
		paymentTermLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(paymentTermLabel, 0, 3);
		paymentTermBox = new ComboBox();
		paymentTermBox.addStyleName("erp-form-control");
		List<Item> paymentTermList = itemService.findAll();
		BeanItemContainer<Item> paymentTermContainer = new BeanItemContainer<Item>(Item.class);
		paymentTermContainer.addAll(paymentTermList);
		paymentTermBox.setContainerDataSource(paymentTermContainer);
		paymentTermBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentTermBox.setItemCaptionPropertyId("name");
		infoGrid.addComponent(paymentTermBox, 1, 3);

		// Broker
		Label brokerLabel = new Label(StringConstants.Broker);
		brokerLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(brokerLabel, 2, 3);
		brokerBox = new ComboBox();
		brokerBox.addStyleName("erp-form-control");
		List<Company> BrokerValueList = companyService.findByCompanyTypeId(19);
		BeanItemContainer<Company> BrokerValueContainer = new BeanItemContainer<Company>(Company.class);
		BrokerValueContainer.addAll(BrokerValueList);
		brokerBox.setContainerDataSource(BrokerValueContainer);
		brokerBox.setItemCaptionPropertyId("companyCode");
		infoGrid.addComponent(brokerBox, 3, 3);

		traderBox.addValueChangeListener(e -> {
			if (operationUserBox.getValue() == null && traderBox.getValue() != null) {
				operationUserBox.setValue((User) traderBox.getValue());
			}
		});
		
		Label commissionRateLabel = new Label(StringConstants.commission_rate);
		commissionRateLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(commissionRateLabel, 4, 3);
		commissionRateValueLabel = new Label();
		commissionRateValueLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(commissionRateValueLabel, 5, 3);
		
		Label contractSignDueDateLabel = new Label(StringConstants.CONTRACT_DEADLINE + ":");
		contractSignDueDateLabel.addStyleName("erp-control-label");
		contractSignDueDateLabel.setSizeFull();
		contractSignDueDate = new Label();
		contractSignDueDate.addStyleName("erp-form-control");

	}

	// 显示主项信息界面对应编辑按钮的创建
	public void buildBtn() {
		infoPanel.removeAllHeaderComponents();
	}

	// 用户上传 确认意向的邮件
	private void buildFileUpload(Contract contract) {
		fileLayout.removeAllComponents();

		// 附件类型
		List<Item> list = itemService.findByGroup(ItemConstants.GROUP_ATTACHMENT_TYPE);

		// 上传文件布局
		VerticalLayout rightlayout = new VerticalLayout();
		rightlayout.setSpacing(true);
		fileLayout.addComponent(rightlayout);

		// 清空合同附件
		contractEventFileList.clear();
		contractEventFileContainer.removeAllItems();

		// 展示上传文件表格
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");

		table.setContainerDataSource(contractEventFileContainer);
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		table.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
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

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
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

		table.setVisibleColumns("fileName", "upLoadUser", "uploadTime", "action");

		rightlayout.addComponents(table);

	}

	// 编辑界面对应的按钮的创建
	public void buildEditBtn() {
		infoPanel.removeAllHeaderComponents();
	}

	// 显示主项信息Label界面的创建
	public void buildInfo() {
		infoGrid.removeAllComponents();
		infoGrid.setSpacing(false);
		infoGrid.addStyleName("erp-form-view");
		infoGrid.setSpacing(false);
		infoGrid.removeStyleName("erp-form");
		infoGrid.addStyleName("erp-form-view");

		// 意向号
		Label ContractReference = new Label(StringConstants.OFFER_REF);
		ContractReference.addStyleName("erp-control-label");
		infoGrid.addComponent(ContractReference, 0, 0);
		intentionRefLabel = new Label();
		intentionRefLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(intentionRefLabel, 1, 0);

		// 合同角色
		Label roleLabel = new Label(StringConstants.BUY_SELL);
		roleLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(roleLabel, 2, 0);
		roleLLabel = new Label();
		roleLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(roleLLabel, 3, 0);

		// Status
		Label status = new Label(StringConstants.STATUS);
		status.addStyleName("erp-control-label");
		infoGrid.addComponent(status, 4, 0);
		statusValueLabel = new Label();
		statusValueLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(statusValueLabel, 5, 0);

		// Counterparty
		Label counterpartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counterpartyLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(counterpartyLabel, 0, 1);
		counterpartyLLabel = new Label();
		counterpartyLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(counterpartyLLabel, 1, 1);

		// Cost Center
		Label costCenter = new Label(StringConstants.INT_BU);
		costCenter.addStyleName("erp-control-label");
		costCenterLabel = new Label();
		costCenterLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(costCenter, 2, 1);
		infoGrid.addComponent(costCenterLabel, 3, 1);
		// Trader
		Label traderLabel = new Label(StringConstants.Trader);
		traderLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(traderLabel, 4, 1);
		traderLLabel = new Label();
		traderLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(traderLLabel, 5, 1);

		// Offer Date
		Label offerDateLabel = new Label(StringConstants.OFFER_DATE);
		offerDateLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(offerDateLabel, 0, 2);
		offerDateLLabel = new Label();
		offerDateLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(offerDateLLabel, 1, 2);

		// Operation User
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		operationUserLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(operationUserLabel, 2, 2);
		operationUserLLabel = new Label();
		operationUserLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(operationUserLLabel, 3, 2);

		// Payment Type
		Label paymentTermLabel = new Label(StringConstants.Payment_Type);
		paymentTermLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(paymentTermLabel, 4, 2);
		paymentTermLLabel = new Label();
		paymentTermLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(paymentTermLLabel, 5, 2);

		// Broker
		Label brokerLabel = new Label(StringConstants.Broker);
		brokerLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(brokerLabel, 0, 3);
		brokerLLabel = new Label();
		brokerLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(brokerLLabel, 1, 3);
		
		//commissionRate
		Label commissionRateLabel = new Label(StringConstants.commission_rate);
		commissionRateLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(commissionRateLabel, 2, 3);
		
		commissionRateValueLabel= new Label();
		commissionRateValueLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(commissionRateValueLabel, 3, 3);	
		
		Label contractSignDueDateLabel = new Label(StringConstants.CONTRACT_DEADLINE + ":");
		contractSignDueDateLabel.addStyleName("erp-control-label");
		contractSignDueDateLabel.setSizeFull();
		contractSignDueDate = new Label();
		contractSignDueDate.addStyleName("erp-form-control");
		infoGrid.addComponent(contractSignDueDateLabel, 4, 3);	
		infoGrid.addComponent(contractSignDueDate, 5, 3);	
	}

	public void refreshData() {
		intentionRefLabel.setValue(contract.getContractId());
		if (contract.getRoleId() != null) {
			roleLLabel.setValue(contract.getRoleId().getName());
		} else {
			roleLLabel.setValue("");
		}

		if (contract.getStatusId() != null)
			statusValueLabel.setValue(contract.getStatusId().getStatusName());
		else
			statusValueLabel.setValue("");

		if (contract.getOfferCounterparty() != null)
			counterpartyLLabel.setValue(contract.getOfferCounterparty().getCompanyName());
		else
			counterpartyLLabel.setValue("");

		if (contract.getCostCenter() != null)
			costCenterLabel.setValue(contract.getCostCenter().getName());
		else
			costCenterLabel.setValue("");

		if (contract.getTraderId() != null)
			traderLLabel.setValue(contract.getTraderId().getLastname() + contract.getTraderId().getFirstname());
		else
			traderLLabel.setValue("");

		if (contract.getOfferType() != null)
			offerTypeLLabel.setValue(contract.getOfferType().getName());
		else
			offerTypeLLabel.setValue("");

		if (contract.getOfferDate() != null) {
			SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd hh:MM:ss");
			offerDateLLabel.setValue(formater.format(contract.getOfferDate()));

		} else {

			offerDateLLabel.setValue("");
		}
		if (contract.getOperationUserId() != null)

			operationUserLLabel.setValue(
					contract.getOperationUserId().getLastname() + contract.getOperationUserId().getFirstname());
		else
			operationUserLLabel.setValue("");

		if (contract.getPaymentTermId() != null)
			paymentTermLLabel.setValue(contract.getPaymentTermId().getName());
		else
			paymentTermLLabel.setValue("");

		if (contract.getBroker() != null)
			brokerLLabel.setValue(contract.getBroker().getCompanyName());
		else
			brokerLLabel.setValue("");
		
		if(contract.getCommissionRate()!=null)
			commissionRateValueLabel.setValue(contract.getCommissionRate());
		else
			commissionRateValueLabel.setValue("");

	}

	public void initDate(Contract contract) {
		this.contract = contract;

		// 意向信息
		buildInfo();

		buildBtn();

		buildFileUpload(contract);

		// Label初始化数据
		intentionRefLabel.setValue(contract.getContractId());
		if (contract.getRoleId() != null) {
			roleLLabel.setValue(contract.getRoleId().getName());
		} else {
			roleLLabel.setValue("");
		}

		if (contract.getStatusId() != null)
			statusValueLabel.setValue(contract.getStatusId().getStatusName());
		else
			statusValueLabel.setValue("");

		if (contract.getOfferCounterparty() != null)
			counterpartyLLabel.setValue(contract.getOfferCounterparty().getCompanyName());
		else
			counterpartyLLabel.setValue("");

		if (contract.getTraderId() != null)
			traderLLabel.setValue(contract.getTraderId().getLastname() + contract.getTraderId().getFirstname());
		else
			traderLLabel.setValue("");

		if (contract.getCostCenter() != null)
			costCenterLabel.setValue(contract.getCostCenter().getName());
		else
			costCenterLabel.setValue("");

		if (contract.getOfferDate() != null) {
			SimpleDateFormat formate = new SimpleDateFormat("yyyy-MM-dd hh:MM:ss");
			offerDateLLabel.setValue(formate.format(contract.getOfferDate()));

		} else {

			offerDateLLabel.setValue("");
		}

		if (contract.getOperationUserId() != null)
			operationUserLLabel.setValue(
					contract.getOperationUserId().getLastname() + contract.getOperationUserId().getFirstname());
		else
			operationUserLLabel.setValue("");

		if (contract.getPaymentTermId() != null)
			paymentTermLLabel.setValue(contract.getPaymentTermId().getName());
		else
			paymentTermLLabel.setValue("");

		if (contract.getBroker() != null)
			brokerLLabel.setValue(contract.getBroker().getCompanyName());
		else
			brokerLLabel.setValue("");
		
		if(contract.getCommissionRate()!=null)
			commissionRateValueLabel.setValue(contract.getCommissionRate());
		else
			commissionRateValueLabel.setValue("");
		
		// 初始化主项信息
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
		contractSignDueDate.setValue("");
		if(contract.getContractSignDeadline()!=null){
			contractSignDueDate.setValue(sdf.format(contract.getContractSignDeadline()));
		}
		

		CommodityInfo();

		contractEventFileList.clear();
		contractEventFileList
				.addAll(contractEventFileService.findByEventLinkTypeAndEventLinkId("Offer", contract.getId()));

		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
		table.setPageLength(contractEventFileList.size());
	}

	// 编辑后信息的更新
	public void updateData() {
		intentionRef.setValue(contract.getContractId());
		roleValueBox.setValue(contract.getRoleId());
		statusValue.setValue(contract.getStatusId().getStatusName());

		counterpartyBox.setValue(contract.getOfferCounterparty());

		traderBox.setValue(contract.getTraderId());

		if (contract.getTraderId() != null) {
			List<CompanyTeam> teamList = userMemberService.findTeamByUserAndDepartmentName(contract.getTraderId(),
					"Business Department");

			TeamContainer.removeAllItems();
			TeamContainer.addAll(teamList);

			// 设置标题
			for (CompanyTeam team : teamList) {
				String teamNmae = StringUtils.ObjectToString(team.getName());
				String companyCode = "";
				if (team.getDepartment() != null && team.getDepartment().getCompany() != null)
					companyCode = StringUtils.ObjectToString(team.getDepartment().getCompany().getCompanyCode());

				costCenterBox.setItemCaption(team, teamNmae + "(" + companyCode + ")");
			}
		}

		costCenterBox.setValue(contract.getCostCenter());

		offerTypeBox.setValue(contract.getOfferType());
		offerDateDateField.setValue(contract.getOfferDate());
		operationUserBox.setValue(contract.getOperationUserId());

		paymentTermBox.setValue(contract.getPaymentTermId());
		brokerBox.setValue(contract.getBroker());
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	// 用于显示商品信息
	public void CommodityInfo() {
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		commodityLayout.removeAllComponents();
		if (resourceList.size() > 0) {
			int i = 1;
			for (Contractresource resourceItem : resourceList) {
				// 容器
				ERPPanel commodityPanel = new ERPPanel();
				commodityLayout.addComponent(commodityPanel);

				commodityPanel.addStyleName("erp-mr-10");

				if (contract.getRoleId() != null && contract.getRoleId().getId() != null
						&& contract.getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER) {
					StringBuffer sb = new StringBuffer();
					sb.append("Batch").append(i).append(":").append(resourceItem.getResourceRef())
							.append(" ResourceID: <").append(resourceItem.getCounterpartyResource() == null ? ""
									: resourceItem.getCounterpartyResource().getResourceRef())
							.append(">");

					commodityPanel.setHeader(sb.toString());
				} else
					commodityPanel.setHeader("Resource" + i + ": " + resourceItem.getResourceRef());

				commodityPanel.setWidth("");

				// gridview
				GridLayout commodityInfo = new GridLayout(4, 10);
				commodityInfo.addStyleName("erp-form-view");
				commodityInfo.setWidth("100%");
				commodityPanel.addBodyContent(commodityInfo);

				// ************ Line 1 ******************
				Label Commodity = new Label(StringConstants.COMMODITY);
				Commodity.addStyleName("erp-control-label");
				Label CommodityValue = new Label(commodityService.findById(resourceItem.getCommodityId()).getGroup().getName());
				CommodityValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(Commodity, 0, 0);
				commodityInfo.addComponent(CommodityValue, 1, 0);

				Label Brand = new Label(StringConstants.Brand);
				Brand.addStyleName("erp-control-label");
				Label BrandValue = new Label(commodityService.findById(resourceItem.getCommodityId()).getName());
				BrandValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(Brand, 2, 0);
				commodityInfo.addComponent(BrandValue, 3, 0);

				// ************ Line 2 ******************
				Label Quantity = new Label(StringConstants.QUANTITY);
				Quantity.addStyleName("erp-control-label");
				DecimalFormat df = new DecimalFormat("###,###,###,##0.000");
				Label QuantityValue = new Label(df.format(resourceItem.getQuantity()));
				QuantityValue.addStyleName("erp-form-control");
				Label Tolerance = new Label("+" + resourceItem.getTolerancePlus().toString() + "%/-"
						+ resourceItem.getToleranceMinus().toString() + "%");
				Tolerance.addStyleName("erp-form-control");
				commodityInfo.addComponent(Quantity, 0, 1);
				commodityInfo.addComponent(QuantityValue, 1, 1);
				commodityInfo.addComponent(Tolerance, 2, 1);
				
				if(resourceItem.getContract().getRoleId().getId() == 1){
					Label buyback = new Label(StringConstants.BuyBack);
					buyback.addStyleName("erp-control-label");
					commodityInfo.addComponent(buyback, 2, 4);
					Label buybackValue = new Label(
							resourceItem.getBuyback() == null ? "false" : resourceItem.getBuyback());
					buybackValue.addStyleName("erp-form-control");
					commodityInfo.addComponent(buybackValue,3,4);
				}
				// ************ Line 3 ******************
				Label unitLabel = new Label(StringConstants.Unit);
				unitLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(unitLabel, 0, 2);
				Label unitValue = new Label(resourceItem.getUint() == null ? "" : resourceItem.getUint().getName());
				unitValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(unitValue, 1, 2);

				Label currency = new Label(StringConstants.Currency);
				currency.addStyleName("erp-control-label");
				Label cuurencyValue = new Label(
						resourceItem.getCurrency() == null ? "" : resourceItem.getCurrency().getName());
				cuurencyValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(currency, 2, 2);
				commodityInfo.addComponent(cuurencyValue, 3, 2);

				// ************ Line 4 ******************
				Label priceshortform = new Label(StringConstants.Price_Short_Form);
				priceshortform.addStyleName("erp-control-label");
				Label priceshortformValue = new Label(resourceItem.getPriceDetail());
				priceshortformValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(priceshortform, 0, 3);
				commodityInfo.addComponent(priceshortformValue, 1, 3, 3, 3);

				// ************ Line 5 ******************
				Label priceformula = new Label(StringConstants.Price_Detail);
				priceformula.addStyleName("erp-control-label");
				Label priceformulaValue = new Label(resourceItem.getPriceFormula());
				priceformulaValue.addStyleName("erp-form-control");
				priceformulaValue.setWidth("100%");
				commodityInfo.addComponent(priceformula, 0, 4);
				commodityInfo.addComponent(priceformulaValue, 1, 4);

				// ************ Line 6 ******************
				// Load Port
				Label loadPortLabel = new Label(StringConstants.Load_Port);
				loadPortLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(loadPortLabel, 0, 5);
				Label loadPortValue = new Label(
						resourceItem.getLoadPort() == null ? "" : resourceItem.getLoadPort().getName());
				loadPortValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(loadPortValue, 1, 5);

				// Load Port
				Label dischargingPortLabel = new Label(StringConstants.Discharging_Port);
				dischargingPortLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(dischargingPortLabel, 2, 5);
				Label dischargingPortValue = new Label(
						resourceItem.getDischargingPort() == null ? "" : resourceItem.getDischargingPort().getName());
				dischargingPortValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(dischargingPortValue, 3, 5);

				// ************ Line 7 ******************
				// Load Port
				Label laycanStartDateLabel = new Label(StringConstants.Laycan_Start_Date);
				laycanStartDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(laycanStartDateLabel, 0, 6);

				SimpleDateFormat fomater = new SimpleDateFormat("yyyy-MM-dd hh:MM:ss");
				Label laycanStartDateValue;
				if (resourceItem.getLaycanStartDate() != null)
					laycanStartDateValue = new Label(fomater.format(resourceItem.getLaycanStartDate()));
				else
					laycanStartDateValue = new Label("");
				laycanStartDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(laycanStartDateValue, 1, 6);

				// Load Port
				Label laycanEndDateLabel = new Label(StringConstants.Laycan_End_Date);
				laycanEndDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(laycanEndDateLabel, 2, 6);
				Label laycanEndDateValue;
				if (resourceItem.getLaycanEndDate() != null)
					laycanEndDateValue = new Label(fomater.format(resourceItem.getLaycanEndDate()));
				else
					laycanEndDateValue = new Label("");
				laycanEndDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(laycanEndDateValue, 3, 6);

				// ************ Line 8 ******************
				// Latest shipment Date
				Label latestShipmentDateLabel = new Label(StringConstants.Latest_shipment_Date);
				latestShipmentDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(latestShipmentDateLabel, 0, 7);
				Label latestShipmentDateValue;
				if (resourceItem.getLatestShipmentDate() != null)
					latestShipmentDateValue = new Label(fomater.format(resourceItem.getLatestShipmentDate()));
				else
					latestShipmentDateValue = new Label();
				latestShipmentDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(latestShipmentDateValue, 1, 7);

				// Latest Arrival Date
				Label latestArrivalPeriodDateLabel = new Label(StringConstants.Latest_Arrival_Date);
				latestArrivalPeriodDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(latestArrivalPeriodDateLabel, 2, 7);
				Label latestArrivalPeriodDateValue;
				if (resourceItem.getLatestArrivalPeriodDate() != null)
					latestArrivalPeriodDateValue = new Label(fomater.format(resourceItem.getLatestArrivalPeriodDate()));
				else
					latestArrivalPeriodDateValue = new Label();
				latestArrivalPeriodDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(latestArrivalPeriodDateValue, 3, 7);

				// ************ Line 9 ******************
				// Incoterms
				Label incotermsLabel = new Label(StringConstants.Incoterms);
				incotermsLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(incotermsLabel, 0, 8);
				Label incotermsValue = new Label(
						resourceItem.getIncoterms() == null ? "" : resourceItem.getIncoterms().getName());
				incotermsValue.addStyleName("erp-form-control");
				incotermsValue.setWidth("100%");
				commodityInfo.addComponent(incotermsValue, 1, 8, 3, 8);

				// ************ Line 10 ******************
				// Notes
				Label memoLabel = new Label(StringConstants.Notes);
				memoLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(memoLabel, 0, 9);
				Label memoValue = new Label(resourceItem.getMemo() == null ? "" : resourceItem.getMemo());
				memoValue.addStyleName("erp-form-control");
				memoValue.setWidth("100%");
				commodityInfo.addComponent(memoValue, 1, 9, 3, 9);

				i++;
			}

		}

	}

}
