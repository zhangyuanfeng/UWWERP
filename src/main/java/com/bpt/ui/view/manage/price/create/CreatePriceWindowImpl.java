package com.bpt.ui.view.manage.price.create;

import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.entity.Item;
import com.bpt.entity.PriceComponentDetail;
import com.bpt.entity.PriceComponentIndex;
import com.bpt.entity.PriceIndex;
import com.bpt.service.PriceComponentIndexService;
import com.bpt.service.PriceIndexService;
import com.bpt.ui.view.manage.price.PriceManageView;
import com.bpt.ui.view.manage.price.priceFormula.PriceFormulaWindow;
import com.constant.StringConstants;
import com.bpt.util.NotificationUtil;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FontAwesome;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreatePriceWindowImpl  extends Window implements CreatePriceWindow{

	private ComboBox componentTypeBox;
	private ComboBox uomBox;
	private TextField precisionName;
	private BeanItemContainer<Item> componentTypeContainer;
	private BeanItemContainer<Item> uomTypeContainer;
	private TextField componentName;
	private TextField componentDetail;
	private Button submit;
	private Button add;
	private Table table;
	private CreatePricePresenter presenter;
	private ApplicationContext context;
	private PriceComponentDetail priceComponentDetail;
	@Autowired
	private PriceIndexService priceComponentService;
	@Autowired
	private PriceComponentIndexService priceComponentIndexService;
	private List<PriceComponentIndex> priceComponentIndexs  = new Vector();
	private BeanItemContainer<PriceComponentIndex> indexContainer;
	private boolean updatePriceQP = false;

	public CreatePriceWindowImpl(@Autowired ApplicationContext context){
		this.context=context;
		initUI();
		initEvent();

		presenter=context.getBean(CreatePricePresenter.class,this);
		presenter.init();
	}

	private void initUI(){
		setCaption(StringConstants.Add_Price_Component_Detail);
		center();
		setModal(true);

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-form");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		// componentType
		HorizontalLayout componentTypeLayout = new HorizontalLayout();
		componentTypeLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(componentTypeLayout);
		Label componentType=new Label(StringConstants.Component_Type);
		componentType.setWidth("130px");
		componentType.addStyleName("erp-form-label");
		componentTypeLayout.addComponent(componentType);
		componentTypeBox=new ComboBox();
		componentTypeBox.addStyleName("erp-form-control");
		componentTypeContainer=new BeanItemContainer<Item>(Item.class);
		componentTypeBox.setContainerDataSource(componentTypeContainer);
		componentTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		componentTypeBox.setItemCaptionPropertyId("name");
		componentTypeLayout.addComponent(componentTypeBox);

		// componentName
		HorizontalLayout componentNameLayout = new HorizontalLayout();
		componentNameLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(componentNameLayout);
		Label componentNameLabel=new Label(StringConstants.COMPONENT_NAME);
		componentNameLabel.setWidth("130px");
		componentNameLabel.addStyleName("erp-form-label");
		componentNameLayout.addComponent(componentNameLabel);
		componentName =new TextField();
		componentName.addStyleName("erp-form-control");
		componentNameLayout.addComponent(componentName);
		// UOM
		HorizontalLayout uomLayout = new HorizontalLayout();
		uomLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(uomLayout);
		Label uomType=new Label(StringConstants.Uom_Type);
		uomType.setWidth("130px");
		uomType.addStyleName("erp-form-label");
		uomLayout.addComponent(uomType);
		uomBox=new ComboBox();
		uomBox.addStyleName("erp-form-control");
		uomTypeContainer=new BeanItemContainer<Item>(Item.class);
		uomBox.setContainerDataSource(uomTypeContainer);
		uomBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		uomBox.setItemCaptionPropertyId("name");
		uomLayout.addComponent(uomBox);

		// precision
		HorizontalLayout precisionLayout = new HorizontalLayout();
		precisionLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(precisionLayout);
		Label precisionLabel=new Label(StringConstants.precision);
		precisionLabel.setWidth("130px");
		precisionLabel.addStyleName("erp-form-label");
		precisionLayout.addComponent(precisionLabel);
		precisionName =new TextField();
		precisionName.addStyleName("erp-form-control");
		precisionLayout.addComponent(precisionName);

		// componentDetail
		HorizontalLayout componentDetailLayout = new HorizontalLayout();
		componentDetailLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(componentDetailLayout);
		Label componentDetailLabel=new Label(StringConstants.COMPONENT_DETAIL);
		componentDetailLabel.setWidth("130px");
		componentDetailLabel.addStyleName("erp-form-label");
		componentDetailLayout.addComponent(componentDetailLabel);
		componentDetail =new TextField();
		componentDetail.addStyleName("erp-form-control");
		//		componentDetailLayout.addComponent(componentDetail);
		componentDetail.setWidth("160px");
		componentDetail.setEnabled(false);
		add = new Button(FontAwesome.PLUS);
		add.addStyleName("erp-input-addon");
		//input-group
		CssLayout grouplayout = new CssLayout(componentDetail, add);
		grouplayout.setWidth("190px");
		grouplayout.addStyleName("erp-input-group");
		componentDetailLayout.addComponent(grouplayout);
		// 显示PriceComponentIndex的table
		table = new Table();
		table.setWidth("320px");
		table.addStyleName("erp-table erp-table-striped");
		indexContainer = new BeanItemContainer<PriceComponentIndex>(PriceComponentIndex.class);
		table.setContainerDataSource(indexContainer);

		table.setColumnHeader("priceIndex", StringConstants.Index_Name);
		table.setColumnHeader("precisionValue", StringConstants.Index_Precision);

		table.addGeneratedColumn("priceIndex", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				PriceComponentIndex elementData = (PriceComponentIndex) itemId;
				if (elementData.getPriceIndex() == null)
					return new Label();
				else
					return new Label(elementData.getPriceIndex().getComponentCode());
			}
		});

		table.addGeneratedColumn("precisionValue", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				PriceComponentIndex elementData = (PriceComponentIndex) itemId;
				TextField precisionTxtValue = new TextField();
				// 精确度的 
				precisionTxtValue.addValueChangeListener(e ->{
					elementData.setPrecisionValue(Integer.parseInt(precisionTxtValue.getValue()));
				});
				return precisionTxtValue;

			}
		});
		table.setVisibleColumns("priceIndex", "precisionValue");
		table.setPageLength(table.getItemIds().size());
		mainLayout.addComponent(table);

		submit=new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);


	}

	private void initEvent(){
		// 公式改变事件
		componentDetail.addValueChangeListener(e ->{
			if (componentDetail.getValue() != null)
				rebuildIndextable();
		});

		submit.addClickListener(e->{

			if(componentTypeBox.getValue()==null){
				NotificationUtil.error("componentType cannot be null");
				return;
			}

			if(componentName.getValue().isEmpty()){
				NotificationUtil.error("componentName cannot be null");
				return;
			}

			PriceComponentDetail priceComponentDetail=presenter.getPriceComponentDetail();
			priceComponentDetail.setComponentDetail(componentDetail.getValue());
			priceComponentDetail.setComponentName(componentName.getValue());
			priceComponentDetail.setComponentType((Item) componentTypeBox.getValue());
			if(precisionName.getValue()!=null && !precisionName.getValue().equals("")){
				priceComponentDetail.setPrecisionValue(Integer.parseInt(precisionName.getValue()));
			}
			if(uomBox.getValue()!=null && !uomBox.getValue().equals("")){
				priceComponentDetail.setUom((Item) uomBox.getValue());
			}
			// 检查Table
			for(PriceComponentIndex index:priceComponentIndexs){
				if(index.getPrecisionValue()==null || index.getPrecisionValue().equals("")){
					// 提示请填写精确度
					NotificationUtil.error("Please fill in the precision.");
					return;
				}
			}
			// 保存主项
			presenter.submit();
			// 保存 PriceComponentIndex
			for(PriceComponentIndex index:priceComponentIndexs){
				index.setPriceComponent(priceComponentDetail);
				priceComponentIndexService.save(index);

			}

		});

		add.addClickListener(e->{
			PriceFormulaWindow window = context.getBean(PriceFormulaWindow.class);
			window.getExpression(componentDetail);
			UI.getCurrent().addWindow(window);

		});
	}


	private void rebuildIndextable() {

		StringTokenizer st = new StringTokenizer(componentDetail.getValue(), "(,)+-*/");
		Vector elements = new Vector();
		List<PriceIndex> PriceComponentList = new Vector();
		while (st.hasMoreElements()) {
			String element = st.nextToken().trim();
			if (!element.equals("Round") && !element.equals("Max")) {
				Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");
				if (!pattern.matcher(element).matches()) {
					PriceIndex component = priceComponentService.findByComponentCode(element);
					if (component != null) {
						if (component.getComponentType().getId() == 14) {
							if (!elements.contains(element)) {
								elements.addElement(element);
								PriceComponentList.add(component);
							}
						}
					}
				}
			}
		}

		priceComponentIndexs.clear();
		
		for (PriceIndex component : PriceComponentList) {			
			PriceComponentIndex newIndex = new PriceComponentIndex();
			newIndex.setPriceIndex(component);
			newIndex.setPriceComponent(priceComponentDetail);
			priceComponentIndexs.add(newIndex);
		}

		indexContainer.removeAllItems();
		indexContainer.addAll(priceComponentIndexs);
	}



	@Override
	public void showError(String info) {
		NotificationUtil.error(info);

	}

	@Override
	public void submitAfter() {
		close();
		PriceManageView priceManageView=(PriceManageView) UI.getCurrent().getNavigator().getCurrentView();
		priceManageView.refresh();
	}


	@Override
	public void setPrice(PriceComponentDetail priceComponentDetail) {
		if(priceComponentDetail.getComponentType()!=null)
			componentTypeBox.setValue(priceComponentDetail.getComponentType());
		if(priceComponentDetail.getComponentName()!=null)
			componentName.setValue(priceComponentDetail.getComponentName());
		if(priceComponentDetail.getComponentDetail()!=null)
			componentDetail.setValue(priceComponentDetail.getComponentDetail());
	}

	@Override
	public void setPriceComponentTypeList(List<Item> ItemList) {
		componentTypeContainer.removeAllItems();
		componentTypeContainer.addAll(ItemList);

	}

	@Override
	public void setUomTypeList(List<Item> ItemList) {
		uomTypeContainer.removeAllItems();
		uomTypeContainer.addAll(ItemList);		
	}

}
