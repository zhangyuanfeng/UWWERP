package com.bpt.ui.view.physical.noticeofdebet;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.NoticeDebet;
import com.bpt.service.NoticeDebetService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.noticeofdebet.search.NoticeDebetSearch;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@SpringView(name = NoticeDebetView.NOTICEDEBET_VIEW)
public class NoticeDebetView extends ExtendedBaseView implements BaseView {

	public final static String NOTICEDEBET_VIEW = "noticeDebet";

	@Autowired
	private ApplicationContext context;
	@Autowired
	private NoticeDebetService noticeDebetService;
	
	private NoticeDebetSearch noticeDebetSearch;

	@PostConstruct
	public void init() {
		initUI();
		initData();
	}

	public void initUI() {
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		TabSheet tabSheet = new TabSheet();
		tabSheet.addStyleName("erp-tabs2");
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);
		
		// 内容放在sheet上
		noticeDebetSearch = context.getBean(NoticeDebetSearch.class,NoticeDebetView.this);
		tabSheet.addTab(noticeDebetSearch, "View Debet");

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	// 刷新
	public void refresh() {
		noticeDebetSearch.updateData();
	}

	public void initData() {
		noticeDebetSearch.updateData();
	}

	@Override
	public void enter(ViewChangeEvent event) {
		if(isAccessible()){
			refresh();
		}else{
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	@Override
	public String getPathName() {
		return "Issued DN Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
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
