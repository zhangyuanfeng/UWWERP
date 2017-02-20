package com.bpt.ui.view;


import com.bpt.ui.view.company.CompanyTypeView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.ui.view.home.HomeView;
import com.bpt.ui.view.manage.ManageView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.user.query.QueryUserViewImpl;
import com.constant.DisplayConstants;
import com.vaadin.navigator.View;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.Resource;

/**
 * 视图类型，对视图资源的封装
 * 
 * @author 宋永
 *
 */
public enum ViewType {

	HOME(HomeView.HOME_VIEW, DisplayConstants.HOME, HomeView.class, FontAwesome.HOME, true),
	PHYISCAL(PhysicalView.PHYSICAL_VIEW, DisplayConstants.PHYSICAL, PhysicalView.class, FontAwesome.LIST, true),
	COMPANY(CompanyTypeView.COMPANYTYPE_VIEW, DisplayConstants.COMPANY, CompanyTypeView.class, FontAwesome.USER, true),
	EXCEL(ExcelView.EXCEL_VIEW, DisplayConstants.EXCEL, ExcelView.class, FontAwesome.FILE_EXCEL_O, true),
	DERIVATIVE(DerivativeView.DERIVATIVE_VIEW, DisplayConstants.DERIVATIVE, DerivativeView.class, FontAwesome.FILE_EXCEL_O, true),
	USER_MANAGE(QueryUserViewImpl.USER_VIEW, DisplayConstants.USER, QueryUserViewImpl.class, FontAwesome.USER, true),
	MANAGE(ManageView.MANAGE_VIEW, DisplayConstants.MANAGE, ManageView.class, FontAwesome.TH_LARGE, true),
	SIGNOUT("signout", DisplayConstants.MEMU_SIGNOUT, ManageView.class, FontAwesome.SIGN_OUT, true);


	private final String viewName;
	private final String caption;
	private final Class<? extends View> viewClass;
	private final Resource viewIcon;
	private final boolean stateful;

	private ViewType(final String viewName, final String caption, final Class<? extends View> viewClass,
			final Resource viewIcon, final boolean stateful) {
		this.viewName = viewName;
		this.caption = caption;
		this.viewClass = viewClass;
		this.viewIcon = viewIcon;
		this.stateful = stateful;
	}

	public boolean isStateful() {
		return stateful;
	}

	public String getViewName() {
		return viewName;
	}

	public Class<? extends View> getViewClass() {
		return viewClass;
	}

	public Resource getIcon() {
		return viewIcon;
	}

	public String getCaption() {
		return caption;
	}

	public static ViewType getByViewName(final String viewName) {
		ViewType result = null;
		for (ViewType viewType : values()) {
			if (viewType.getViewName().equals(viewName)) {
				result = viewType;
				break;
			}
		}
		return result;
	}

}
