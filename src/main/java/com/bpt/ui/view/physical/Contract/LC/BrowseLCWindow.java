package com.bpt.ui.view.physical.Contract.LC;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.entity.User;
import com.bpt.service.LetterofcreditHistoryService;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.LCResourceService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.NumberLabel;
import com.bpt.ui.view.physical.Contract.BrowContractDetailWindow;
import com.bpt.ui.view.physical.Contract.LC.template.ImportApproval;
import com.bpt.ui.view.physical.Contract.LC.template.LCApplication;
import com.bpt.ui.view.physical.Contract.LC.template.LCExcelTemplate;
import com.bpt.ui.view.physical.Contract.LC.template.WordTemplate;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.Button;
import com.vaadin.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
public class BrowseLCWindow extends Window {

	private LetterofcreditHistoryService lcHistoryService;
	private LcInfoCard lcInfoCard;
	private ApplicationContext context;
	private BeanItemContainer<LetterofcreditHist> lcAmendHistContainer;
	private BeanItemContainer<LcResourceMapping> LcResourceMappingContainer;

	public BrowseLCWindow(@Autowired ApplicationContext context) {
		super();
		this.context = context;
		lcHistoryService = context.getBean(LetterofcreditHistoryService.class);
		initUI();
	}

	private void initUI() {
		center();
		setModal(true);
		setCaption(StringConstants.Browse);
		setHeight("600px");
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSizeFull();
		setContent(mainLayout);
		
		TabSheet tabSheet = new TabSheet();
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);

		lcInfoCard = context.getBean(LcInfoCard.class);
		tabSheet.addTab(lcInfoCard).setCaption("Current LC");

		Table table = buildAmendTable();
		tabSheet.addTab(table).setCaption("Amend LC History");
	}

	private Table buildAmendTable() {
		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
		LcResourceMappingContainer = new BeanItemContainer<LcResourceMapping>(LcResourceMapping.class);
		table.setContainerDataSource(LcResourceMappingContainer);
		
		table.setColumnHeader("resourceRef",StringConstants.RESOURCE_REF);
		table.setColumnHeader("quantity","Total Quantity");
		table.setColumnHeader("allquantity","Quantity");
		table.setColumnHeader("price","Provisional Price");
		table.setColumnHeader("ppCalculation","Provisional Price Calculation");

		lcAmendHistContainer = new BeanItemContainer<>(LetterofcreditHist.class);
		table.setContainerDataSource(lcAmendHistContainer);
		DecimalFormat df = new DecimalFormat("###,###,####,##0.00###");

		table.addGeneratedColumn("resourceRef", new ColumnGenerator(){ 
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
		    	Button btn = new Button(elementData.getResource().getResourceRef());
		    	btn.addStyleName("link erp-txt-blue");
		    	btn.addClickListener((e)->{
		    		BrowContractDetailWindow window = context.getBean(BrowContractDetailWindow.class);
					window.initBrowseData(elementData.getResource().getContract());					
					UI.getCurrent().addWindow(window);
		    	});		    	
	    		return btn;		    	
		    }
		});
		
		table.addGeneratedColumn("quantity", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
		    	if (elementData.getResource() != null && elementData.getResource().getQuantity() != null)
		    		return new Label(df.format(elementData.getResource().getQuantity()));
		    	
		    	return new Label("0.00");
		    }
		});
		
		table.addGeneratedColumn("allquantity", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
		    	
		    	StringBuffer sb = new StringBuffer();
		    	if (elementData.getQunatity() != null)
					sb.append(df.format(elementData.getQunatity()));
				else
					sb.append("0.00");
		    	
		    	if (elementData.getPositiveTolerance() != null)
		    		sb.append(" ")
		    		.append("+").append(NumberUtils.doubleToString(elementData.getPositiveTolerance())).append("%");
		    	if (elementData.getNegativeTolerance() != null)
		    	sb.append(elementData.getPositiveTolerance() == null ? " " : "/")
		    	.append("-").append(NumberUtils.doubleToString(elementData.getNegativeTolerance())).append("%");
		    	
	    		return new Label(sb.toString());
		    	
		    }
		});
		
		table.addGeneratedColumn("price", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
		    	if (elementData.getProvisionalPrice() != null)
					return new Label(df.format(elementData.getProvisionalPrice()));

				return new Label("0.00");
		    }
		});
		
		table.addGeneratedColumn("ppCalculation", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
		    		return new Label(elementData.getProvisionalPriceCalculation());
		    	
		    }
		});
		
		table.setVisibleColumns("resourceRef","quantity","allquantity", "price","ppCalculation");
		table.setPageLength(table.getItemIds().size());
		
		return table;
	}
	
	public void initBrowseData(Letterofcredit lc) {
		lcInfoCard.initData(lc);
		List<LetterofcreditHist> letterofcreditHists = lcHistoryService.findBySourceId(lc.getId());
		lcAmendHistContainer.removeAllItems();
		lcAmendHistContainer.addAll(letterofcreditHists);
	}

}
