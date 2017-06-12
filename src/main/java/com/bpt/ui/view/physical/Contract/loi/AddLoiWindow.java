package com.bpt.ui.view.physical.Contract.loi;

import java.io.ByteArrayInputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpHelper;
import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Loi;
import com.bpt.entity.Port;
import com.bpt.entity.User;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceHistService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LoiService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.ContractView;
import com.bpt.ui.view.physical.Contract.loi.template.ExcelTemplate;
import com.bpt.ui.view.physical.Contract.loi.template.IssueContactSheet;
import com.bpt.util.FileUtil;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddLoiWindow extends Window {

	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private LoiService loiService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private DisportDeclarationService disportDeclarationService;
	@Autowired
	private BLDDMappingService blDDMappingService;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FormService formService;

	private ComboBox resourceValue;
	private Label vesselValue;
	private Label brandValue;
	private Label blAmountValue;
	private Label blDateValue;
	private ComboBox importDeliverValue;
	private ComboBox issuerValue;
	private ComboBox importIssuerValue;
	private Label agentValue;
	private ComboBox disportValue;
	private Label agentNominationValue;
	private Label vesselMovementValue;
	private Label lcStatusValue;
	private Label counterPartyValue;
	private Label lcCounterPartyValue;
	private ComboBox deliverValue;
	private TextField remarkValue;
	private Button submit;
	private Button save;
	private BeanItemContainer<Contractresource> resourceContainer;
	private BeanItemContainer<Company> deliverContainer;
	private BeanItemContainer<Port> portContainer;
	private Loi loi;
	private Contract contract;
	
	@Autowired
	private ApplicationContext context;

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	public void initData(Loi loi) {
		this.loi = loi;
		this.contract = loi.getContract();
		
		List<Contractresource> ContractresourceList = contractresourceService.findByContract(contract);
		resourceContainer.removeAllItems();
		resourceContainer.addAll(ContractresourceList);
		
		Company psu = new Company();
		psu.setId(ItemConstants.COMPANY_PSU);
		
		resourceValue.setValue(loi.getResource());
		disportValue.setValue(loi.getDisport());
		if(loi.getRemark()!=null){
			remarkValue.setValue(loi.getRemark());
		}else{
			remarkValue.setValue("");
		}
		
		
		if(loi.getDeliver()!=null){
			deliverValue.setValue(loi.getDeliver());
		}else{
			deliverValue.setValue(psu);
		}
		
		if(loi.getImportIssuer()!=null){
			importIssuerValue.setValue(loi.getImportIssuer());
		}else{
			importIssuerValue.setValue(psu);
		}
		
		if(loi.getIssuer()!=null){
			issuerValue.setValue(loi.getIssuer());
		}
		
		if(loi.getImportDeliver()!=null){
			importDeliverValue.setValue(loi.getImportDeliver());
		}else{
			importDeliverValue.setValue(contract.getCounterpartyId());
		}
		
	}
	
	private void initEvent() {
		submit.addClickListener(e -> {
			loi.setContract(contract);
			loi.setResource((Contractresource) resourceValue.getValue());
			loi.setDeliver((Company) deliverValue.getValue());
			loi.setDisport((Port)disportValue.getValue());
			loi.setIssuer((Company) issuerValue.getValue());
			loi.setImportDeliver((Company) importDeliverValue.getValue());
			loi.setImportIssuer((Company) importIssuerValue.getValue());
			loi.setRemark(remarkValue.getValue());
			
			Item loiStatus = new Item();
			loiStatus.setId(ItemConstants.LOI_STATUS_PENDING);
			loi.setStatus(loiStatus);
			loiService.save(loi);
			
			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
						.processDefinitionKey("LOIConfirm").latestVersion().singleResult();

			Map<String, String> variables = new HashMap<String, String>();
			variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
			variables.put("eventType", "LOI");
			variables.put("eventAction", "Submit");
			variables.put("eventUser", getCurrentUser().getUserid());
			variables.put("eventId", new Integer(loi.getId()).toString());

			formService.submitStartFormData(processDefintition.getId(), variables);
			
			/*
			// 2017-03-08 BE-101
			ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();

			contractShipmentEvent.setContract(loi.getContract());
			Item event = new Item();
			event.setId(ItemConstants.ITEM_LOI);
			contractShipmentEvent.setEventId(event);
			contractShipmentEvent.setEventTime(new Date());
			IssueContactSheet issueContactSheet = context.getBean(IssueContactSheet.class);
			// 合同模版
			ExcelTemplate excelTemplate = context.getBean(ExcelTemplate.class);
			// 根据合同数据以及模板文件，进行初始化
			excelTemplate.initData(issueContactSheet.getConfig(loi), "LOI_Issue_Contact_Sheet.xlsx");
			// 生成处理后的数据
			ByteArrayInputStream inputStream = (ByteArrayInputStream) excelTemplate.getStream();
			// 生成新文件名，保存到FTP中的文件名
			String newFilename = UUID.randomUUID().toString() + "."
					+ FileUtil.getExtensionName("LOI_Issue_Contact_Sheet.xlsx");
			// FTP文件处理器
			FtpHelper ftpHelper = context.getBean(FtpHelper.class, "/ERP/EventFile/");
			ftpHelper.storeFile(newFilename, inputStream);

			Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
			ContractEventFile contractEventFile = new ContractEventFile();
			contractEventFile.setFileLocation(newFilename);
			contractEventFile.setFileDescription("模版生成文件");
			contractEventFile.setFileName(newFilename);
			contractEventFileList.add(contractEventFile);

			contractShipmentEventService.save(contractShipmentEvent, contractEventFileList);
			 */
			commitAfter();
		});
		
		save.addClickListener(e -> {
			loi.setContract(contract);
			loi.setResource((Contractresource) resourceValue.getValue());
			loi.setDeliver((Company) deliverValue.getValue());
			loi.setDisport((Port)disportValue.getValue());
			loi.setIssuer((Company) issuerValue.getValue());
			loi.setImportDeliver((Company) importDeliverValue.getValue());
			loi.setImportIssuer((Company) importIssuerValue.getValue());
			loi.setRemark(remarkValue.getValue());
			
			if(loi.getStatus() == null){
				Item loiStatus = new Item();
				loiStatus.setId(ItemConstants.LOI_STATUS_DRAFT);
				loi.setStatus(loiStatus);
				loiService.save(loi);
			}
			
			commitAfter();
		});
		
		save.setVisible(true);
		submit.setVisible(true);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	
	// 提交后关闭
	private void commitAfter() {
		close();
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getLoiView().refresh();
	}

	private void initUI() {
		setModal(true);
		center();

		Panel panel = new Panel();
		setContent(panel);
		//panel.addStyleName("erp-p-0 erp-nobackground erp-noshadow erp-noborder");
		setCaption(StringConstants.LOI_INFO);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
		
		ERPPanel basicInfoPanel = new ERPPanel();
		mainLayout.addComponent(basicInfoPanel);
		mainLayout.setExpandRatio(basicInfoPanel, 3.0f);
		
		// 输入组件
		GridLayout gridLayout = buildGridLayout();

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		// submit.setWidth("100px");
		submit.addStyleName("erp-btn erp-primary");
		
		save = new Button(StringConstants.Save_Draft);
		save.addStyleName("erp-btn erp-dark");

		basicInfoPanel.addBodyContent(gridLayout);
		// 操作Layout
		HorizontalLayout actionLayout = new HorizontalLayout();
		actionLayout.addStyleName("erp-mb-15 erp-mr-5");

		actionLayout.addComponents(save, submit);

		mainLayout.addComponents(actionLayout);
		mainLayout.setComponentAlignment(actionLayout, Alignment.MIDDLE_CENTER);
		save.setEnabled(true);
		submit.setEnabled(true);
	}

	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 7);
		gridLayout.setSpacing(true);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");
		// 编号
		Label resourceLabel = new Label(StringConstants.RESOURCE_REF);
		resourceLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(resourceLabel, 0, 0);

		resourceValue = new ComboBox();
		resourceContainer = new BeanItemContainer<Contractresource>(Contractresource.class);
		resourceValue.setContainerDataSource(resourceContainer);
		resourceValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		resourceValue.setItemCaptionPropertyId("resourceRef");
		resourceValue.setRequired(true);
		resourceValue.setRequiredError("Resource Ref can not be null.");
		resourceValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(resourceValue, 1, 0);
		
		resourceValue.addValueChangeListener(e -> {
			if(resourceValue.getValue()!=null){
				disportValue.removeAllItems();
				List<DisportDeclaration> ddList = disportDeclarationService.findByResourceCounterpartyResource((Contractresource)resourceValue.getValue());
				List<Port> portList = new Vector();
				for(DisportDeclaration dd:ddList){
					if(!portList.contains(dd.getPort())){
						portList.add(dd.getPort());
					}
				}
				portContainer.addAll(portList);
				
				brandValue.setValue(((Contractresource)resourceValue.getValue()).getCommodity().getName());
				
				Item vnEvent = new Item();
				vnEvent.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
				List<ContractShipmentEvent> mvList = contractShipmentEventService.findByContractresourceAndEventId((Contractresource) resourceValue.getValue(), vnEvent);
				if(mvList.size() > 0 && mvList.get(0).getVessel()!=null){
					vesselValue.setValue(mvList.get(0).getVessel().getName());
				}else{
					vesselValue.setValue("");
				}
				
			}else{
				portContainer.removeAllItems();
			}
		});

		// 船名
		Label vesselLabel = new Label(StringConstants.Vessel);
		vesselLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(vesselLabel, 2, 0);
		
		vesselValue = new Label();	
		gridLayout.addComponent(vesselValue, 3, 0);
		
		//品名
		Label comodityLabel = new Label(StringConstants.Brand);
		comodityLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(comodityLabel, 4, 0);
		
		brandValue = new Label();
		gridLayout.addComponent(brandValue, 5, 0);
		
		//提单日
		Label blDateLabel = new Label(StringConstants.BL_Date);
		blDateLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(blDateLabel, 2, 1);
		
		blDateValue = new Label();
		gridLayout.addComponent(blDateValue, 3, 1);
		
		//卸港
		Label disportLabel = new Label(StringConstants.Port_of_Discharge);
		disportLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(disportLabel, 0, 1);
		
		disportValue = new ComboBox();
		portContainer = new BeanItemContainer<Port>(Port.class);
		disportValue.setContainerDataSource(portContainer);
		disportValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		disportValue.setItemCaptionPropertyId("name");
		disportValue.setRequired(true);
		disportValue.setRequiredError("Discharge Port can not be null.");
		disportValue.setNullSelectionAllowed(false);	
		gridLayout.addComponent(disportValue, 1, 1);
		
		disportValue.addValueChangeListener(e -> {
			SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");
			DecimalFormat decimalFormat=new DecimalFormat("#,###.00");
			blDateValue.setValue("");
			blAmountValue.setValue("");
			lcStatusValue.setValue("");
			Contractresource resource = (Contractresource)resourceValue.getValue();
			String blAmount = "";
			Port disport = (Port) disportValue.getValue();
			List<DisportDeclaration> ddList = disportDeclarationService.findByResourceCounterpartyResourceAndPortName(resource, disport.getName());
			for(DisportDeclaration dd:ddList){
				List<BLDDMapping> blddList = blDDMappingService.findByDisportDeclaration(dd);
				for(BLDDMapping bldd:blddList){
					Ladingbill bl = bldd.getBl();
					if(bl!=null){
						blDateValue.setValue(sdf.format(bl.getIssueDate()));
						
						Contract sellContract = bldd.getDisportDeclaration().getResource().getContract();
						issuerValue.setValue(sellContract.getCounterpartyId());
						counterPartyValue.setValue(sellContract.getCounterpartyId().getCompanyName());
						lcCounterPartyValue.setValue(sellContract.getShipCounterpartyId().getCompanyName());
						deliverValue.setValue(sellContract.getCounterpartyId().getCompanyName());
						
						List<LcResourceMapping> lcResourceMappings = lcResourceService.findByResource(bldd.getDisportDeclaration().getResource());
						
						for(LcResourceMapping lcMap:lcResourceMappings){
							if(lcMap.getLetterofcredit().getStatus().getId()!=ItemConstants.ITEM_LC_BANK_Cancel &&
									lcMap.getLetterofcredit().getStatus().getId()!=ItemConstants.ITEM_LC_BANK_REJECT){
								lcStatusValue.setValue(lcMap.getLetterofcredit().getStatus().getName());
							}
						}
					}
					blAmount = blAmount + decimalFormat.format(bldd.getAmount()) + "/";
				}
				if(blAmount.length()>1){
					blAmount = blAmount.substring(0, blAmount.length()-1);
				}
				agentValue.setValue(dd.getDisportAgent().getCompanyNameCn());
				agentNominationValue.setValue(dd.getAgentNominator().getCompanyName());
				blAmountValue.setValue(blAmount);
			}
			
			Item movementEvent = new Item();
			movementEvent.setId(ItemConstants.ITEM_VESSEL_MOVEMENT);
			List<ContractShipmentEvent> mvList = contractShipmentEventService.findByContractresourceAndEventId(resource, movementEvent);
			if(mvList.size() > 0){
				vesselMovementValue.setValue(mvList.get(0).getDetail()+" "+sdf.format(mvList.get(0).getEventTime()));
			}else{
				vesselMovementValue.setValue("");
			}
			
		});
		
		//提单量
		Label blAmountLabel = new Label(StringConstants.BL_Amount);
		blAmountLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(blAmountLabel, 4, 1);
		
		blAmountValue = new Label();
		gridLayout.addComponent(blAmountValue, 5, 1);
		
		// 代理
		Label agentLabel = new Label(StringConstants.Agent);
		agentLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(agentLabel, 0, 2);
		
		agentValue = new Label();
		gridLayout.addComponent(agentValue, 1,2);

		//代理提名
		Label agentNominationLabel = new Label(StringConstants.Agent_Nominator);
		agentNominationLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(agentNominationLabel, 2, 2);
		
		agentNominationValue = new Label();
		gridLayout.addComponent(agentNominationValue, 3, 2);
		
		//船动态
		Label vesselMovementLabel = new Label(StringConstants.Vessel_Movement);
		vesselMovementLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(vesselMovementLabel, 4, 2);
		
		vesselMovementValue = new Label();
		gridLayout.addComponent(vesselMovementValue, 5, 2);
		
		//合同方
		Label counterPartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counterPartyLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(counterPartyLabel, 0, 3);
		
		counterPartyValue = new Label();	
		gridLayout.addComponent(counterPartyValue, 1, 3);

		//开证方
		Label lcCounterPartyLabel = new Label(StringConstants.LC_ISSUER);
		lcCounterPartyLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(lcCounterPartyLabel, 2, 3);
		
		lcCounterPartyValue = new Label();	
		gridLayout.addComponent(lcCounterPartyValue, 3, 3);
		
		//开证状态
		Label lcStatusLabel = new Label(StringConstants.LC_Status);
		lcStatusLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(lcStatusLabel, 4, 3);
		
		lcStatusValue = new Label();
		gridLayout.addComponent(lcStatusValue, 5, 3);

		// 下家签发
		Label deliverLabel = new Label(StringConstants.Export_Deliver);
		deliverLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(deliverLabel, 0, 4);

		deliverContainer = new BeanItemContainer<Company>(Company.class);
		deliverContainer.removeAllItems();
		List<Company> AdvisingTradeValueList = companyService.findByCompanyTypeId(ItemConstants.ITEM_COMMERCIAL_TRADER);
		deliverContainer.addAll(AdvisingTradeValueList);
		deliverValue = new ComboBox();
		deliverValue.setContainerDataSource(deliverContainer);
		deliverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		deliverValue.setItemCaptionPropertyId("companyCode");
		deliverValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(deliverValue, 1, 4);
		
		// 下家接受
		Label issuerLabel = new Label(StringConstants.Export_Issuer);
		issuerLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(issuerLabel, 2, 4);

		issuerValue = new ComboBox();
		issuerValue.setContainerDataSource(deliverContainer);
		issuerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		issuerValue.setItemCaptionPropertyId("companyCode");
		issuerValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(issuerValue, 3, 4);
		
		// 下家签发
		Label importDeliverLabel = new Label(StringConstants.Import_Deliver);
		importDeliverLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(importDeliverLabel, 0, 5);

		importDeliverValue = new ComboBox();
		importDeliverValue.setContainerDataSource(deliverContainer);
		importDeliverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		importDeliverValue.setItemCaptionPropertyId("companyCode");
		importDeliverValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(importDeliverValue, 1, 5);
		
		// 下家接受
		Label importIssuerLabel = new Label(StringConstants.Import_Issuer);
		importIssuerLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(importIssuerLabel, 2, 5);

		importIssuerValue = new ComboBox();
		importIssuerValue.setContainerDataSource(deliverContainer);
		importIssuerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		importIssuerValue.setItemCaptionPropertyId("companyCode");
		importIssuerValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(importIssuerValue, 3, 5);

		// 状态
		Label remarkLabel = new Label(StringConstants.Remark);
		importIssuerLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(remarkLabel, 0, 6);

		remarkValue = new TextField();
		remarkValue.setWidth("80%");
		gridLayout.addComponent(remarkValue, 1,6,5,6);

		return gridLayout;
	}
}
