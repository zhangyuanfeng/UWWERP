package com.bpt.ui.view.report.vesselMovement;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Vector;
import java.util.logging.SimpleFormatter;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.ReportComment;
import com.bpt.entity.User;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.Resource.ResourceFilterGenerator;
import com.bpt.ui.view.report.Resource.Search.ResourceReportRequest;
import com.bpt.ui.view.report.Resource.Search.ResourceReportRespond;
import com.bpt.ui.view.report.Resource.Search.ResourceRequestWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Property.ReadOnlyException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.data.util.converter.Converter.ConversionException;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TextField;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = VesselMovementReportView.VesselMovemen_VIEW)
public class VesselMovementReportView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String VesselMovemen_VIEW = "VesselMovemenView";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractresourceService contractresourceService;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private List<Item> movementTypeList;

	private ItemGroup movementTypeGroup;
	/**
	 * 列名
	 */
	private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();

	/**
	 * 英文标题集合
	 */
	private Map<String, String> headerEndatas = new LinkedHashMap<String, String>();

	/**
	 * 数据集合
	 */
	private List<Map<String, Object>> datas = null;
	/**
	 * 元素集合
	 */
	private List<Map<String, Object>> elementDatas = null;
	/**
	 * BUY对应SELL集合
	 */
	private List<Map<String, Object>> sellDatas = null;
	/**
	 * BUY对应PORT集合
	 */
	private List<Map<String, Object>> portDatas = null;

	private TableExport tableExport;
	private Button setCondition;

	private ResourceReportRespond resourceReportRespond;

	private ErpIndexedContainer container;

	@Autowired
	private ResourceReportRequest resourceReportRequest;

	@Autowired
	private ItemService itemService;
	
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	
	@PostConstruct
	public void OperationView() {
		resourceReportRespond = new ResourceReportRespond();

		// setLocale(new Locale("ENGLISH"));
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();

		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		mainLayout.addComponent(buildActionLayout());

		setSizeFull();
		setCompositionRoot(mainLayout);
		
		// 查询处理数据
		updateData();
	}


	/**
	 * 导出按钮
	 * 
	 * @return
	 */
	private HorizontalLayout buildActionLayout() {
		HorizontalLayout ActionLayout = new HorizontalLayout();
		ActionLayout.addStyleName("erp-mb-15");
		ActionLayout.setWidth("100%");

		Button export = new Button(StringConstants.Export);
		ActionLayout.addComponent(export);
		ActionLayout.setComponentAlignment(export, Alignment.MIDDLE_RIGHT);
		export.addStyleName("erp-btn erp-primary erp-mr-5");

		tableExport = context.getBean(TableExport.class);
		tableExport.initData("Resource Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "VesselMov_Report.xlsx"));
		xlsxDownloader.extend(export);

		// 初始化Movement Type
		movementTypeGroup = new ItemGroup();
		movementTypeGroup.setId(ItemConstants.Movement_Type);
		movementTypeList = itemService.findByItemGroup(movementTypeGroup);
		
		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Vessel Mov Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "VesselMov_Report.xlsx"));
			downloader.extend(exportBT);
		});

		pagedFilterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					com.vaadin.v7.data.Item item = event.getItem();
					String resourceId = (String) item.getItemProperty("SCTRREF").getValue();
					Contractresource contractresouce = contractresourceService.findByResourceRef(resourceId);
					if (contractresouce.getContract().getStatusId().getStatusName().startsWith("Offer")) {
						UI.getCurrent().getNavigator().navigateTo(IntentionDetail.INTENTION_DETAIL);
						IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contractresouce.getContract());
					} else {
						UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
						ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contractresouce.getContract());
					}
				}

			}
		});
		
		pagedFilterTable.addGeneratedColumn("NOR_DATE", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {

				com.vaadin.v7.data.Item item = source.getItem(itemId);
				Date norDate = (Date) item.getItemProperty("NOR_DATE").getValue();
				String norType = (String) item.getItemProperty("NOR_STATUS").getValue();
				if (norDate == null) {
					return null;
				}
				
				SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");

				StringBuffer buffer = new StringBuffer();
				if (norType.equals("0") && norDate.after(new Date())) {
					buffer.append("<font style=\"font-weight: bold;\">");
					buffer.append(format.format(norDate));
					buffer.append("</font>");
				} else if(norType.equals("0") ) {
					buffer.append("<font style=\"color:red;\">");
					buffer.append(format.format(norDate));
					buffer.append("</font>");
				}else {
					buffer.append(format.format(norDate));
				}

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});
		
		pagedFilterTable.addGeneratedColumn("ACTION", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				com.vaadin.v7.data.Item item = source.getItem(itemId);
				String vesselMov = (String) item.getItemProperty("VESSELMOV").getValue();
				String resourceId = (String) item.getItemProperty("SCTRREF").getValue();
				String vesselDate = (String) item.getItemProperty("VESSELMOVDATE").getValue();

				HorizontalLayout actionLayout = new HorizontalLayout();
				ComboBox movementTypeValue = new ComboBox();
				BeanItemContainer movementTypeContainer = new BeanItemContainer<Item>(Item.class);
				movementTypeValue.addStyleName("erp-form-control");
				movementTypeContainer.addAll(movementTypeList);
				movementTypeValue.setContainerDataSource(movementTypeContainer);
				movementTypeValue.setImmediate(true);
				movementTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				movementTypeValue.setNullSelectionAllowed(true);
				movementTypeValue.setItemCaptionPropertyId("name");
				movementTypeValue.addStyleName("erp-form-control");
				
				if(vesselMov!=null) {
					Item mov = itemService.findByItemGroupAndDescription(movementTypeGroup, vesselMov);
					if(mov!=null) {
						movementTypeValue.setValue(mov);
					}else {
						movementTypeValue.setValue(null);
					}
				}else {				
					movementTypeValue.setValue(null);
				}
				
				actionLayout.addComponent(movementTypeValue);
				
				DateField dateValue = new DateField();
				dateValue.addStyleName("erp-form-control");
				actionLayout.addComponent(dateValue);
				
				SimpleDateFormat formate = new SimpleDateFormat("yyyyMMdd");
				
				if(vesselDate!=null&&vesselDate.length()==8) {
					try {
						dateValue.setValue(formate.parse(vesselDate));
					} catch (ReadOnlyException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					} catch (ConversionException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					} catch (ParseException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				}
				
				movementTypeValue.addValueChangeListener(e -> {
					if(movementTypeValue.getValue()!=null&&dateValue.getValue()!=null){
						Item movementType = (Item) movementTypeValue.getValue();
						Contractresource resource = contractresourceService.findByResourceRef(resourceId);
						 List<ContractShipmentEvent> eventList = contractShipmentEventService.findByContractresourceAndSubeventType(resource, movementType);
						 if(eventList.size() > 0) {
							 ContractShipmentEvent event = eventList.get(0);
							 event.setSubeventType((Item) movementTypeValue.getValue());
							 event.setEventTime(dateValue.getValue());
							 event.setUpdatedBy(getCurrentUser());
							 event.setUpdatedTime(new Date());
							 contractShipmentEventService.save(event);
						 }else {
							 ContractShipmentEvent event = new ContractShipmentEvent();
							 event.setContract(resource.getContract());
							 event.setContractresource(resource);
							 event.setContractresourceId(resource.getId());
							 event.setCreateBy(getCurrentUser());
							 
							 event.setEventId(ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getItem());
							 event.setEventName(ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getName());
							 event.setSubeventType((Item) movementTypeValue.getValue());
							 event.setEventTime(dateValue.getValue());
							 event.setUpdatedBy(getCurrentUser());
							 event.setUpdatedTime(new Date());
							 contractShipmentEventService.save(event);
						 }
						 
						 item.getItemProperty("VESSELMOV").setValue(movementType.getDescription());
						 item.getItemProperty("VESSELMOVDATE").setValue(formate.format(dateValue.getValue()));
					}
				});
				
				dateValue.addValueChangeListener(e->{
					if(movementTypeValue.getValue()!=null&&dateValue.getValue()!=null){
						Item movementType = (Item) movementTypeValue.getValue();
						Contractresource resource = contractresourceService.findByResourceRef(resourceId);
						 List<ContractShipmentEvent> eventList = contractShipmentEventService.findByContractresourceAndSubeventType(resource, movementType);
						 if(eventList.size() > 0) {
							 ContractShipmentEvent event = eventList.get(0);
							 event.setSubeventType((Item) movementTypeValue.getValue());
							 event.setEventTime(dateValue.getValue());
							 event.setUpdatedBy(getCurrentUser());
							 event.setUpdatedTime(new Date());
							 contractShipmentEventService.save(event);
						 }else {
							 ContractShipmentEvent event = new ContractShipmentEvent();
							 event.setContract(resource.getContract());
							 event.setContractresource(resource);
							 event.setContractresourceId(resource.getId());
							 event.setCreateBy(getCurrentUser());
							 
							 event.setEventId(ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getItem());
							 event.setEventName(ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getName());
							 event.setSubeventType((Item) movementTypeValue.getValue());
							 event.setEventTime(dateValue.getValue());
							 event.setUpdatedBy(getCurrentUser());
							 event.setUpdatedTime(new Date());
							 contractShipmentEventService.save(event);
						 }
						 item.getItemProperty("VESSELMOV").setValue(movementType.getDescription());
						 item.getItemProperty("VESSELMOVDATE").setValue(formate.format(dateValue.getValue()));
					}
				});
				
				return actionLayout;
			}
		});
		
		return ActionLayout;
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	

	@SuppressWarnings({ "serial", "unchecked" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"ef55934d-8978-11e7-8868-115056be5fdf");

		filterTable.setSizeFull();
		// filterTable.setFilterDecorator(new ResourceFilterDecorator());
		ResourceFilterGenerator rfg = new ResourceFilterGenerator();
		rfg.setSelectFilterColumns( "SELLER", "COST_CONTER", "VESSELMOV", "GRADE");
		// rfg.setFilterItems(filterItems);
		filterTable.setFilterGenerator(rfg);

		filterTable.setFilterBarVisible(true);
	
		tabsMap.put("COST_CONTER", String.class.getName());
		tabsMap.put("SCTRREF", String.class.getName());
		tabsMap.put("GRADE", String.class.getName());
		tabsMap.put("COMGROUP", String.class.getName());
		tabsMap.put("VESSEL_NAME", String.class.getName());
		tabsMap.put("VESSELMOV", String.class.getName());
		tabsMap.put("VESSELMOVDATE", String.class.getName());
		tabsMap.put("SELLER", String.class.getName());
		tabsMap.put("resouce_month", String.class.getName());
		tabsMap.put("BL_NO", String.class.getName());
		tabsMap.put("BL_PLACE", String.class.getName());
		tabsMap.put("NOR_DATE", Date.class.getName());
		tabsMap.put("NOR_STATUS", String.class.getName());
		tabsMap.put("ACTION", String.class.getName());

		headerEndatas.put("COST_CONTER", "团队");
		headerEndatas.put("SELLER", "上家");
		headerEndatas.put("resouce_month", "资源月份");
		headerEndatas.put("SCTRREF", "资源号");
		headerEndatas.put("GRADE", "品名");
		headerEndatas.put("COMGROUP", "大类");
		headerEndatas.put("VESSEL_NAME", "船名");
		headerEndatas.put("VESSELMOV", "船动态");
		headerEndatas.put("VESSELMOVDATE", "船动态时间");
		headerEndatas.put("BL_NO", "BL No.");
		headerEndatas.put("BL_PLACE", " BL Issued Place");
		headerEndatas.put("NOR_DATE", "Nor");
		headerEndatas.put("ACTION", "ACTION");
		
		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);


		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}

		filterTable.setVisibleColumns("COST_CONTER","SELLER","resouce_month","SCTRREF","GRADE","COMGROUP","VESSEL_NAME","VESSELMOVDATE", "BL_NO","BL_PLACE","NOR_DATE","ACTION" );
		
	//	container.addAll(datas);
		return filterTable;
	}

	public void updateData() {
		// 获取所需数据
		datas = reportService.findMapObj(StringConstants.VESSELMOV_Report_Query);

		container.removeAllItems();
		container.removeAllContainerFilters();
		container.addAll(datas);
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Resource Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return VesselMovemen_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}

	/**
	 * remove List中的元素
	 * 
	 * @param list
	 * @param target
	 */
	public static void removeList(List<Map<String, Object>> list, Map<String, Object> target) {
		for (int i = list.size() - 1; i >= 0; i--) {
			Map<String, Object> item = list.get(i);
			if (target.equals(item)) {
				list.remove(item);
			}
		}
	}

	public ResourceReportRespond getResourceReportRespond() {
		return resourceReportRespond;
	}

	public void setResourceReportRespond(ResourceReportRespond resourceReportRespond) {
		this.resourceReportRespond = resourceReportRespond;
	}

}
