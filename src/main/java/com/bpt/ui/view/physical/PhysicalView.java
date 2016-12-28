package com.bpt.ui.view.physical;


import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = PhysicalView.PHYSICAL_VIEW)
public class PhysicalView extends CustomComponent implements View{
	
	public final static String PHYSICAL_VIEW = "physicalView";
	
	public PhysicalView() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 网格布局
		GridLayout selectLayout = new GridLayout(3, 1);
		selectLayout.setWidth("100%");
		selectLayout.setSpacing(true);
		selectLayout.setMargin(true);
		mainLayout.addComponent(selectLayout);

		// 添加模块
		PhysicalCard card = null;
		for (PhysicalType manageType : PhysicalType.values()) {
			card = new PhysicalCard(manageType);
			selectLayout.addComponent(card);
			selectLayout.setComponentAlignment(card, Alignment.MIDDLE_CENTER);
		}
	}

	@Override
	public void enter(ViewChangeEvent event) {
		
		
	}

}
