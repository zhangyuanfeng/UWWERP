package com.bpt.ui.view.physical.Contract.LandBilling;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.StringJoiner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.BLMapping;
import com.bpt.entity.BLPool;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.Commodity;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.User;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLPoolService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BLTransferService;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.ui.view.physical.Contract.LC.UpdateLCPresent;
import com.bpt.ui.view.physical.Contract.LandBilling.template.BLConfirmationReceipt;
import com.bpt.ui.view.physical.Contract.transfer.template.ConfirmationReceipt;
import com.bpt.ui.view.report.LCforcast.ExportLCPresentView;
import com.bpt.util.DownloaderUtil;
import com.bpt.util.ERPPanel;
import com.bpt.util.downloader.StreamSourceAsWordTemplate;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractDetailLandBillingView extends CustomComponent implements LandBillingRefresh {

	private ApplicationContext context;
	
	private Contract contract;
	
	private BLResourceMappingService blResourceMappingService;
	
	private BLPoolService blPoolService;
	
	private BLMappingService blMappingService;
	
	private BLDDMappingService blDDMappingService;
	
	private ContractInvoiceService contracctInvoiceService;
	
	private CommodityService commodityService;
		
	// 2017-02-24 BE-67
	private ERPPanel panel;
	
	private BeanItemContainer<Ladingbill> container;
	
	private Table table;
	
	private Button downloadBtn;

	public ContractDetailLandBillingView(@Autowired ApplicationContext context) {
		this.context = context;
		contract = new Contract();

		blResourceMappingService = context.getBean(BLResourceMappingService.class);
		
		blPoolService = context.getBean(BLPoolService.class);
		
		blMappingService = context.getBean(BLMappingService.class); 
		
		blDDMappingService = context.getBean(BLDDMappingService.class); 
		
		commodityService =  context.getBean(CommodityService.class); 

		setCaption(StringConstants.BL);
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		setCompositionRoot(mainLayout);
		mainLayout.addStyleName("erp-box-block erp-p-15");
		mainLayout.setSizeFull();

		// 2017-02-24 BE-67
		// 自定义容器
		panel = new ERPPanel();
		mainLayout.addComponent(panel);
		panel.setHeader(StringConstants.CONTRACT_REFERENCE);
		
		// 表格
		table = new Table();
		panel.addBodyContent(table);
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");
		
		// 下载按钮
		downloadBtn = new Button("Download : Generate Letter");
		downloadBtn.addStyleName("erp-btn erp-primary");
		downloadBtn.setIcon(FontAwesome.DOWNLOAD);
		mainLayout.addComponents(downloadBtn);
		mainLayout.setComponentAlignment(downloadBtn, Alignment.MIDDLE_RIGHT);
		
		container = new BeanItemContainer<Ladingbill>(Ladingbill.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("blRef", StringConstants.BL_Ref);
		table.setColumnHeader("commodiy", StringConstants.COMMODITY);
		table.setColumnHeader("weight", StringConstants.BL_WEIGHT);
		table.setColumnHeader("blStatus", StringConstants.BL_STATUS);
		table.setColumnHeader("paymentMode", StringConstants.PAYMENT_MODE);
		table.setColumnHeader("issueDate", StringConstants.ISSUE_DATE);
		table.setColumnHeader("loadingPort", StringConstants.LOADING_PORT);
		table.setColumnHeader("dischargePort", StringConstants.DISCHARGING_PORT);
		table.setColumnHeader("Action", StringConstants.ACTION);

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		DecimalFormat df = new DecimalFormat("##,###,###.000");
		
		table.addGeneratedColumn("weight", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Ladingbill elementData = (Ladingbill) itemId;
				if (elementData.getWeight() != null) {
					return new Label(df.format(elementData.getWeight()));
				} else {
					return new Label();
				}

			}
		});
		
		table.addGeneratedColumn("commodiy", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Ladingbill elementData = (Ladingbill) itemId;
				BLResourceMapping blmaping = blResourceMappingService.findByLadingbill(elementData);
				if(blmaping!=null){
					Contractresource resource = blmaping.getContractResource();
					Commodity commodity =  commodityService.findById(resource.getCommodityId());
					if(commodity!=null) {
						return new Label(commodity.getName());
					}else {
						return new Label();
					}
				}else {
					return new Label();
				}
			}
		});
		
		table.addGeneratedColumn("paymentMode", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Ladingbill elementData = (Ladingbill) itemId;
				BLResourceMapping blmaping = blResourceMappingService.findByLadingbill(elementData);
				if(blmaping!=null){
					Contractresource resource = blmaping.getContractResource();
					ContractInvoice invoice = contracctInvoiceService.findByResourceProPaymentMode(resource);
					if(invoice!=null)
						return new Label(invoice.getPaymentMode().getName());
				} 
				
				return new Label();
			}
		});
		
		table.addGeneratedColumn("blStatus", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Ladingbill elementData = (Ladingbill) itemId;
				
				BLPool blPool = blPoolService.findByLadingbill(elementData);
				if(blPool==null){
					BLMapping blMapping = blMappingService.findByChildBL(elementData);
					if(blMapping!=null){
						blPool = blPoolService.findByLadingbill(blMapping.getParentBL());
					}
				}
				if(blPool==null){
					List<Ladingbill> blList = blMappingService.findByParentBL(elementData);
					for(Ladingbill bl:blList){
						blPool = blPoolService.findByLadingbill(bl);
						if(blPool!=null)
							break;
					}
				}
				if (blPool != null) {
					return new Label(blPool.getStatus().getName());
				} else {
					return new Label("Issued");
				}
			}
		});
		
		table.addGeneratedColumn("issueDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Ladingbill elementData = (Ladingbill) itemId;
				if (elementData.getIssueDate() != null) {
					return new Label(sdf.format(elementData.getIssueDate()));
				} else {
					return new Label();
				}

			}
		});

		table.addGeneratedColumn("loadingPort", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Ladingbill elementData = (Ladingbill) itemId;
				if (elementData.getLoadingPort() != null)
					return new Label(elementData.getLoadingPort().getName());
				else
					return new Label();
			}
		});

		table.addGeneratedColumn("dischargePort", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Ladingbill elementData = (Ladingbill) itemId;
				List<BLDDMapping> blDDList = blDDMappingService.findByBl(elementData);
				if(blDDList.size()==0){
					List<Ladingbill> blList = blMappingService.findByParentBL(elementData);
					for(Ladingbill bl:blList){
						blDDList.addAll(blDDMappingService.findByBl(bl));
					}
				}
				if(blDDList.size()>0){
					StringJoiner result = new StringJoiner("/");
					for(BLDDMapping blDD:blDDList){
						if(blDD.getDisportDeclaration()!=null&&blDD.getDisportDeclaration().getPort()!=null)
							result.add(blDD.getDisportDeclaration().getPort().getName());
					}
					return new Label(result.toString());
				}
				else if (elementData.getDischargePort() != null){
					return new Label(elementData.getDischargePort().getName());
				}
				else{
					return new Label();
				}
			}
		});

		table.addGeneratedColumn("Action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Ladingbill elementData = (Ladingbill) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();

				Button BrowseBtn = new Button(StringConstants.Browse);
				operationLayout.addComponent(BrowseBtn);
				BrowseBtn.setStyleName("link");
				BrowseBtn.addClickListener(e -> {
					BrowseContractLandBillingWindow browseWindow = new BrowseContractLandBillingWindow();
					browseWindow.initBrowseData(elementData);
					browseWindow.setWidth("500px");
					UI.getCurrent().addWindow(browseWindow);
				});

				if(contract.getRoleId().getId()== ItemConstants.ITEM_ROLE_SELLER){
					Ladingbill importBL = blMappingService.findParentByChildBL(elementData);
					if(importBL!=null){
						BLPool blpool = blPoolService.findByLadingbill(importBL);
						if(blpool==null){
							Button DADPBtn = new Button("DADP");
							operationLayout.addComponent(DADPBtn);
							DADPBtn.setStyleName("link");
							DADPBtn.addClickListener(e -> {
								
								UpdateDHLNoWindow window = new UpdateDHLNoWindow(context);				
								window.initDate(importBL,ItemEnum.getInstance().BL_DA.getItem());
								UI.getCurrent().addWindow(window);
								
								window.addCloseListener(e2->{
									refresh(contract);	
								});
								
							});
							
							Button LCBtn = new Button("LC");
							operationLayout.addComponent(LCBtn);
							LCBtn.setStyleName("link");
							LCBtn.addClickListener(e -> {
								UpdateDHLNoWindow window = new UpdateDHLNoWindow(context);				
								window.initDate(importBL,ItemEnum.getInstance().BL_LC.getItem());
								UI.getCurrent().addWindow(window);
								
								window.addCloseListener(e2->{
									refresh(contract);	
								});
							});
						}else if(blpool.getStatus().getId().intValue() == ItemEnum.getInstance().BL_DA.getItem().getId().intValue()
								|| blpool.getStatus().getId().intValue() == ItemEnum.getInstance().BL_LC.getItem().getId().intValue()) {
							
							Button LCBtn = new Button("LC");
							operationLayout.addComponent(LCBtn);
							LCBtn.setStyleName("link");
							LCBtn.addClickListener(e -> {
								UpdateDHLNoWindow window = new UpdateDHLNoWindow(context);				
								window.initDate(importBL,ItemEnum.getInstance().BL_LC.getItem());
								UI.getCurrent().addWindow(window);
								
								window.addCloseListener(e2->{
									refresh(contract);	
								});
							});
							
							Button DADPBtn = new Button("DADP");
							operationLayout.addComponent(DADPBtn);
							DADPBtn.setStyleName("link");
							DADPBtn.addClickListener(e -> {
								
								UpdateDHLNoWindow window = new UpdateDHLNoWindow(context);				
								window.initDate(importBL,blpool.getStatus());
								UI.getCurrent().addWindow(window);
								
								window.addCloseListener(e2->{
									refresh(contract);	
								});
								
							});
						}else if(blpool.getStatus().getId().intValue() == ItemEnum.getInstance().BL_READY_FOR_COLLECTION.getItem().getId().intValue()){
							Button DADPBtn = new Button("Edit");
							operationLayout.addComponent(DADPBtn);
							DADPBtn.setStyleName("link");
							DADPBtn.addClickListener(e -> {
								
								UpdateDHLNoWindow window = new UpdateDHLNoWindow(context);				
								window.initDate(importBL,ItemEnum.getInstance().BL_DA.getItem());
								UI.getCurrent().addWindow(window);
								
								window.addCloseListener(e2->{
									refresh(contract);	
								});
							});
							
							Button LCBtn = new Button("LC");
							operationLayout.addComponent(LCBtn);
							LCBtn.setStyleName("link");
							LCBtn.addClickListener(e -> {
								UpdateDHLNoWindow window = new UpdateDHLNoWindow(context);				
								window.initDate(importBL,ItemEnum.getInstance().BL_LC.getItem());
								UI.getCurrent().addWindow(window);
								
								window.addCloseListener(e2->{
									refresh(contract);	
								});
							});
							
							Button DABtn = new Button("DA");
							operationLayout.addComponent(DABtn);
							DABtn.setStyleName("link");
							DABtn.addClickListener(e -> {
								UpdateDHLNoWindow window = new UpdateDHLNoWindow(context);				
								window.initDate(importBL,ItemEnum.getInstance().BL_DA.getItem());
								UI.getCurrent().addWindow(window);
								
								window.addCloseListener(e2->{
									refresh(contract);	
								});
							});
						}
					}
				}
				
				return operationLayout;
			}
		});

		table.setVisibleColumns("blRef","commodiy", "weight","blStatus", "issueDate", "loadingPort", "dischargePort", "Action");
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void initDate(Contract contract){
		this.contract = contract;
		
		ItemGroup group = new ItemGroup();
		group.setId(ItemConstants.GROUP_COMODITY_COST_TYPE);
		
		panel.setHeader("Contract Reference: "+contract.getContractId());
		container.removeAllItems();
		container.addAll(blResourceMappingService.findBLByContract(contract));
		
		StreamSourceAsWordTemplate wordTemplate = context.getBean(StreamSourceAsWordTemplate.class);
		BLConfirmationReceipt confirmationReceipt = context.getBean(BLConfirmationReceipt.class);
		
		// 根据合同数据以及模板文件，进行初始化
		wordTemplate.initData(confirmationReceipt.getConfig(contract), "Confirmation_Receipt.docx");
		DownloaderUtil confirmationReceiptDownloader = new DownloaderUtil(wordTemplate,
				contract.getContractId() + "_Confirmation_Receipt.docx");
		confirmationReceiptDownloader.extend(downloadBtn);
		
		if(contract.getRoleId().getId().intValue()==ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getId()) {
			downloadBtn.setVisible(false);
		}else {
			downloadBtn.setVisible(true);
		}
	}
	
	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	@Override
	public void refresh(Contract contract) {
		initDate(contract);
	}
}
