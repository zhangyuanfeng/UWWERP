package com.bpt.ui.view.physical.Contract.loi;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Loi;
import com.bpt.entity.LoiDetail;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.LoiDetailService;
import com.bpt.service.LoiService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.util.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class LoiView extends CustomComponent {

	@Autowired
	private LoiService loiService;
	@Autowired
	private LoiDetailService loiDetailService;
	@Autowired
	private BLResourceMappingService blResourceMappingService;
	@Autowired
	private BLMappingService blMappingService;
	@Autowired
	private BLDDMappingService blDDMappingService;
	@Autowired
	private ApplicationContext context;
	
	private BeanItemContainer<Loi> container;
	private Contract contract;
	private ERPPanel panel;
	private Button addLoi;

	public void initData(Contract contract) {
		this.contract = contract;
		refresh();
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvetn();
	}

	private void initEvetn() {
		addLoi.addClickListener(e -> {
			List<BLDDMapping> bLDDMappingList = new ArrayList<>() ;
			List<Ladingbill> blList = blResourceMappingService.findBLByContract(contract);
			if (!ObjectUtils.isEmpty(blList)) {
				List<Ladingbill> tempList = new ArrayList<>();
				for (Ladingbill bl : blList) {
					tempList.addAll(blMappingService.findByParentBL(bl));
				}
				
				if (!ObjectUtils.isEmpty(tempList)) {
					for (Ladingbill temp: tempList) {
						bLDDMappingList.addAll(blDDMappingService.findByBl(temp));
					}
				}
			}
			
			if (ObjectUtils.isEmpty(bLDDMappingList)) {
				NotificationUtil.error("Disport Declaration can not be null.");
				return;
			}
			
			AddLoiWindow window = context.getBean(AddLoiWindow.class);
			window.setWidth("1600");
			Loi loi = new Loi();
			Item status = new Item();
			status.setId(ItemConstants.LOI_STATUS_DRAFT);
			loi.setContract(contract);
			window.initData(loi);
			UI.getCurrent().addWindow(window);
		});
	}

	private void initUI() {
		setCaption("LOI");
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(mainLayout);

		// 自定义容器
		panel = new ERPPanel();
		mainLayout.addComponent(panel);
		panel.setHeader("Contract Reference");

		// 按钮
		addLoi = new Button(StringConstants.New_LOI);
		panel.addHeaderBtns(addLoi);
		addLoi.addStyleName("erp-btn erp-primary");

		Table table = buildTable();
		panel.addBodyContent(table);

	}

	private Table buildTable() {
		// 表格
		Table table = new Table();

		table.setWidth("100%");
		table.setHeight("500px");
		table.addStyleName("erp-table erp-table-striped erp-mb-10");

		container = new BeanItemContainer<Loi>(Loi.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("id", StringConstants.Id);
		table.setColumnHeader("resource", StringConstants.RESOURCE_REF);
		table.setColumnHeader("disport", StringConstants.BL_DISCHARGE_PORT);
		table.setColumnHeader("deliver", StringConstants.Export_Deliver);
		table.setColumnHeader("issuer", StringConstants.Export_Issuer);
		table.setColumnHeader("importdeliver", StringConstants.Import_Deliver);
		table.setColumnHeader("importissuer", StringConstants.Import_Issuer);
		table.setColumnHeader("status", StringConstants.STATUS);
		table.setColumnHeader("remark", StringConstants.Remark);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("importdeliver", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Loi loi = (Loi) itemId;
				if (loi.getImportDeliver() != null) {
					return new Label(loi.getImportDeliver().getCompanyCode());
				}
				return new Label();
			}
		});
		table.addGeneratedColumn("importissuer", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Loi loi = (Loi) itemId;
				if (loi.getImportIssuer() != null) {
					return new Label(loi.getImportIssuer().getCompanyCode());
				}
				return new Label();
			}
		});
		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Loi loi = (Loi) itemId;
				if (loi.getStatus() != null) {
					return new Label(loi.getStatus().getName());
				}
				return new Label();
			}
		});
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Loi loi = (Loi) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();
				
				
				Button editButton = new Button(StringConstants.EDIT);
				editButton.setStyleName("link");
				editButton.addClickListener(e -> {
					AddLoiWindow window = context.getBean(AddLoiWindow.class);
					window.setWidth("1600");
					window.initData(loi);
					UI.getCurrent().addWindow(window);
				});
				
				Button BrowseBtn = new Button(StringConstants.Browse);
				BrowseBtn.setStyleName("link");
				BrowseBtn.addClickListener(e -> {
					BrowseLoiWindow window = context.getBean(BrowseLoiWindow.class);
					window.initData(loi);
					window.setWidth("1600");
					UI.getCurrent().addWindow(window);
				});
				
				ConfirmButton cancelBtn = new ConfirmButton(StringConstants.Cancel, StringConstants.CONFIRM_CANCEL);
				cancelBtn.setStyleName("link");
				cancelBtn.addClickListener(e -> {
					Item cancelStatus = new Item();
					cancelStatus.setId(ItemConstants.LOI_STATUS_CANCEL);
					loi.setStatus(cancelStatus);
					loiService.save(loi);
					refresh();
				});
				
				if(loi.getStatus()==null){
					editButton.setVisible(true);
					cancelBtn.setVisible(true);
				}else if(loi.getStatus().getId()==ItemConstants.LOI_STATUS_DRAFT||loi.getStatus().getId()==ItemConstants.LOI_STATUS_REJECTED
						||loi.getStatus().getId()==ItemConstants.LOI_STATUS_CONFIRM){
					editButton.setVisible(true);
					cancelBtn.setVisible(true);
				}else{
					editButton.setVisible(false);
					cancelBtn.setVisible(false);
				}
					
				operationLayout.addComponents(editButton, BrowseBtn, cancelBtn);
				return operationLayout;
			}
		});

		table.setVisibleColumns("id", "resource", "disport", "deliver","issuer","importdeliver", "importissuer","status", "remark", "action");
		return table;
	}

	public void refresh() {
		panel.setHeader("Contract Reference: " + contract.getContractId());
		container.removeAllItems();
		
		
		Set<String> rSet = new HashSet<>();
		StringBuffer rSB = null;
		Set<String> pSet = new HashSet<>();
		StringBuffer pSB = null;
		Set<String> dSet = new HashSet<>();
		StringBuffer dSB = null;
		Set<String> iSet = new HashSet<>();
		StringBuffer iSB = null;
		
		List<Loi> loiList = loiService.findByContract(this.contract);
		for (Loi loi : loiList) {
			rSB = new StringBuffer();
			pSB = new StringBuffer();
			dSB = new StringBuffer();
			iSB = new StringBuffer();
			
			List<LoiDetail> detailList = loiDetailService.findByLoi(loi); 
			for (LoiDetail detail : detailList) {
				if (detail.getResource() != null && !rSet.contains(detail.getResource().getResourceRef())) {
					rSB.append(rSB.length() == 0 ? "" : ", ")
					.append(detail.getResource().getResourceRef());
					
					rSet.add(detail.getResource().getResourceRef());
				}
				if (detail.getDisport() != null && !pSet.contains(detail.getDisport().getName())) {
					pSB.append(pSB.length() == 0 ? "" : ", ")
					.append(detail.getDisport().getName());
					
					pSet.add(detail.getDisport().getName());
				}
				if (detail.getDeliver() != null && !dSet.contains(detail.getDeliver().getCompanyCode())) {
					dSB.append(dSB.length() == 0 ? "" : ", ")
					.append(detail.getDeliver().getCompanyCode());
					
					dSet.add(detail.getDeliver().getCompanyCode());
				}
				if (detail.getIssuer() != null && !iSet.contains(detail.getIssuer().getCompanyCode())) {
					iSB.append(iSB.length() == 0 ? "" : ", ")
					.append(detail.getIssuer().getCompanyCode());
					
					iSet.add(detail.getIssuer().getCompanyCode());
				}
				
				loi.setResource(rSB.toString());
				loi.setDisport(pSB.toString());
				loi.setDeliver(dSB.toString());
				loi.setIssuer(iSB.toString());
				
				rSet.clear();
				pSet.clear();
				dSet.clear();
				iSet.clear();
			}
		}
		
		container.addAll(loiList);
	}

}
