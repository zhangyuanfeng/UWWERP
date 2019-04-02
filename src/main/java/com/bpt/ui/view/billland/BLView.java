package com.bpt.ui.view.billland;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.ManageType;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.VerticalLayout;

/**
 * 管理总界面
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
@UIScope
@SpringView(name = BLView.BL_VIEW)
public class BLView extends CustomComponent implements BaseView {

	public final static String BL_VIEW = "BLView";

	public BLView(@Autowired ApplicationContext context) {
		init();
	}

	private void init() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block v-scrollable");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		
		//自定义布局
		CssLayout selectLayout = new CssLayout();
		selectLayout.addStyleName("erp-customCardView");
		mainLayout.addComponent(selectLayout);
		mainLayout.setComponentAlignment(selectLayout, Alignment.MIDDLE_CENTER);

		// 添加模块
		BLCard card = null;
		
		if(BLType.values().length > 6){
			selectLayout.setSizeFull();
		}
		
		for (BLType manageType : BLType.values()) {
			card = new BLCard(manageType);
			selectLayout.addComponent(card);
		}

	}

	@Override
	public void enter(ViewChangeEvent event) {
		setSizeFull();
	}

	@Override
	public String getPathName() {
		return StringConstants.Finance;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return BL_VIEW;
	}

	@Override
	public String getParentViewName() {
		return null;
	}

}
