package com.bpt.ui.view.manage.place.place.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Place;
import com.bpt.entity.PlaceGroup;
import com.bpt.ui.view.manage.place.PlaceManageView;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanPlaceContainer;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.ui.AbstractSelect.PlaceCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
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

	private TextField name;
	private TextField desc;
	private CreatePlacePresenter presenter;
	private ComboBox placeGroupComboBox;
	private BeanPlaceContainer<PlaceGroup> placeGroupContainer;
	private Button submit;

	public CreatePlaceWindowImpl(@Autowired ApplicationContext context) {
		initUI();
		initEvent();

		presenter = context.getBean(CreatePlacePresenter.class, this);
		presenter.init();
	}

	private void initEvent() {
		submit.addClickListener(e -> {
			if (placeGroupComboBox.getValue() == null) {
				showError(StringConstants.ITEM_GROUP_CANNOT_BE_NULL);
				return;
			}

			if (name.getValue().isEmpty()) {
				showError(StringConstants.ITEM_NAME_CANNOT_BE_NULL);
				return;
			}

			Place place = presenter.getPlace();
			
			place.setPlaceGroup((PlaceGroup) placeGroupComboBox.getValue());
			place.setName(name.getValue());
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
		
		Label countryNameLabel = new Label(StringConstants.ITEM_GROUP);
		dataTypeLayout.addComponent(countryNameLabel);
		placeGroupComboBox = new ComboBox();
		placeGroupContainer = new BeanPlaceContainer<PlaceGroup>(PlaceGroup.class);
		placeGroupComboBox.setContainerDataSource(placeGroupContainer);
		placeGroupComboBox.setPlaceCaptionMode(PlaceCaptionMode.PROPERTY);
		placeGroupComboBox.setPlaceCaptionPropertyId("groupName");
		dataTypeLayout.addComponent(placeGroupComboBox);
		
		VerticalLayout nameLayout = new VerticalLayout();
		mainLayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.ITEM_NAME);
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		nameLayout.addComponent(name);
		
		VerticalLayout codeLayout = new VerticalLayout();
		mainLayout.addComponent(codeLayout);
		Label descriptionLabel = new Label(StringConstants.ITEM_DESC);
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
	public void showError(String info) {
		Notification.show(info);
	}

	@Override
	public void setPlace(Place place) {
		if (place.getName() != null)
			name.setValue(place.getName());
		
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
