package com.bpt.ui.view.physical.Contract.returnbl;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.BLTransferDetail;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.User;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BLTransferDetailService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.ReturnBLService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.finance.blpool.BLPoolResponse;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ConfirmBLTransferFileView.CONFIRM_BL_TRANSFER_VIEW)
public class ConfirmBLTransferFileView extends CustomComponent implements BaseView {

	public static final String CONFIRM_BL_TRANSFER_VIEW = "confirm_bl_transfer_view";

	@Autowired
	private ApplicationContext context;
	@Autowired
	private BLTransferDetailService bLTransferDetailService;
	@Autowired
	private BLResourceMappingService bLResourceMappingService;
	@Autowired
	private BLMappingService blMappingService;
	
	
	private BeanItemContainer<ConfirmBLTransferResponse> container;
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	private MainMenu mainMenu;
	
	
	private TableExport tableExport;

	@PostConstruct
	private void init() {
		
		mainMenu = (MainMenu) UI.getCurrent().getData();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);

		// 选项
		CssLayout menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);

		// 表格数据布局
		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		
		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	@Override
	public void enter(ViewChangeEvent event) {
		refresh();
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		Button refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.setIcon(FontAwesome.REFRESH);
		refreshBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		refreshBtn.addClickListener(e -> {
			refresh();
		});
		mainLayout.addComponent(refreshBtn);

		return mainLayout;
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"18ad31320-57ff-21e8-242c-005056be5fdf");
		filterTable.setWidth("100%");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);

		filterTable.setFilterDecorator(new PaymentDecorator());

		ErpFilterGenerator contractFilterGenerator = new ErpFilterGenerator();
		contractFilterGenerator.setSelectFilterColumns("resourceRef", "vesslName");
		filterTable.setFilterGenerator(contractFilterGenerator);

		container = new BeanItemContainer<>(ConfirmBLTransferResponse.class);
		filterTable.setContainerDataSource(container);

		filterTable.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		filterTable.setColumnHeader("vesslName", StringConstants.Vessel_Name);
		filterTable.setColumnHeader("dhl", StringConstants.DHL_NO);
		filterTable.setColumnHeader("sendTime", StringConstants.SEND_DATE);
		filterTable.setColumnHeader("sendTo","Send To");
		filterTable.setColumnHeader("submitBy", "Submit By");
		filterTable.setColumnHeader("fileName", StringConstants.FILE_NAME);
		filterTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		
		filterTable.addGeneratedColumn("sendTo", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ConfirmBLTransferResponse response = (ConfirmBLTransferResponse) itemId;

				List<Ladingbill> blList = blMappingService.findByParentBLId(response.getBlId());
				if(blList.size()>0){
					Ladingbill sellbl = blList.get(0);
					BLResourceMapping bl = bLResourceMappingService.findByLadingbill(sellbl);
					if (bl != null && bl.getContractResource() != null) {
						if (bl.getContractResource().getContract().getCounterpartyId() != null){
							return new Label(bl.getContractResource().getContract().getCounterpartyId().getCompanyCode());
						} 
					}
				}
				
				return new Label("");
			}
		});
		

		filterTable.setVisibleColumns("resourceRef","vesslName","dhl", "sendTime","sendTo","submitBy","fileName", "uploadTime");
		return filterTable;
	}

	
	public void refresh() {
		container.removeAllItems();
		List<ConfirmBLTransferResponse> blTransferConfirmResponses = bLTransferDetailService.getConfirmBLTransfer();
		container.addAll(blTransferConfirmResponses);
	}

	@Override
	public String getPathName() {
		return StringConstants.OBL_RETURN;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return CONFIRM_BL_TRANSFER_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}
}
