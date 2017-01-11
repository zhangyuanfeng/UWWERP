package com.bpt.ui.view.manage.place.place.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Place;
import com.bpt.entity.PlaceGroup;
import com.bpt.ui.view.manage.place.PlaceManageView;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanPlaceContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.PlaceCaptionMode;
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
@SpringView(name = EditPlaceViewImpl.EDITPLACE_VIEW)
public class EditPlaceViewImpl extends CustomComponent implements View, EditPlaceView {
	public final static String EDITPLACE_VIEW = "editPlaceIdView";
	private EditPlacePresenter presenter;
	private TextField placeName;
	private TextField placeDesc;
	private Button commit;
	private Button back;
	private Button delete;

	public EditPlaceViewImpl(@Autowired ApplicationContext context) {
		presenter = context.getBean(EditPlacePresenter.class, this);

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
/*		
		delete = new Button(StringConstants.DELETE);
		operation.addComponent(delete);
		operation.setComponentAlignment(delete, Alignment.MIDDLE_RIGHT);
*/
		VerticalLayout nameLayout = new VerticalLayout();
		mainLayout.addComponent(nameLayout);
		
		Label nameLabel = new Label(StringConstants.ITEM_NAME);
		nameLayout.addComponent(nameLabel);
		placeName = new TextField();
		nameLayout.addComponent(placeName);

		VerticalLayout codeLayout = new VerticalLayout();
		mainLayout.addComponent(codeLayout);
		Label descriptionLabel = new Label(StringConstants.ITEM_DESC);
		codeLayout.addComponent(descriptionLabel);
		placeDesc = new TextField();
		codeLayout.addComponent(placeDesc);
       
		codeLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		commit = new Button(StringConstants.SUBMIT);
		commit.setWidth("400px");
		codeLayout.addComponent(commit);

		setSizeFull();
		setCompositionRoot(panel);

	}

	public void initEvent() {
		// 保存
		commit.addClickListener(e-> {
				Place place = presenter.getPlace();
				
				place.setPlaceGroup((PlaceGroup) placeGroupComboBox.getValue());
				place.setName(placeName.getValue());
				place.setDescription(placeDesc.getValue());
				
				if (placeName.getValue().isEmpty()) 
					showInfo(StringConstants.ITEM_NAME_CANNOT_BE_NULL);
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

	public EditPlacePresenter getPresenter() {
		return presenter;
	}

	// 将卡片上的信息带过来
	public void initPlace(Place place) {
		
		if (place.getName()==null)
			placeName.clear();
		else
			placeName.setValue(place.getName());
		
		if (place.getDescription() == null)
			placeDesc.clear();
		else
			placeDesc.setValue(place.getDescription());
	}

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
	}

	// 返回并刷新
	public void back() {
		UI.getCurrent().getNavigator().navigateTo(PlaceManageView.PLACE_MANAGE_VIEW);
		PlaceManageView placeManageView = (PlaceManageView) UI.getCurrent().getNavigator().getCurrentView();
		placeManageView.refresh();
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
