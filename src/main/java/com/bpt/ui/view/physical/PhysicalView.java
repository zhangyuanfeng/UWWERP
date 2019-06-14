package com.bpt.ui.view.physical;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.User;
import com.bpt.service.UserMenuAccessService;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.BaseView;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = PhysicalView.PHYSICAL_VIEW)
public class PhysicalView extends CustomComponent implements BaseView {

	public final static String PHYSICAL_VIEW = "physicalView";

	private CssLayout selectLayout;

	@Autowired
	private UserMenuAccessService umaSvc;

	public PhysicalView() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block ");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 网格布局
		/*
		 * GridLayout selectLayout = new GridLayout(3, 1); //gridlayout布局样式
		 * selectLayout.addStyleName("erp-gridLayout"); selectLayout.setWidth("100%");
		 * selectLayout.setSpacing(true); selectLayout.setMargin(true);
		 * mainLayout.addComponent(selectLayout);
		 */

		// 自定义布局
		selectLayout = new CssLayout();
		selectLayout.addStyleName("erp-customCardView erp-customCardView-2");
		mainLayout.addComponent(selectLayout);
		mainLayout.setComponentAlignment(selectLayout, Alignment.MIDDLE_CENTER);
		selectLayout.setSizeFull();

	}

	@PostConstruct
	private void init() {
		// Offer
		buildModuleGroup("Offer", PhysicalType.OFFER_SUMMARY_VIEW, PhysicalType.CONTRACTiNTENTION_VIEW);
		// Contract Traffic

		buildModuleGroup("Contract Traffic", PhysicalType.CONTRACT_SUMMARY_VIEW, PhysicalType.UNSIGNED_CONTRACT_VIEW,
				PhysicalType.CONTRACT_VIEW, PhysicalType.LONGTERMCONTRACT_VIEW, PhysicalType.INSURANCE_VIEW,
				PhysicalType.RESOURCE_NOT_FINAL_INVOICE_VIEW, PhysicalType.NOT_PRE_INSURED_CONTRACT_VIEW);
		// LC Traffic
		buildModuleGroup("LC Traffic", PhysicalType.NEEDING_LC_CONTRACT_VIEW, PhysicalType.LC_VIEW,
				PhysicalType.NOTICEOFARRIVAL_VIEW);
		// Settlement Traffic
		buildModuleGroup("Settlement Traffic", PhysicalType.COST_VIEW, PhysicalType.PAYMENT_VIEW,
				PhysicalType.CONFIRMPAYMENT_VIEW, PhysicalType.NOTICEDEBET_VIEW, PhysicalType.INVOICE_VIEW, 
				PhysicalType.VESSEL_MOVEMENT_VIEW);
		// BL Traffic
		buildModuleGroup("BL Traffic", PhysicalType.CONTRACT_BL_POOL_VIEW, PhysicalType.RETURN_BL_VIEW,PhysicalType.RETURNED_BL_VIEW);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private void buildModuleGroup(String groupName, PhysicalType... physicalTypes) {
		List<PhysicalType> allowedPhysicalTypes = new ArrayList<>();
		for (PhysicalType physicalType : physicalTypes) {
			// 权限过滤
			if (umaSvc.isAllowed(getCurrentUser(), physicalType.getViewName(), 2)) {
				allowedPhysicalTypes.add(physicalType);
			}
		}

		if (allowedPhysicalTypes.size() > 0) {
			Label groupLabel = new Label(groupName);
			groupLabel.addStyleName("CardView-title");
			groupLabel.setWidth("100%");
			selectLayout.addComponent(groupLabel);

			// 添加模块
			for (PhysicalType physicalType : allowedPhysicalTypes) {
				PhysicalCard card = new PhysicalCard(physicalType);
				selectLayout.addComponent(card);
			}
		}
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		MainMenu menu = (MainMenu) UI.getCurrent().getData();
		return menu.getCommodityGroupName() + " <" + menu.getCompanyTeamName() + ">";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.LIST;
	}

	@Override
	public String getViewName() {
		return PHYSICAL_VIEW;
	}

	@Override
	public String getParentViewName() {
		return null;
	}

}
