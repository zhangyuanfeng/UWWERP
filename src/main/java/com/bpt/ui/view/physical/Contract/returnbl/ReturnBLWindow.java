package com.bpt.ui.view.physical.Contract.returnbl;

import java.math.BigDecimal;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.BLPool;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLPoolService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.ui.view.physical.Contract.Event.AddContractEventWindow;
import com.bpt.util.FormatUtil;
import com.constant.StringConstants;
import com.vaadin.ui.Button;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@Component
@Scope("prototype")
public class ReturnBLWindow extends Window {

	private BeanItemContainer<BLDDMapping> ladingbillContainer;

	@Autowired
	private BLDDMappingService bLDDMappingService;
	@Autowired
	private DisportDeclarationService disportDeclarationService;
	@Autowired
	private BLResourceMappingService bLResourceMappingService;
	@Autowired
	private BLPoolService bLPoolService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;

	@PostConstruct
	private void init() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);

		// 资源提单
		Table table = buildTable();
		mainLayout.addComponent(table);

		setCaption(StringConstants.BL);
		center();
		setWidth("600px");
		setModal(true);
		setContent(mainLayout);
	}

	private Table buildTable() {

		Table templeTable = new Table();
		templeTable.setWidth("100%");
		templeTable.setPageLength(5);
		templeTable.addStyleName("erp-table erp-table-striped");

		ladingbillContainer = new BeanItemContainer<>(BLDDMapping.class);
		templeTable.setContainerDataSource(ladingbillContainer);

		templeTable.setColumnHeader("blRef", StringConstants.BL_NO);
		templeTable.setColumnHeader("dhlNo", StringConstants.DHL_NO);
		templeTable.setColumnHeader("weight", StringConstants.BL_Qty);
		templeTable.setColumnHeader("action", StringConstants.ACTION);

		// 提单号
		templeTable.addGeneratedColumn("blRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLDDMapping bLDDMapping = (BLDDMapping) itemId;
				return new Label(bLDDMapping.getBl().getBlRef());
			}
		});
		
		// DHL NO
		templeTable.addGeneratedColumn("dhlNo", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLDDMapping bLDDMapping = (BLDDMapping) itemId;
				ContractShipmentEvent event = contractShipmentEventService.findByBdmId(bLDDMapping.getId());
				if(event !=null) {
					return new Label(event.getDhl());
				}else {
					return new Label("");
				}
			}
		});

		// 提单量
		templeTable.addGeneratedColumn("weight", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLDDMapping bLDDMapping = (BLDDMapping) itemId;
				StringBuffer quantity = new StringBuffer(FormatUtil.formatBigDecimal(bLDDMapping.getAmount()));
				quantity.append(" ");
				// data very little
				quantity.append(bLResourceMappingService.findByLadingbill(bLDDMapping.getBl()).getContractResource()
						.getUint().getName());
				return new Label(quantity.toString());
			}
		});

		// 剩余量
		templeTable.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLDDMapping bLDDMapping = (BLDDMapping) itemId;
				Button btn = new Button(StringConstants.ACTION);
				btn.addStyleName("link erp-txt-blue");
				ContractShipmentEvent contractShipmentEvent = contractShipmentEventService
						.findByContractresourceIdAndBdmId(bLDDMapping.getDisportDeclaration().getResource().getId(),
								bLDDMapping.getId());
				if (contractShipmentEvent != null) {
					btn.setVisible(false);
				}
				btn.addClickListener((e) -> {
					AddContractEventWindow addContractEventWindow = new AddContractEventWindow(context);

					if (contractShipmentEvent != null) {
						addContractEventWindow.setCaption(StringConstants.Edit_Event);
						addContractEventWindow.initEditData(contractShipmentEvent);
					} else {
						addContractEventWindow.setCaption(StringConstants.New_Event);
						addContractEventWindow.initNewEventForOblReturnEvent(bLDDMapping);
					}

					UI.getCurrent().addWindow(addContractEventWindow);
				});
				return btn;
			}
		});

		templeTable.setVisibleColumns("blRef","dhlNo", "weight", "action");
		return templeTable;
	}

	public void initData(Integer disportDeclarationId) {
		DisportDeclaration disportDeclaration = disportDeclarationService.findById(disportDeclarationId);
		List<BLDDMapping> bLDDMappings = bLDDMappingService.findByDisportDeclaration(disportDeclaration);
		ladingbillContainer.addAll(bLDDMappings);
	}
}
