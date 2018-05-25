package com.bpt.ui.page;

import java.util.List;

import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.BaseView;
import com.bpt.util.NotificationUtil;
import com.vaadin.navigator.Navigator;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;

@SuppressWarnings("serial")
public class PathBar extends CustomComponent {

	private CssLayout layout = null;

	public PathBar() {
		layout = new CssLayout();
		layout.setSizeFull();
		setCompositionRoot(layout);
	}

	public void updatePath(List<BaseView> views) {
		layout.removeAllComponents();

		if (views.size() > 0) {
			BaseView view = views.get(0);
			PathButton btn = new PathButton(view);
			btn.addStyleName("crm-navigation-link");
			layout.addComponent(btn);
			for (int i = 1; i < views.size(); i++) {
				//Label pathSeparator = new Label("/");
				//pathSeparator.addStyleName("crm-navigation-link-separator");
				//layout.addComponent(pathSeparator);
				view = views.get(i);
				btn = new PathButton(view);
				// 当前视图不可点
				if (i == views.size() - 1){
					btn.setEnabled(false);
					btn.addStyleName("crm-navigation-link-current");
				}else{
					btn.addStyleName("crm-navigation-link");
				}
					
				layout.addComponent(btn);
			}
		}

	}

	class PathButton extends Button {
		public PathButton(BaseView view) {
			setIcon(view.getPathIcon());
			setCaption(view.getPathName());
			addClickListener(e -> {
				
				MainMenu mainMenu = (MainMenu) UI.getCurrent().getData();
				try {
					mainMenu.getCompanyTeamId();
					Navigator navigator = UI.getCurrent().getNavigator();
					navigator.navigateTo(view.getViewName());
				} catch (Exception e1) {
					NotificationUtil.show("Please select a team first!");
				}
				
				
			});
		}
	}
}
