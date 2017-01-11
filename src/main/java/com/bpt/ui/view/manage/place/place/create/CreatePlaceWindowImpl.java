package com.bpt.ui.view.manage.place.place.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Place;
import com.bpt.ui.view.manage.place.PlaceManageView;
import com.constant.StringConstants;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.ui.Button;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreatePlaceWindowImpl extends Window implements CreatePlaceWindow {

	private TextField city;
	private TextField province;
	private TextField country;
	private TextField desc;
	private CreatePlacePresenter presenter;
	private Button submit;

	public CreatePlaceWindowImpl(@Autowired ApplicationContext context) {
		initUI();
		initEvent();

		presenter = context.getBean(CreatePlacePresenter.class, this);
		presenter.init();
	}

	private void initEvent() {
		submit.addClickListener(e -> {
			boolean has = true;
			
			if (city.getValue().isEmpty()) {
				has = false;
			}
			if (province.getValue().isEmpty()) {
				has = false;
			}
			if (country.getValue().isEmpty()) {
				has = false;
			}
			
			if (!has) {
				showInfo(StringConstants.PLACE_CANNOT_BE_NULL);
				return;
			}

			Place place = presenter.getPlace();
			
			place.setCity(city.getValue());
			place.setProvince(province.getValue());
			place.setCountry(country.getValue());
			place.setDescription(desc.getValue());
			
			presenter.submit();

		});

	}

	private void initUI() {
		addStyleName("default-textfield");

		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		VerticalLayout dataTypeLayout = new VerticalLayout();
		mainLayout.addComponent(dataTypeLayout);
		
		VerticalLayout cityLayout = new VerticalLayout();
		mainLayout.addComponent(cityLayout);
		Label cityLabel = new Label(StringConstants.PLACE_CITY);
		cityLayout.addComponent(cityLabel);
		city = new TextField();
		cityLayout.addComponent(city);
		
		VerticalLayout provinceLayout = new VerticalLayout();
		mainLayout.addComponent(provinceLayout);
		Label provinceLabel = new Label(StringConstants.PLACE_PROVINCE);
		provinceLayout.addComponent(provinceLabel);
		province = new TextField();
		provinceLayout.addComponent(province);
		
		VerticalLayout countryLayout = new VerticalLayout();
		mainLayout.addComponent(countryLayout);
		Label countryLabel = new Label(StringConstants.PLACE_COUNTRY);
		countryLayout.addComponent(countryLabel);
		country = new TextField();
		countryLayout.addComponent(country);
		
		VerticalLayout codeLayout = new VerticalLayout();
		mainLayout.addComponent(codeLayout);
		Label descriptionLabel = new Label(StringConstants.PLACE_DESC);
		codeLayout.addComponent(descriptionLabel);
		desc = new TextField();
		codeLayout.addComponent(desc);
		
		// 留白
		codeLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));
		
		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.setWidth("100%");
		codeLayout.addComponent(submit);

		panel.setContent(mainLayout);
		setContent(panel);

		setCaption("Add Place");
		center();
		setModal(true);
	}

	@Override
	public void showInfo(String info) {
		Notification.show(info);
	}

	@Override
	public void setPlace(Place place) {
		if (place.getCity() != null)
			city.setValue(place.getCity());
		
		if (place.getProvince() != null)
			province.setValue(place.getProvince());
		
		if (place.getCountry() != null)
			country.setValue(place.getCountry());
		
		if (place.getDescription() != null)
			desc.setValue(place.getDescription());
	}

	@Override
	public void submitAfter() {
		close();
		PlaceManageView placeManageView = (PlaceManageView) UI.getCurrent().getNavigator().getCurrentView();
		placeManageView.refresh();
	}
}
