package com.bpt.ui.view.manage.port.port.edit;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Place;
import com.bpt.entity.Port;
import com.bpt.ui.view.manage.port.PortManageView;
import com.bpt.ui.view.manage.port.port.PlaceVo;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.shared.ui.combobox.FilteringMode;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = EditPortViewImpl.EDITPORT_VIEW)
public class EditPortViewImpl extends CustomComponent implements View, EditPortView {
	public final static String EDITPORT_VIEW = "editPortIdView";
	private EditPortPresenter presenter;
	private BeanItemContainer<PlaceVo> placeContainer;
	private ComboBox placeComboBox;
	private TextField portName;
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
		addStyleName("default-textfield");
		
		Panel panel = new Panel();
		panel.setSizeFull();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		HorizontalLayout operation = new HorizontalLayout();
		mainLayout.addComponent(operation);
		operation.setWidth("400px");

		back = new Button(StringConstants.BACK);
		operation.addComponent(back);
		operation.setComponentAlignment(back, Alignment.MIDDLE_LEFT);
		
		delete = new Button(StringConstants.DELETE);
//		operation.addComponent(delete);
//		operation.setComponentAlignment(delete, Alignment.MIDDLE_RIGHT);

		VerticalLayout countryLayout = new VerticalLayout();
		mainLayout.addComponent(countryLayout);
		
		Label placeLabel = new Label(StringConstants.PORT_PLACE);
		countryLayout.addComponent(placeLabel);
		placeComboBox = new ComboBox();
		placeContainer = new BeanItemContainer<PlaceVo>(PlaceVo.class);
		placeComboBox.setContainerDataSource(placeContainer);
		placeComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		placeComboBox.setItemCaptionPropertyId("indication");
		placeComboBox.setFilteringMode(FilteringMode.CONTAINS);
		countryLayout.addComponent(placeComboBox);

		VerticalLayout nameLayout = new VerticalLayout();
		mainLayout.addComponent(nameLayout);
		
		Label nameLabel = new Label(StringConstants.PORT_NAME);
		nameLayout.addComponent(nameLabel);
		portName = new TextField();
		nameLayout.addComponent(portName);

		VerticalLayout descLayout = new VerticalLayout();
		mainLayout.addComponent(descLayout);
		Label descriptionLabel = new Label(StringConstants.PORT_DESC);
		descLayout.addComponent(descriptionLabel);
		portDesc = new TextField();
		descLayout.addComponent(portDesc);
       
		descLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		commit = new Button(StringConstants.SUBMIT);
		commit.setWidth("400px");
		descLayout.addComponent(commit);

		setSizeFull();
		setCompositionRoot(panel);

	}

	public void initEvent() {
		// 保存
		commit.addClickListener(e-> {
				Port port = presenter.getPort();
				
				if (placeComboBox.getValue() != null) {
					PlaceVo placeVo = (PlaceVo) placeComboBox.getValue();
					
					Place place = new Place();
					place.setId(placeVo.getId());
					
					port.setPlace(place);
				} else {
					port.setPlace(null);
				}
				
				port.setName(portName.getValue());
				port.setDesc(portDesc.getValue());
				
				if (portName.getValue().isEmpty()) 
					showInfo(StringConstants.PORT_NAME_CANNOT_BE_NULL);
				 else {
					presenter.save();
				}
			});
		// 删除
		delete.addClickListener(e-> {
				presenter.delete();
				back();
			});
		// 返回
		back.addClickListener(e->{back();});
	}

	public EditPortPresenter getPresenter() {
		return presenter;
	}

	// 将卡片上的信息带过来
	public void initPort(Port port) {
		if (port.getPlace()==null)
			placeComboBox.clear();
		else
			placeComboBox.setValue(new PlaceVo(port.getPlace()));
		
		if (port.getName()==null)
			portName.clear();
		else
			portName.setValue(port.getName());
		
		if (port.getDesc() == null)
			portDesc.clear();
		else
			portDesc.setValue(port.getDesc());
	}

	// 初始化国家下拉框
	public void initPlaceCombox(List<Place> placeList) {
		placeContainer.removeAllItems();
		
		List<PlaceVo> list = new ArrayList<PlaceVo>();
		
		if (placeList != null  && placeList.size() > 0) {
			for (Place place : placeList) {
				list.add(new PlaceVo(place));
			}
		}
		
		placeContainer.addAll(list);
	}

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
	}

	// 返回并刷新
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
		Notification.show(info);
	}

}
