package com.bpt.ui.view;


import com.bpt.ui.view.billland.BLView;
import com.bpt.ui.view.company.CompanyTypeView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.ui.view.filecenter.FileCenterView;
import com.bpt.ui.view.filecenter.FileView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.ui.view.home.HomeView;
import com.bpt.ui.view.manage.ManageView;
import com.bpt.ui.view.message.MessageView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.NoticeOfArrival.NoticePaymentArrivalView;
import com.bpt.ui.view.physical.Contract.Parameter.ParameterView;
import com.bpt.ui.view.physical.Contract.blpool.ContractBLPoolView;
import com.bpt.ui.view.physical.Contract.confirmpayment.ConfirmPaymentView;
import com.bpt.ui.view.physical.insurance.InsuranceMainView;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.sysaction.sysActionView;
import com.bpt.ui.view.tmpreport.TmpReportView;
import com.bpt.ui.view.user.UserMemberView;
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
	//PHYISCAL(PhysicalView.PHYSICAL_VIEW, DisplayConstants.PHYSICAL, PhysicalView.class, FontAwesome.LIST, true),
	PARAMETER(ParameterView.PARAMETER_VIEW, "Parameter Book", ParameterView.class, FontAwesome.DATABASE, true),
	CONFIRMPAYMENT(ConfirmPaymentView.CONFIRMPAYMENT_VIEW, "Fund Received", ConfirmPaymentView.class, FontAwesome.PAYPAL, true),
	NOTICEOFARRIVAL_VIEW(NoticePaymentArrivalView.NOTICEPAYMENTARRIVAL_VIEW, "Notice Arrival",NoticePaymentArrivalView.class,FontAwesome.FILE, true),
	BLPOOL_VIEW(BLView.BL_VIEW, "BL Pool",BLView.class,FontAwesome.FILE_POWERPOINT_O, true),
	INSURANCE_VIEW(InsuranceMainView.INSURANCEMAIN_VIEW, "Insurance",InsuranceMainView.class,FontAwesome.FILE_POWERPOINT_O, true),
	DERIVATIVE(DerivativeView.DERIVATIVE_VIEW, DisplayConstants.DERIVATIVE, DerivativeView.class, FontAwesome.LAPTOP, true),
	EXCEL(ExcelView.EXCEL_VIEW, DisplayConstants.EXCEL, ExcelView.class, FontAwesome.DATABASE, true),
	COMPANY(CompanyTypeView.COMPANYTYPE_VIEW, DisplayConstants.COMPANY, CompanyTypeView.class, FontAwesome.USER, true),
	FINANCE(FinanceView.FINANCE_VIEW, DisplayConstants.FINANCE, FinanceView.class, FontAwesome.DOLLAR, true),
	USER_MANAGE(UserMemberView.USERMEMBER_VIEW, DisplayConstants.USER, UserMemberView.class, FontAwesome.SITEMAP, true),
	MANAGE(ManageView.MANAGE_VIEW, DisplayConstants.MANAGE, ManageView.class, FontAwesome.TH_LARGE, true),
	REPORT(ReportView.REPORT_VIEW, DisplayConstants.REPORT, ReportView.class, FontAwesome.LIST, true),
	FILECENTER(FileCenterView.FileCenter, DisplayConstants.FILE_CENTER, FileCenterView.class, FontAwesome.LIST, true),
	TMPREPORT(TmpReportView.TMPREPORT_VIEW, DisplayConstants.TMPREPORT, TmpReportView.class, FontAwesome.LIST, true),
	SYSACTION(sysActionView.SYSAction_VIEW, DisplayConstants.SYSACTION, sysActionView.class, FontAwesome.LIST, true),
	MESSAGE(MessageView.MESSAGE_VIEW, DisplayConstants.MESSAGE, MessageView.class, FontAwesome.COMMENTING_O, true),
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
