package com.bpt.ui.view.physical.Contract.Parameter;

import java.text.DecimalFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourceComponentPenalty;
import com.bpt.service.ResourceComponentPenaltyService;
import com.bpt.ui.component.MessageBox;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowseResourceComponentPenaltyWindow extends Window{
	
	private Table table;
	private BeanItemContainer<ResourceComponentPenalty> container;
	private ResourceComponent resourceComponent;
	private Label parameterNameValue;
	private Button addbtn;
		
	@Autowired
	private ResourceComponentPenaltyService resourceComponentPenaltyService;
	@Autowired
	private ApplicationContext context;
	
	
	@PostConstruct
	public void init(){
		initUI();
		initEvent();
		
	}
	
	private void initUI(){
		setCaption(StringConstants.Browse);
		setModal(true);
		center();
		
		Panel panel=new Panel();
		setContent(panel);
		
		//主布局
		VerticalLayout mainlayout=new VerticalLayout();
		mainlayout.setWidth("560px");
		mainlayout.setMargin(true);
		mainlayout.setSpacing(true);
		panel.setContent(mainlayout);
		
		//显示parametername
		HorizontalLayout labelLayout=new HorizontalLayout();
        Label parameterNameLabel=new Label(StringConstants.PARAMETER_NAME+":");
		parameterNameValue=new Label();
		labelLayout.addComponents(parameterNameLabel,parameterNameValue);
		mainlayout.addComponent(labelLayout);
				
		//建表,展示已有的数据
		Table infoTable=buildTable();
		mainlayout.addComponent(infoTable);
		
		//新增
		addbtn =new Button(StringConstants.ADD);
		addbtn.addStyleName("erp-btn erp-primary");
		mainlayout.addComponent(addbtn);
		mainlayout.setComponentAlignment(addbtn, Alignment.MIDDLE_CENTER);
				
	}
	
	private void initEvent(){
		addbtn.addClickListener(e->{
			AddResourceComponentPenaltyWindow window=context.getBean(AddResourceComponentPenaltyWindow.class);
			window.initData(resourceComponent, null);

			window.addCloseListener(new CloseListener() {
				
				@Override
				public void windowClose(CloseEvent e) {
					initData(resourceComponent);
				}
			});
			UI.getCurrent().addWindow(window);
		});
	}
	
	//初始化
	public void initData(ResourceComponent resourceComponent){
		this.resourceComponent=resourceComponent;
		
		parameterNameValue.setValue(resourceComponent.getPriceComponent().getComponentCode());
		
		List<ResourceComponentPenalty> resourceComponentPenaltyList =
				resourceComponentPenaltyService.findByResourceComponent(resourceComponent);
		
		container.removeAllItems();
		container.addAll(resourceComponentPenaltyList);
				
	}
	
	//建table
	private Table buildTable(){
		table=new Table();
		table.setWidth("100%");
		container=new BeanItemContainer<ResourceComponentPenalty>(ResourceComponentPenalty.class);
		table.setContainerDataSource(container);
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("greaterThan",StringConstants.GREATER_THAN);
		table.setColumnHeader("lessThan",StringConstants.LESS_THAN);
		table.setColumnHeader("detail",StringConstants.DETAIL);
		table.setColumnHeader("action",StringConstants.ACTION);
		
		DecimalFormat decimalFormat = new DecimalFormat("##,###,###,##0.00");
		
		table.addGeneratedColumn("greaterThan", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceComponentPenalty resourceComponentPenalty=(ResourceComponentPenalty) itemId;
				if(resourceComponentPenalty.getGreaterThan() != null){
				     return new Label(decimalFormat.format(resourceComponentPenalty.getGreaterThan()));
				}else{
					 return new Label();
				}
			}
		});
				
		table.addGeneratedColumn("lessThan", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceComponentPenalty resourceComponentPenalty=(ResourceComponentPenalty) itemId;
				if(resourceComponentPenalty.getLessThan() != null){
				     return new Label(decimalFormat.format(resourceComponentPenalty.getLessThan()));
				}else{
					 return new Label();
				}
			}
		});

		table.addGeneratedColumn("detail", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceComponentPenalty resourceComponentPenalty=(ResourceComponentPenalty) itemId;
				return new Label(resourceComponentPenalty.getDetail());
			}
		});
		table.addGeneratedColumn("action", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {				
				ResourceComponentPenalty resourceComponentPenalty=(ResourceComponentPenalty) itemId;
				
				HorizontalLayout btnLayout=new HorizontalLayout();
				btnLayout.setSpacing(true);
				//编辑
				Button editbtn=new Button(StringConstants.EDIT);
				editbtn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(editbtn);
				editbtn.addClickListener(e->{
					AddResourceComponentPenaltyWindow window=context.getBean(AddResourceComponentPenaltyWindow.class);
					window.initData(resourceComponent, resourceComponentPenalty);
					window.addCloseListener(new CloseListener() {
						
						@Override
						public void windowClose(CloseEvent e) {
							initData(resourceComponent);					
						}
					});
					UI.getCurrent().addWindow(window);					
				});
				//删除				
				Button deletebtn=new Button(StringConstants.DELETE);
				deletebtn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(deletebtn);				
				deletebtn.addClickListener(e->{
					UI.getCurrent().addWindow(buildDeleteMessageBox(resourceComponentPenalty));
				});
				
				return btnLayout;
			}
		});
          table.setVisibleColumns("greaterThan","lessThan","detail","action");
          table.setPageLength(5);
		return table;		
	}
	
	private MessageBox buildDeleteMessageBox(ResourceComponentPenalty resourceComponentPenalty) {
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete ?");
		box.setYesBtnEvent(e -> {
			delete(resourceComponentPenalty,box);
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		return box;
	}

	public void delete(ResourceComponentPenalty resourceComponentPenalty,MessageBox box) {
		resourceComponentPenaltyService.delete(resourceComponentPenalty);
		initData(resourceComponent);
		box.close();
	}	

	
	
}
