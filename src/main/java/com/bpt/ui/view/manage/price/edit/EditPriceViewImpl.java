package com.bpt.ui.view.manage.price.edit;

import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.Item;
import com.bpt.entity.PriceComponentDetail;
import com.bpt.entity.PriceComponentIndex;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.service.PriceComponentIndexService;
import com.bpt.service.PriceIndexService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.price.PriceManageView;
import com.bpt.ui.view.manage.price.priceFormula.PriceFormulaWindow;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = EditPriceViewImpl.EDITPRICE_VIEW)
public class EditPriceViewImpl extends CustomComponent implements BaseView , EditPriceView{

	public final static String EDITPRICE_VIEW = "editPriceView";
	private Button delete;
	private Button back;
	private ComboBox componentTypeBox;
	private BeanItemContainer<Item> componentTypeContainer;
	private BeanItemContainer<Item> uomTypeContainer;
	private TextField componentName;
	private TextField componentDetail;
	private Button submit;
	private Button add;
	private ComboBox uomBox;
	private TextField precisionName;
	private EditPricePresenter presenter;
	private ApplicationContext context;
	private Table table;
	private PriceComponentDetail priceComponentDetail;
	@Autowired
	private PriceIndexService priceComponentService;
	@Autowired
	private PriceComponentIndexService priceComponentIndexService;
	private List<ResourcePriceQp> container;
	private BeanItemContainer<PriceComponentIndex> indexContainer;
	private List<PriceComponentIndex> priceComponentIndexs  = new Vector();
	
	public EditPriceViewImpl(@Autowired ApplicationContext context){
		this.context=context;
		initUI();
		initEvent();
		presenter=context.getBean(EditPricePresenter.class,this);	
		this.priceComponentDetail =presenter.getPriceComponentDetail();
	}

	private void initUI(){
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block");

		//自定义容器
		ERPPanel panel = new ERPPanel();
		panel.setWidth("500");
		panel.setHeader("Detail");
		mainLayout.addComponent(panel);

		//返回
		back = new Button(StringConstants.BACK);
		back.addStyleName("erp-btn erp-secondary");
		panel.addHeaderComponents(back);
		//删除
		delete = new Button(StringConstants.DELETE);
		delete.addStyleName("erp-btn erp-danger");
		panel.addHeaderComponents(delete);
		//保存
		submit=new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		panel.addHeaderComponents(submit);

		//表单
		VerticalLayout formLayout = new VerticalLayout();
		formLayout.addStyleName("erp-form");
		panel.addBodyContent(formLayout);

		HorizontalLayout componentTypeLayout = new HorizontalLayout();
		componentTypeLayout.addStyleName("erp-form-group");
		formLayout.addComponent(componentTypeLayout);
		Label componentType=new Label(StringConstants.Component_Type);
		componentType.setWidth("120");
		componentType.addStyleName("erp-form-label");
		componentTypeLayout.addComponent(componentType);
		componentTypeBox=new ComboBox();
		componentTypeBox.addStyleName("erp-form-control");
		componentTypeContainer=new BeanItemContainer<Item>(Item.class);
		componentTypeBox.setContainerDataSource(componentTypeContainer);
		componentTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		componentTypeBox.setItemCaptionPropertyId("name");
		componentTypeLayout.addComponent(componentTypeBox);

		HorizontalLayout componentNameLayout = new HorizontalLayout();
		componentNameLayout.addStyleName("erp-form-group");
		formLayout.addComponent(componentNameLayout);
		Label componentNameLabel=new Label(StringConstants.COMPONENT_NAME);
		componentNameLabel.setWidth("120");
		componentNameLabel.addStyleName("erp-form-label");
		componentName =new TextField();
		componentName.addStyleName("erp-form-control");
		componentNameLayout.addComponent(componentNameLabel);
		componentNameLayout.addComponent(componentName);
		// UOM
		HorizontalLayout uomLayout = new HorizontalLayout();
		uomLayout.addStyleName("erp-form-group");
		formLayout.addComponent(uomLayout);
		Label uomType=new Label(StringConstants.Uom_Type);
		uomType.setWidth("120px");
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
		formLayout.addComponent(precisionLayout);
		Label precisionLabel=new Label(StringConstants.precision);
		precisionLabel.setWidth("120px");
		precisionLabel.addStyleName("erp-form-label");
		precisionLayout.addComponent(precisionLabel);
		precisionName =new TextField();
		precisionName.addStyleName("erp-form-control");
		precisionLayout.addComponent(precisionName);

		HorizontalLayout componentDetailLayout = new HorizontalLayout();
		componentDetailLayout.addStyleName("erp-form-group");
		formLayout.addComponent(componentDetailLayout);
		Label componentDetailLabel=new Label(StringConstants.COMPONENT_DETAIL);
		componentDetailLabel.setWidth("120");
		componentDetailLabel.addStyleName("erp-form-label");
		componentDetailLayout.addComponent(componentDetailLabel);
		componentDetail =new TextField();
		componentDetail.addStyleName("erp-form-control");
		componentDetail.setEnabled(false);
		add = new Button(FontAwesome.PLUS);
		add.addStyleName("erp-input-addon");
		CssLayout grouplayout = new CssLayout(componentDetail, add);
		grouplayout.setWidth("240px");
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
				if(elementData.getPrecisionValue()!=null && !elementData.getPrecisionValue().equals("")){
					precisionTxtValue.setValue(elementData.getPrecisionValue().toString());
				}
				// 精确度的 
				precisionTxtValue.addValueChangeListener(e ->{
					elementData.setPrecisionValue(Integer.parseInt(precisionTxtValue.getValue()));
				});
				return precisionTxtValue;

			}
		});
		table.setVisibleColumns("priceIndex", "precisionValue");
		table.setPageLength(table.getItemIds().size());
		formLayout.addComponent(table);

		setCompositionRoot(mainLayout);

	}

	private void initEvent(){
		
		componentDetail.addValueChangeListener(e ->{
			if (componentDetail.getValue() != null)
				rebuildQPtable();
		});
		
		// 返回
		back.addClickListener(e -> {
			back();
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

			priceComponentDetail =presenter.getPriceComponentDetail();
			priceComponentDetail.setComponentType((Item) componentTypeBox.getValue());
			priceComponentDetail.setComponentName(componentName.getValue());
			priceComponentDetail.setComponentDetail(componentDetail.getValue());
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
			List<PriceComponentIndex> list= priceComponentIndexService.findByPriceComponent(priceComponentDetail);
			for(PriceComponentIndex index:list){
				priceComponentIndexService.delte(index);
			}
			for(PriceComponentIndex index:priceComponentIndexs){
				index.setPriceComponent(priceComponentDetail);
				priceComponentIndexService.save(index);

			}
		});

		// 删除
		delete.addClickListener(e -> {
			UI.getCurrent().addWindow(buildDeletePriceMessageBox());
		});

		add.addClickListener(e->{
			PriceFormulaWindow window = context.getBean(PriceFormulaWindow.class);
			window.getExpression(componentDetail);
			UI.getCurrent().addWindow(window);
		});
	}
	
	private void rebuildQPtable() {
		
		priceComponentDetail =presenter.getPriceComponentDetail();
		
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
			priceComponentDetail =presenter.getPriceComponentDetail();
			newIndex.setPriceComponent(priceComponentDetail);
			List<PriceComponentIndex> oldIndexs = priceComponentIndexService.findByPriceComponentAndPriceIndex(priceComponentDetail, component);
			if(oldIndexs.size() > 0){
				newIndex.setPrecisionValue(oldIndexs.get(0).getPrecisionValue());
			}
			priceComponentIndexs.add(newIndex);
		}

		indexContainer.removeAllItems();
		indexContainer.addAll(priceComponentIndexs);
	}

	public MessageBox buildDeletePriceMessageBox(){
		// Price删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e ->{
			box.close();
			// 删除
			presenter.delete();
		});
		box.setNoBtnEvent(e->{box.close();});
		return box;
	}
	@Override
	public void showError(String info) {
		NotificationUtil.error(info);

	}

	@Override
	public void init(Integer id) {
		presenter.init(id);

	}

	@Override
	public void back() {
		UI.getCurrent().getNavigator().navigateTo(PriceManageView.PRICE_MANAGE_VIEW);
		PriceManageView priceManageView =(PriceManageView) UI.getCurrent().getNavigator().getCurrentView();
		priceManageView.refresh();
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public void setPriceComponentDetail(PriceComponentDetail priceComponentDetail) {
		if(priceComponentDetail.getComponentType()!=null)
			componentTypeBox.setValue(priceComponentDetail.getComponentType());
		if(priceComponentDetail.getComponentName()!=null)
			componentName.setValue(priceComponentDetail.getComponentName());
		if(priceComponentDetail.getComponentDetail()!=null)
			componentDetail.setValue(priceComponentDetail.getComponentDetail());
		if(priceComponentDetail.getPrecisionValue()!=null )
			precisionName.setValue(priceComponentDetail.getPrecisionValue().toString());
		if(priceComponentDetail.getUom()!=null)
			uomBox.setValue(priceComponentDetail.getUom());
		
		rebuildQPtable();
		/*
		List<PriceComponentIndex> list= priceComponentIndexService.findByPriceComponent(priceComponentDetail);
		priceComponentIndexs.clear();
		priceComponentIndexs.addAll(list);
		indexContainer.removeAllItems();
		indexContainer.addAll(priceComponentIndexs);
		*/
	}

	@Override
	public void setItemList(List<Item> ItemList) {
		componentTypeContainer.removeAllItems();
		componentTypeContainer.addAll(ItemList);


	}
	@Override
	public void setUomTypeList(List<Item> ItemList) {
		uomTypeContainer.removeAllItems();
		uomTypeContainer.addAll(ItemList);		
	}
	@Override
	public String getPathName() {
		return "Price details";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.MONEY;
	}

	@Override
	public String getViewName() {
		return EDITPRICE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PriceManageView.PRICE_MANAGE_VIEW;
	}


}
