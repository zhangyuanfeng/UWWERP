package com.bpt.ui.view.physical.Contract.Event.LoadingQuantity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLMapping;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Ladingbill;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractView;
import com.bpt.ui.view.physical.Contract.Event.AbstractEventView;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.ui.Button;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@SpringView(name = LoadingQuantityView.LOADING_QUANTITY_VIEW)
public class LoadingQuantityView extends AbstractEventView implements BaseView {

	public final static String LOADING_QUANTITY_VIEW = "loadingQuantityView";

	private List<LoadingQuantityCard> cards = new ArrayList<>();
	private VerticalLayout cardLayout;
	private Button submtit;
	@Autowired
	private ApplicationContext context;

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15 erp-scrollable-y");
		// panel.setContent(mainLayout);
		setCompositionRoot(mainLayout);

		// 提交
		submtit = new Button(StringConstants.SUBMIT);
		submtit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(submtit);

		// 填方卡片的布局
		cardLayout = new VerticalLayout();
		mainLayout.addComponent(cardLayout);
		mainLayout.setExpandRatio(cardLayout, 1f);

	}

	public void updateLadingbill() {
		// 计算提单占用量
		Map<Ladingbill, Double> map = new HashMap<>();
		for (LoadingQuantityCard card : cards) {
			List<BLMapping> mappings = card.getAllBLMappings();
			for (BLMapping mapping : mappings) {
				Ladingbill ladingbill = mapping.getParentBL();
				Double value = mapping.getChildBL().getWeight();
				if (map.containsKey(ladingbill)) {
					map.put(ladingbill, map.get(ladingbill) + value);
				} else {
					map.put(ladingbill, value);
				}
			}
		}
		for (Entry<Ladingbill, Double> entry : map.entrySet()) {
			System.out.println(entry.getKey().getBlRef() + " " + entry.getValue());
		}
		// 更新每个卡片中的提单占用量
		for (LoadingQuantityCard card : cards) {
			card.update(map);
		}
	}

	public void init(List<ContractShipmentEvent> contractShipmentEvents) {
		cardLayout.removeAllComponents();

		int index = 1;
		for (ContractShipmentEvent contractShipmentEvent : contractShipmentEvents) {
			LoadingQuantityCard card = context.getBean(LoadingQuantityCard.class, this);
			card.init(contractShipmentEvent, index);
			cardLayout.addComponent(card);
			cards.add(card);
			index++;
		}
	}

	private void initEvent() {
		submtit.addClickListener(e -> {
			// 必须添加提单
			for (LoadingQuantityCard card : cards) {
				if (!card.checkPortOfLoading()) {
					NotificationUtil.error("Please select Port of Loading!");
					return;
				}
				if (!card.checkLadingbill()) {
					NotificationUtil.error("Please Add BillLading!");
					return;
				}

				if (!card.checkSubmit()) {
					return;
				}
			}

			// 保存
			for (LoadingQuantityCard card : cards) {
				card.submit();
			}

			submitAfter();
			NotificationUtil.success("Sumbit success!");
		});
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return StringConstants.Loading_Quantity;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return LOADING_QUANTITY_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ContractView.CONTRACT_VIEW;
	}
}
