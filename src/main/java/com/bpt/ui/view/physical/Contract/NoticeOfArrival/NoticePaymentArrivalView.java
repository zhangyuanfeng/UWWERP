package com.bpt.ui.view.physical.Contract.NoticeOfArrival;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = NoticePaymentArrivalView.NOTICEPAYMENTARRIVAL_VIEW)
public class NoticePaymentArrivalView extends ExtendedBaseView {

	public final static String NOTICEPAYMENTARRIVAL_VIEW = "noticePaymentArrivalView";

	@Autowired
	private ApplicationContext context;

	private NoticePaymentArrivalSearch noticeArrivalSearch;

	@PostConstruct
	private void init() {
		initUI();
		initData();
	}

	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		TabSheet tabSheet = new TabSheet();
		tabSheet.addStyleName("erp-tabs2");
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);

		noticeArrivalSearch = context.getBean(NoticePaymentArrivalSearch.class);
		tabSheet.addTab(noticeArrivalSearch, StringConstants.Notice_of_arrival);

		setSizeFull();
		setCompositionRoot(mainLayout);
		
	}


	private void initData() {
		noticeArrivalSearch.updateData();
	}

	@Override
	public void enter(ViewChangeEvent event) {
		if(isAccessible()){
			initData();
		}else{
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	@Override
	public String getPathName() {
		return StringConstants.Make_Payment;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return NOTICEPAYMENTARRIVAL_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}

	public void refresh() {
		initData();
	}

}
