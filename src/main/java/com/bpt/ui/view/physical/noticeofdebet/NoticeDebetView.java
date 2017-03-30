package com.bpt.ui.view.physical.noticeofdebet;

import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.NoticeDebet;
import com.bpt.service.NoticeDebetService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@SpringView(name = NoticeDebetView.NOTICEDEBET_VIEW)
public class NoticeDebetView extends CustomComponent implements BaseView{
	
	public final static String NOTICEDEBET_VIEW = "noticeDebet";
	
	private BeanItemContainer<NoticeDebet> noticeDebetContainer;
	
	@Autowired
	private ApplicationContext context;
	@Autowired
	private NoticeDebetService noticeDebetService;
	
	private Button addDebetbtn;
	
	@PostConstruct
	public void init(){
		initUI();
		initEvent();
	}
	
	public void initUI(){
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		
		//sheet
		TabSheet tabSheet = new TabSheet();
		tabSheet.addStyleName("erp-tabs2");
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);
		
		//内容放在sheet上
        VerticalLayout infoLayout=buildInfo();		
        tabSheet.addTab(infoLayout, "View Debet");
		
		setCompositionRoot(mainLayout);
	}
	
	public void initEvent(){
		addDebetbtn.addClickListener(e->{
			AddNoticeDebetWindow window=context.getBean(AddNoticeDebetWindow.class);
			UI.getCurrent().addWindow(window);			
		});
	}
	
	public VerticalLayout buildInfo(){
		VerticalLayout infolayout=new VerticalLayout();		
		infolayout.setWidth("100%");
		infolayout.setMargin(true);
		infolayout.setSpacing(true);
		//添加按钮
		HorizontalLayout btnLayout=new HorizontalLayout();
		btnLayout.setWidth("100%");
		addDebetbtn=new Button("Add Debet Notice");
		addDebetbtn.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(addDebetbtn);
		btnLayout.setComponentAlignment(addDebetbtn, Alignment.BOTTOM_RIGHT);
		infolayout.addComponent(btnLayout);
		//数据表格
        Table table =buildTable();
        infolayout.addComponent(table);		
		return infolayout;		
	}
	
	//数据表格
	public Table buildTable(){
		Table infoTable=new Table();
		infoTable.setWidth("100%");
		infoTable.addStyleName("erp-table erp-table-striped");
	    List<NoticeDebet> NoticeDebetList=noticeDebetService.findAll();
		noticeDebetContainer=new BeanItemContainer<NoticeDebet>(NoticeDebet.class);
		noticeDebetContainer.addAll(NoticeDebetList);
		infoTable.setContainerDataSource(noticeDebetContainer);
		infoTable.setColumnHeader("debetNoticeRef", "Debet Notice Ref");
		infoTable.setColumnHeader("noticeType", "Notice Type");
		infoTable.setColumnHeader("counterParty", "Counter Party");
		infoTable.setColumnHeader("amount", "Amount");
		infoTable.setColumnHeader("createBy", "Create By");
		infoTable.setColumnHeader("noticeDate", "Notice Date");
		infoTable.setColumnHeader("createTime", "Create Time");
		infoTable.setColumnHeader("action", "Action");
		
		infoTable.addGeneratedColumn("noticeType", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NoticeDebet noticeDebet=(NoticeDebet) itemId;
				return new Label(noticeDebet.getNoticeType().getName());
			}
		});
		
		infoTable.addGeneratedColumn("counterParty", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NoticeDebet noticeDebet=(NoticeDebet) itemId;
				return new Label(noticeDebet.getCounterParty().getCompanyCode());
			}
		});
		
		infoTable.addGeneratedColumn("createBy", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NoticeDebet noticeDebet=(NoticeDebet) itemId;
				if(noticeDebet.getCreateBy()==null)
					return new Label();
				else
				   return new Label(noticeDebet.getCreateBy().getUserid());
			}
		});

		infoTable.addGeneratedColumn("noticeDate", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NoticeDebet noticeDebet=(NoticeDebet) itemId;
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				if(noticeDebet.getNoticeDate()==null)
					return new Label();
				else
				return new Label(sdf.format(noticeDebet.getNoticeDate()));
			}
		});

		infoTable.addGeneratedColumn("createTime", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NoticeDebet noticeDebet=(NoticeDebet) itemId;
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				if(noticeDebet.getCreateTime()==null)
					return new Label();
				else
				return new Label(sdf.format(noticeDebet.getCreateTime()));
			}
		});
		
		infoTable.addGeneratedColumn("action", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				NoticeDebet noticeDebet=(NoticeDebet) itemId;
				HorizontalLayout btnLayout=new HorizontalLayout();
				Button browseBtn=new Button("Browse");
				browseBtn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(browseBtn);
				browseBtn.addClickListener(e->{
					BrowseNoicedebetWindow window =context.getBean(BrowseNoicedebetWindow.class);
					window.initData(noticeDebet);
					UI.getCurrent().addWindow(window);
				});
				
				return btnLayout;
			}
		});

		
		infoTable.setVisibleColumns("debetNoticeRef","noticeType","counterParty","amount","createBy",
				"noticeDate","createTime","action");
		return infoTable;
		
	}
	
	//刷新
	public void refresh(){
		noticeDebetContainer.removeAllItems();
		noticeDebetContainer.addAll(noticeDebetService.findAll());
	}
	

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String getPathName() {
		return "Notice Debet Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return  FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return NOTICEDEBET_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}

}
