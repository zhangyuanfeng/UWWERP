package com.bpt.ui.view.physical.Contract.LC;

import java.text.DecimalFormat;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LCService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.physical.Contract.MainDetail.ContractDetailAddView;
import com.bpt.util.StringUtils;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = LCView.LC_VIEW)
public class LCView extends CustomComponent implements BaseView, LCRefresh {
	public final static String LC_VIEW = "LCView";

	private ApplicationContext context;

	private LCService lcService;
	
	private LCResourceService lcResourceService;
	
	private Table table ;
	
	private BeanItemContainer<Letterofcredit> container;
	
	private AddLCWindow addLCWindow;
	
	public LCView(@Autowired ApplicationContext context) {
		this.context = context;
		
		
		lcService = context.getBean(LCService.class);
		
		lcResourceService = context.getBean(LCResourceService.class);
		
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		setCompositionRoot(mainLayout);
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		//工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);
		
		//按钮
		Button newLC = new Button("New L/C");
		barlayout.addComponent(newLC);
		newLC.setIcon(FontAwesome.PLUS);
		newLC.addStyleName("erp-btn erp-primary erp-pull-right");
		newLC.addClickListener(e -> {
			addLCWindow = new AddLCWindow(context, LCView.this);
			//addLCWindow.initNewEvent(contract);
			addLCWindow.setWidth("1200");
			UI.getCurrent().addWindow(addLCWindow);
		});

		//数据表
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		mainLayout.addComponent(table);
		//表格样式
		table.setSizeFull();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
		
		//
		container = new BeanItemContainer<Letterofcredit>(Letterofcredit.class);
		table.setContainerDataSource(container);
		
		table.setColumnHeader("lcReference","L/C Reference");
		table.setColumnHeader("lcShortDesc","L/C Short Desc.");
		table.setColumnHeader("lcDate","L/C Date");
		table.setColumnHeader("imported","Import/Export");
		table.setColumnHeader("status","Status");
		table.setColumnHeader("issuingBank","Issuing Bank");
		table.setColumnHeader("lcAmount","L/C Amount");
//		table.setColumnHeader("allocatedValue","Ctr Allocated Value");
//		table.setColumnHeader("balValue","Balance to Utilise");
		table.setColumnHeader("currency","L/C Currency");
		table.setColumnHeader("type","L/C Type");
//		table.setColumnHeader("effectiveDate","Effective Date");
		table.setColumnHeader("expiryDate","Expiry Date");
		
		table.addGeneratedColumn("lcReference", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
		    	Button reference = new Button(elementData.getLcReference());
		    	if (StringUtils.isTrimEmpty(elementData.getLcReference()))
		    		reference.setCaption(elementData.getId().toString());
		    	reference.setStyleName("link");
		    	reference.addClickListener(e->{
					addLCWindow = new AddLCWindow(context, LCView.this);
					addLCWindow.initEditLCData(elementData, null);
					addLCWindow.setWidth("1200");
					UI.getCurrent().addWindow(addLCWindow);
		    	});
		    		
	    		return reference;
		    	
		    }
		});
		
		table.addGeneratedColumn("status", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
	    		return new Label(elementData.getStatus().getName());
		    	
		    }
		});
		

		table.addGeneratedColumn("lcAmount", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
				DecimalFormat format = new DecimalFormat("#.00");
				String sMoney = format.format(elementData.getLcAmount());
	    		return new Label(sMoney);
		    	
		    }
		});
		
		table.addGeneratedColumn("issuingBank", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
		    	if(elementData.getIssueBank()!= null){
		    		return new Label(elementData.getIssueBank().getCompanyCode());
		    	}else{
		    		return new Label();
		    	}
		    	
		    }
		});
		
/*		table.addGeneratedColumn("allocatedValue", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId; 		
		    	Double currValue = lcResourceService.findTotalAmountByLC(elementData);
		    	if(currValue!= null){
		    		DecimalFormat format = new DecimalFormat("#.00");
		    		String sMoney = format.format(currValue);
		    		return new Label(sMoney);
		    	}else{
		    		return new Label();
		    	}
		    	
		    	
		    }
		});
*/		
/*		table.addGeneratedColumn("balValue", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
		    	Double bal = elementData.getLcAmount();
				Double used = lcResourceService.findTotalAmountByLC(elementData);
				if(used !=null)
						bal = bal - used;
				DecimalFormat format = new DecimalFormat("#.00");
				String sMoney = format.format(bal);
	    		return new Label(sMoney);
		    	
		    }
		});
*/				
		table.addGeneratedColumn("currency", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
		    	if(elementData.getLcCurrency()!= null){
		    		return new Label(elementData.getLcCurrency().getName());
		    	}else{
		    		return new Label();
		    	}

		    	
		    }
		});
		
		table.addGeneratedColumn("type", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
		    	if(elementData.getLcType()!= null){
		    		return new Label(elementData.getLcType().getName());
		    	}else{
		    		return new Label();
		    	}
		    	
		    }
		});
		
		
//		table.setVisibleColumns("lcReference","lcShortDesc","lcDate", "imported","status","issuingBank","lcAmount","allocatedValue","balValue","currency","type","effectiveDate","expiryDate");
		table.setVisibleColumns("lcReference","lcShortDesc","lcDate", "imported","status","issuingBank","lcAmount","currency","type","expiryDate");
		table.setSizeFull();
		mainLayout.setExpandRatio(table, 1.0f);
		
		initDate();
	
	}

	public void initDate() {
		container.removeAllItems();
		container.addAll(lcService.findAll());	
	}
	
	public AddLCWindow getAddLCWindow() {
		return addLCWindow;
	}

	public void setAddLCWindow(AddLCWindow addLCWindow) {
		this.addLCWindow = addLCWindow;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		
	}

	@Override
	public String getPathName() {
		return "LC Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return LC_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}

	@Override
	public void refresh(Contract contract) {
		initDate();
	}

}
