package com.bpt.ui.view.company;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Item;
import com.bpt.ui.view.BaseView;
import com.constant.StringConstants;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = CompanyTypeView.COMPANYTYPE_VIEW)
public class CompanyTypeView extends CustomComponent implements BaseView {

	public final static String COMPANYTYPE_VIEW = "companyTypeView";

	private CompanyTypePresenter presenter;
	
	public CompanyTypeView(@Autowired ApplicationContext context) {
		presenter = context.getBean(CompanyTypePresenter.class, this);
		init();
	}

	private void init() {
		setSizeFull();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);
		
		//Panel panel = new Panel();
		//mainLayout.addComponent(panel);
		
		//panel.setSizeFull();
		//panel.addStyleName("crm-box-block crm-noborder crm-p-0");
		
		// 网格布局
		//GridLayout selectLayout = new GridLayout(3, 1);
		//selectLayout.addStyleName("erp-gridLayout");
		//panel.setContent(selectLayout);
		//mainLayout.addComponent(selectLayout);
		//selectLayout.setWidth("100%");
		//selectLayout.setSpacing(false);
		//selectLayout.addStyleName("grid-layout-space-large");
		
		//自定义布局
		CssLayout selectLayout = new CssLayout();
		
		selectLayout.addStyleName("erp-customCardView");
		mainLayout.addComponent(selectLayout);
		mainLayout.setComponentAlignment(selectLayout, Alignment.MIDDLE_CENTER);
				

		CompanyTypeCard card = null;
		
		List<Item> list = presenter.CompanyTypeList();
		if(list.size() > 6){
			selectLayout.setSizeFull();
		}
		for (Item tmp : list) {
			card = new CompanyTypeCard(tmp);
			selectLayout.addComponent(card);
			//selectLayout.setComponentAlignment(card, Alignment.MIDDLE_CENTER);
		}
	}

	@Override
	public void enter(ViewChangeEvent event) {
		setSizeFull();
	}

	@Override
	public String getPathName() {
		return StringConstants.Company_List;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.USERS;
	}

	@Override
	public String getViewName() {
		return COMPANYTYPE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return null;
	}

}
