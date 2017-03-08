package com.bpt.ui.view.physical.Contract.loi;

import java.io.ByteArrayInputStream;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpHelper;
import com.bpt.entity.Company;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.Loi;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ItemService;
import com.bpt.service.LoiService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.loi.template.ExcelTemplate;
import com.bpt.ui.view.physical.Contract.loi.template.IssueContactSheet;
import com.bpt.util.FileUtil;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.GridLayout;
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
	
	private TextField idValue;
	private ComboBox agentValue;
	private ComboBox deliverValue;
	private ComboBox statusValue;
	private TextField remarkValue;
	private Button submit;
	private BeanItemContainer<Company> agentContainer;
	private BeanItemContainer<Company> deliverContainer;
	private BeanItemContainer<Item> statusContainer;
	private Loi loi;

	@SuppressWarnings("unused")
	private ApplicationContext context;
	
	public AddLoiWindow(@Autowired ApplicationContext context) {
		this.context = context;
	}
	
	@PostConstruct
	private void init() {
		
		
		initUI();
		initEvent();
		initData();
	}

	private void initData() {
		agentContainer.removeAllItems();
		agentContainer.addAll(companyService.findByCompanyTypeId(ItemConstants.ITEM_INSURANCE));

		deliverContainer.removeAllItems();
		deliverContainer.addAll(companyService.findByCompanyTypeId(ItemConstants.ITEM_TRADER));

		statusContainer.removeAllItems();
		statusContainer.addAll(itemService.findByGroup(ItemConstants.GROUP_LOI_STATUS));
	}

	public void initData(Loi loi) {
		this.loi = loi;
		if (loi.getId() != null)
			idValue.setValue(loi.getId().toString());
		if (loi.getAgent() != null)
			agentValue.setValue(loi.getAgent());
		if (loi.getDeliver() != null)
			deliverValue.setValue(loi.getDeliver());
		if (loi.getStatus() != null)
			statusValue.setValue(loi.getStatus());
		if (loi.getRemark() != null)
			remarkValue.setValue(loi.getRemark());
	}

	private void initEvent() {
		submit.setEnabled(false);
		submit.addClickListener(e -> {
			loi.setAgent((Company) agentValue.getValue());
			loi.setDeliver((Company) deliverValue.getValue());
			loi.setStatus((Item) statusValue.getValue());
			loi.setRemark(remarkValue.getValue());
			
			loiService.save(loi);
			
			// 2017-03-08 BE-101
			ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();
			
			contractShipmentEvent.setContract(loi.getContract());
			
			Item event = new Item();
			event.setId(ItemConstants.ITEM_LC_SENT);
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
			String newFilename = UUID.randomUUID().toString() + "." + FileUtil.getExtensionName("LOI_Issue_Contact_Sheet.xlsx");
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
			
			commitAfter();
		});
		
		submit.setEnabled(true);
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

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		// 输入组件
		GridLayout gridLayout = buildGridLayout();

		// 提交
		submit = new Button("Submit");
		//submit.setWidth("100px");
		submit.addStyleName("erp-btn erp-dark");

		mainLayout.addComponents(gridLayout, submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
	}

	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 5);
		gridLayout.setSpacing(true);

		// 编号
		Label idLabel = new Label("ID");
		gridLayout.addComponent(idLabel, 0, 0);

		idValue = new TextField();
		idValue.setEnabled(false);
		gridLayout.addComponent(idValue, 1, 0);

		// 代理
		Label agentLabel = new Label("Agent");
		gridLayout.addComponent(agentLabel, 0, 1);

		agentContainer = new BeanItemContainer<Company>(Company.class);
		agentValue = new ComboBox();
		agentValue.setContainerDataSource(agentContainer);
		agentValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		agentValue.setItemCaptionPropertyId("companyCode");
		agentValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(agentValue, 1, 1);

		// 代理
		Label deliverLabel = new Label("Deliver");
		gridLayout.addComponent(deliverLabel, 0, 2);

		deliverContainer = new BeanItemContainer<Company>(Company.class);
		deliverValue = new ComboBox();
		deliverValue.setContainerDataSource(deliverContainer);
		deliverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		deliverValue.setItemCaptionPropertyId("companyCode");
		deliverValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(deliverValue, 1, 2);

		// 状态
		Label statusLabel = new Label("Status");
		gridLayout.addComponent(statusLabel, 0, 3);

		statusContainer = new BeanItemContainer<Item>(Item.class);
		statusValue = new ComboBox();
		statusValue.setContainerDataSource(statusContainer);
		statusValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		statusValue.setItemCaptionPropertyId("name");
		statusValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(statusValue, 1, 3);

		// 状态
		Label remarkLabel = new Label("Remark");
		gridLayout.addComponent(remarkLabel, 0, 4);

		remarkValue = new TextField();
		gridLayout.addComponent(remarkValue, 1, 4);

		return gridLayout;
	}
}
