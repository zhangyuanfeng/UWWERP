package com.bpt.ui.view.physical.Contract.Event;

import javax.annotation.PostConstruct;

import org.springframework.stereotype.Component;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractView;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.ui.CustomComponent;

@SuppressWarnings("serial")
@Component
@SpringView(name = VesselNominationView.VESSEL_NOMINATION_VIEW)
public class VesselNominationView extends CustomComponent implements BaseView {

	public final static String VESSEL_NOMINATION_VIEW = "vesselNominationView";

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initEvent() {

	}

	private void initUI() {

	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	@Override
	public String getPathName() {
		return "Vessel Nomination";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return VESSEL_NOMINATION_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ContractView.CONTRACT_VIEW;
	}

}
