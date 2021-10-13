package com.bpt.ui.view.manage.port.port.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Country;
import com.bpt.entity.Place;
import com.bpt.entity.Port;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.port.PortManageView;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.v7.shared.ui.combobox.FilteringMode;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = EditPortViewImpl.EDITPORT_VIEW)
public class EditPortViewImpl extends CustomComponent implements BaseView, EditPortView {
	public final static String EDITPORT_VIEW = "editPortIdView";
	private EditPortPresenter presenter;
	private BeanItemContainer<Country> placeContainer;
	private ComboBox placeComboBox;
	private TextField portName;
	private TextField shortname;
	private TextField portDesc;
	private Button commit;
	private Button back;
	private Button delete;

	public EditPortViewImpl(@Autowired ApplicationContext context) {
		presenter = context.getBean(EditPortPresenter.class, this);

		initUI();
		initEvent();
	}

	public void initUI() {
		setSizeFull();
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block");
		setCompositionRoot(mainLayout);
		
		//鑷畾涔夊鍣�
		ERPPanel panel = new ERPPanel();
		panel.setWidth("500");
		panel.setHeader("Detail");
		mainLayout.addComponent(panel);

		//杩斿洖
		back = new Button(StringConstants.BACK);
		back.addStyleName("erp-btn erp-secondary");
		panel.addHeaderComponents(back);
		
		delete = new Button(StringConstants.DELETE);
//		operation.addComponent(delete);
//		operation.setComponentAlignment(delete, Alignment.MIDDLE_RIGHT);
		//鎻愪氦
		commit = new Button(StringConstants.SUBMIT);
		commit.addStyleName("erp-btn erp-dark");
		panel.addHeaderComponents(commit);
		
		//琛ㄥ崟
		VerticalLayout formLayout = new VerticalLayout();
		formLayout.addStyleName("erp-form");
		panel.addBodyContent(formLayout);
		
		HorizontalLayout placeLayout = new HorizontalLayout();
		placeLayout.addStyleName("erp-form-group");
		formLayout.addComponent(placeLayout);
		Label placeLabel = new Label(StringConstants.COUNTRY);
		placeLabel.addStyleName("erp-form-label");
		placeLabel.setWidth("160px");
		placeLayout.addComponent(placeLabel);
		placeComboBox = new ComboBox();
		placeComboBox.addStyleName("erp-form-control");
		placeContainer = new BeanItemContainer<Country>(Country.class);
		placeComboBox.setContainerDataSource(placeContainer);
		placeComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		placeComboBox.setItemCaptionPropertyId("name");
		placeComboBox.setFilteringMode(FilteringMode.CONTAINS);
		placeComboBox.setNullSelectionItemId("");
		placeLayout.addComponent(placeComboBox);

		HorizontalLayout nameLayout = new HorizontalLayout();
		nameLayout.addStyleName("erp-form-group erp-form-control-required");
		formLayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.PORT_NAME);
		nameLabel.addStyleName("erp-form-label");
		nameLabel.setWidth("160px");
		nameLayout.addComponent(nameLabel);
		portName = new TextField();
		portName.addStyleName("erp-form-control");
		portName.setRequired(true);
		portName.setRequiredError(StringConstants.PORT_NAME_CANNOT_BE_NULL);
		portName.addValidator(new StringLengthValidator("The Port Name must be 1-50 characters.", 1, 50, false));
		portName.setImmediate(true);
		nameLayout.addComponent(portName);
		
		HorizontalLayout shortnameLayout = new HorizontalLayout();
		shortnameLayout.addStyleName("erp-form-group erp-form-control-required");
		formLayout.addComponent(shortnameLayout);
		Label shortnameLabel = new Label(StringConstants.PORT_SHORT_NAME);
		shortnameLabel.setWidth("160px");
		shortnameLabel.addStyleName("erp-form-label");
		shortnameLayout.addComponent(shortnameLabel);
		shortname = new TextField();
		shortname.addStyleName("erp-form-control");
		shortname.setRequired(true);
		shortname.setRequiredError(StringConstants.PORT_NAME_CANNOT_BE_NULL);
		shortname.addValidator(new StringLengthValidator("The "+StringConstants.PORT_SHORT_NAME+" must be 1-50 characters.", 1, 50, false));
		shortname.setImmediate(true);
		shortnameLayout.addComponent(shortname);

		HorizontalLayout descLayout = new HorizontalLayout();
		descLayout.addStyleName("erp-form-group");
		formLayout.addComponent(descLayout);
		Label descriptionLabel = new Label(StringConstants.PORT_DESC);
		descriptionLabel.addStyleName("erp-form-label");
		descriptionLabel.setWidth("160px");
		descLayout.addComponent(descriptionLabel);
		portDesc = new TextField();
		portDesc.addStyleName("erp-form-control");
		portDesc.addValidator(new StringLengthValidator("The Port Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(portDesc);
       
		descLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));


	}

	public void initEvent() {
		portName.addValueChangeListener(e -> {
			try {
				portName.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				portName.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});
		
		shortname.addValueChangeListener(e -> {
			try {
				shortname.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				shortname.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});
		
		portDesc.addValueChangeListener(e -> {
			try {
				portDesc.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				portDesc.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});
		
		// 淇濆瓨
		commit.addClickListener(e -> {
			commit.setEnabled(false);
			
			if (portName.getValue().isEmpty()) {
				showInfo(StringConstants.PORT_NAME_CANNOT_BE_NULL);
				commit.setEnabled(true);
				return;
			}
			
			if (shortname.getValue().isEmpty()) {
				showInfo(StringConstants.PORT_SHORT_NAME_CANNOT_BE_NULL);
				commit.setEnabled(true);
				return;
			}

			Port port = presenter.getPort();

			if (placeComboBox.getValue() != null) {
				Country place = (Country) placeComboBox.getValue();

				port.setCountry(place);
			} else {
				port.setCountry(null);
			}

			port.setName(portName.getValue());
			port.setShortname(shortname.getValue());
			port.setDesc(portDesc.getValue());

			presenter.save();
		});
		
		// 删除
		delete.addClickListener(e-> {
				presenter.delete();
				back();
			});
		// 杩斿洖
		back.addClickListener(e->{back();});
	}

	public EditPortPresenter getPresenter() {
		return presenter;
	}

	// 灏嗗崱鐗囦笂鐨勪俊鎭甫杩囨潵
	public void initPort(Port port) {
		if (port.getCountry()==null)
			placeComboBox.clear();
		else
			placeComboBox.setValue(port.getCountry());
		
		if (port.getName()==null)
			portName.clear();
		else
			portName.setValue(port.getName());
		
		if (port.getShortname()==null)
			shortname.clear();
		else
			shortname.setValue(port.getShortname());
		
		if (port.getDesc() == null)
			portDesc.clear();
		else
			portDesc.setValue(port.getDesc());
	}

	// 鍒濆鍖栧浗瀹朵笅鎷夋
	public void initPlaceCombox(List<Country> placeList) {
		placeContainer.removeAllItems();
		placeContainer.addAll(placeList);
	}

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
	}

	// 杩斿洖骞跺埛鏂�
	public void back() {
		UI.getCurrent().getNavigator().navigateTo(PortManageView.PORT_MANAGE_VIEW);
		PortManageView portManageView = (PortManageView) UI.getCurrent().getNavigator().getCurrentView();
		portManageView.refresh();
	}

	@Override
	public void init(Integer id) {
		presenter.findOne(id);
	}

	@Override
	public void showInfo(String info) {
		NotificationUtil.show(info);
	}

	@Override
	public void submitEnable() {
		commit.setEnabled(true);
	}

	@Override
	public String getPathName() {
		return StringConstants.Port_deteils;
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return EDITPORT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PortManageView.PORT_MANAGE_VIEW;
	}
}