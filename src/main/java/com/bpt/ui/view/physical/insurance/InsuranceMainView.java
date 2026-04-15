package com.bpt.ui.view.physical.insurance;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.confirmPreInsurance.ConfirmPreInsuranceView;
import com.bpt.ui.view.physical.insurance.requestrespond.InsuranceSearch;
import com.bpt.ui.view.physical.insurance.requestrespond.PreInsuranceSearch;
import com.bpt.ui.view.physical.insurance.vesselinsurance.VesselInsuranceView;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.TabSheet.SelectedTabChangeEvent;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@SpringView(name = InsuranceMainView.INSURANCEMAIN_VIEW)
public class InsuranceMainView extends ExtendedBaseView {

	public final static String INSURANCEMAIN_VIEW = "insuranceMainView";

	@Autowired
	private ApplicationContext context;

	private InsuranceSearch insuranceSearch;
	private ConfirmPreInsuranceView confirmPreInsuranceView;
//	private PreInsuranceSearch preInsuranceSearch;
//	private VesselInsuranceView vesselInsuranceView;

	private void initData() {
//		insuranceSearch.refresh();
		confirmPreInsuranceView.refresh();
//		preInsuranceSearch.updateData();
//		vesselInsuranceView.refresh();
	}

	@Override
	public void enter(ViewChangeEvent event) {
		if (isAccessible()) {
			initData();
		} else {
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	@PostConstruct
	private void init() {
		initUI();
		//initData();
	}

	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		TabSheet tabSheet = new TabSheet();
		tabSheet.addStyleName("erp-tabs2");
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);

//		insuranceSearch = context.getBean(InsuranceSearch.class);
//		tabSheet.addTab(insuranceSearch, StringConstants.INSURANCE_LIST);

		confirmPreInsuranceView = context.getBean(ConfirmPreInsuranceView.class);
		tabSheet.addTab(confirmPreInsuranceView, StringConstants.CONFIRM_PRE_INSURANCE_VIEW);

//		preInsuranceSearch = context.getBean(PreInsuranceSearch.class);
//		tabSheet.addTab(preInsuranceSearch, StringConstants.PRE_INSURANCE_LIST);
//
//		vesselInsuranceView = context.getBean(VesselInsuranceView.class);
//		tabSheet.addTab(vesselInsuranceView, StringConstants.VESSEL_INSURANCE_LIST);
		
		tabSheet.addSelectedTabChangeListener(new TabSheet.SelectedTabChangeListener() {
			public void selectedTabChange(SelectedTabChangeEvent event) {
				insuranceSearch.refresh();
				confirmPreInsuranceView.refresh();
//				preInsuranceSearch.updateData();
//				vesselInsuranceView.refresh();
			}
		});

	}

	
	
	public InsuranceSearch getInsuranceSearch() {
		return insuranceSearch;
	}

	public void setInsuranceSearch(InsuranceSearch insuranceSearch) {
		this.insuranceSearch = insuranceSearch;
	}

	public ConfirmPreInsuranceView getConfirmPreInsuranceView() {
		return confirmPreInsuranceView;
	}

	public void setConfirmPreInsuranceView(ConfirmPreInsuranceView confirmPreInsuranceView) {
		this.confirmPreInsuranceView = confirmPreInsuranceView;
	}

//	public PreInsuranceSearch getPreInsuranceSearch() {
//		return preInsuranceSearch;
//	}
//
//	public void setPreInsuranceSearch(PreInsuranceSearch preInsuranceSearch) {
//		this.preInsuranceSearch = preInsuranceSearch;
//	}
//
//	public VesselInsuranceView getVesselInsuranceView() {
//		return vesselInsuranceView;
//	}
//
//	public void setVesselInsuranceView(VesselInsuranceView vesselInsuranceView) {
//		this.vesselInsuranceView = vesselInsuranceView;
//	}

	@Override
	public String getPathName() {
		return "Insurance Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return INSURANCEMAIN_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}
}
