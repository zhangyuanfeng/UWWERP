package com.bpt.ui.view.manage.ship.ship.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.ship.ShipManageView;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = EditShipViewImpl.EDITSHIP_VIEW)
public class EditShipViewImpl extends CustomComponent implements BaseView, EditShipView {
	public final static String EDITSHIP_VIEW = "editShipIdView";
	private EditShipPresenter presenter;
	private BeanItemContainer<Item> shipTypeContainer;
	private ComboBox shipTypeComboBox;
	private BeanItemContainer<Company> shipOwnerContainer;
	private ComboBox shipOwnerComboBox;
	private TextField imo;
	private TextField mmsi;
	private TextField name;
	private Button commit;
	private Button back;
	private Button delete;
	private TextField parameters;
	private TextField dwt;
	private TextField keelHeight;
	private TextField previousName;
	private DateField buildDate;
	private TextField flag;
	private ComboBox classSocietyIdBox;
	private TextField draught;
	private TextField loa;
	private TextField beam;
	private TextField mouldedDepth;
	private TextField keelToHatchCoamingDistance;
	private TextField tpc;
	private TextField grt;
	private TextField nrt;
	private TextField wlthcNormal;
	private TextField wlthcFully;
	private CheckBox strengthenedCheck;
	private CheckBox equippedWithCentrelineCompassCheck;
	private DateField lastDrydockDate;
	private TextField piClub;
	private TextField hullMachineryValue;
	private TextField insurersDetail;
	private BeanItemContainer<Item> classSocietyContainer;

	public EditShipViewImpl(@Autowired ApplicationContext context) {
		presenter = context.getBean(EditShipPresenter.class, this);

		initUI();
		initEvent();
	}

	public void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block");

		// 自定义容器
		// 自定义容器
		ERPPanel panel = new ERPPanel();
		panel.setWidth("100%");
		panel.setHeader("Detail");
		mainLayout.addComponent(panel);

		// 返回
		back = new Button(StringConstants.BACK);
		back.addStyleName("erp-btn erp-secondary");
		panel.addHeaderComponents(back);

		delete = new Button(StringConstants.DELETE);
		// operation.addComponent(delete);
		// operation.setComponentAlignment(delete, Alignment.MIDDLE_RIGHT);

		// 保存
		commit = new Button(StringConstants.SUBMIT);
		commit.addStyleName("erp-btn erp-dark");
		panel.addHeaderComponents(commit);

		// grid view
		GridLayout grid = new GridLayout(4, 7);
		grid.addStyleName("erp-form");
		grid.setSpacing(true);
		panel.addBodyContent(grid);

		//
		HorizontalLayout shipOwnerLayout = new HorizontalLayout();
		shipOwnerLayout.addStyleName("erp-form-group erp-form-control-required");
		grid.addComponent(shipOwnerLayout, 0, 0);
		Label shipOwnerLabel = new Label(StringConstants.SHIP_OWNER);
		shipOwnerLabel.addStyleName("erp-form-label erp-min-lg");
		shipOwnerLayout.addComponent(shipOwnerLabel);
		shipOwnerComboBox = new ComboBox();
		shipOwnerComboBox.addStyleName("erp-form-control");
		shipOwnerComboBox.setRequired(true);
		shipOwnerComboBox.setRequiredError(StringConstants.SHIP_OWNER_CAN_NOT_BE_NULL);
		shipOwnerContainer = new BeanItemContainer<Company>(Company.class);
		shipOwnerComboBox.setContainerDataSource(shipOwnerContainer);
		shipOwnerComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		shipOwnerComboBox.setItemCaptionPropertyId("companyName");
		shipOwnerLayout.addComponent(shipOwnerComboBox);

		//
		HorizontalLayout shipTypeLayout = new HorizontalLayout();
		shipTypeLayout.addStyleName("erp-form-group erp-form-control-required");
		grid.addComponent(shipTypeLayout, 0, 1);
		Label shipTypeLabel = new Label(StringConstants.SHIP_TYPE);
		shipTypeLabel.addStyleName("erp-form-label erp-min-lg");
		shipTypeLayout.addComponent(shipTypeLabel);
		shipTypeComboBox = new ComboBox();
		shipTypeComboBox.addStyleName("erp-form-control");
		shipTypeComboBox.setRequired(true);
		shipTypeComboBox.setRequiredError(StringConstants.SHIP_TYPE_CAN_NOT_BE_NULL);
		shipTypeContainer = new BeanItemContainer<Item>(Item.class);
		shipTypeComboBox.setContainerDataSource(shipTypeContainer);
		shipTypeComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		shipTypeComboBox.setItemCaptionPropertyId("name");
		shipTypeLayout.addComponent(shipTypeComboBox);

		//
		HorizontalLayout imoLayout = new HorizontalLayout();
		imoLayout.addStyleName("erp-form-group");
		grid.addComponent(imoLayout, 0, 2);
		Label imoLabel = new Label(StringConstants.SHIP_IMO);
		imoLabel.addStyleName("erp-form-label erp-min-lg");
		imoLayout.addComponent(imoLabel);
		imo = new TextField();
		imo.addStyleName("erp-form-control");
		imo.addValidator(new StringLengthValidator("The Ship IMO must be 0-50 characters.", 0, 50, true));
		imoLayout.addComponent(imo);

		//
		HorizontalLayout mmsiLayout = new HorizontalLayout();
		mmsiLayout.addStyleName("erp-form-group");
		grid.addComponent(mmsiLayout, 0, 3);
		Label mmsiLabel = new Label(StringConstants.SHIP_MMSI);
		mmsiLabel.addStyleName("erp-form-label erp-min-lg");
		mmsiLayout.addComponent(mmsiLabel);
		mmsi = new TextField();
		mmsi.addStyleName("erp-form-control");
		mmsi.addValidator(new StringLengthValidator("The Ship MMSI must be 0-50 characters.", 0, 50, true));
		mmsiLayout.addComponent(mmsi);

		//
		HorizontalLayout nameLayout = new HorizontalLayout();
		nameLayout.addStyleName("erp-form-group erp-form-control-required");
		grid.addComponent(nameLayout, 0, 4);
		Label nameLabel = new Label(StringConstants.SHIP_NAME);
		nameLabel.addStyleName("erp-form-label erp-min-lg");
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.addStyleName("erp-form-control");
		name.setRequired(true);
		name.setRequiredError(StringConstants.SHIP_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Ship Name must be 1-255 characters.", 1, 255, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);

		// parameters布局
		HorizontalLayout parametersLayout = new HorizontalLayout();
		parametersLayout.addStyleName("erp-form-group");
		grid.addComponent(parametersLayout, 0, 5);
		Label parametersLabel = new Label(StringConstants.PARAMETERS);
		parametersLabel.addStyleName("erp-form-label erp-min-lg");
		parametersLayout.addComponent(parametersLabel);
		parameters = new TextField();
		parameters.addStyleName("erp-form-control");
		parameters.addValidator(new StringLengthValidator("The Parameters must be 0-50 characters.", 0, 50, true));
		parametersLayout.addComponent(parameters);

		// dwt布局
		HorizontalLayout dwtLayout = new HorizontalLayout();
		dwtLayout.addStyleName("erp-form-group");
		grid.addComponent(dwtLayout, 0, 6);
		Label dwtLabel = new Label(StringConstants.DWT);
		dwtLabel.addStyleName("erp-form-label erp-min-lg");
		dwtLayout.addComponent(dwtLabel);
		dwt = new TextField();
		dwt.addStyleName("erp-form-control");
		dwt.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Dwt is a Double and has 1-3 decimal places."));
		dwtLayout.addComponent(dwt);

		// keel height布局
		HorizontalLayout keelHeightLayout = new HorizontalLayout();
		keelHeightLayout.addStyleName("erp-form-group");
		grid.addComponent(keelHeightLayout, 1, 0);
		Label keelHeightLabel = new Label(StringConstants.KEEL_HEIGHT);
		keelHeightLabel.addStyleName("erp-form-label erp-min-lg");
		keelHeightLayout.addComponent(keelHeightLabel);
		keelHeight = new TextField();
		keelHeight.addStyleName("erp-form-control");
		keelHeight.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Keel Height is a Double and has 1-3 decimal places."));
		keelHeightLayout.addComponent(keelHeight);

		// previous name布局
		HorizontalLayout previousNameLayout = new HorizontalLayout();
		previousNameLayout.addStyleName("erp-form-group");
		grid.addComponent(previousNameLayout, 1, 1);
		Label previousNameLabel = new Label(StringConstants.PREVIOUS_NAME);
		previousNameLabel.addStyleName("erp-form-label erp-min-lg");
		previousNameLayout.addComponent(previousNameLabel);
		previousName = new TextField();
		previousName.addStyleName("erp-form-control");
		previousName.addValidator(new StringLengthValidator("The PreviousName must be 0-50 characters.", 0, 50, true));
		previousNameLayout.addComponent(previousName);

		// buildDate布局
		HorizontalLayout buildDateLayout = new HorizontalLayout();
		buildDateLayout.addStyleName("erp-form-group");
		grid.addComponent(buildDateLayout, 1, 2);
		Label buildDateLabel = new Label(StringConstants.BUILD_DATE);
		buildDateLabel.addStyleName("erp-form-label erp-min-lg");
		buildDateLayout.addComponent(buildDateLabel);
		buildDate = new DateField();
		buildDate.addStyleName("erp-form-control");
		buildDateLayout.addComponent(buildDate);

		// flag布局
		HorizontalLayout flagLayout = new HorizontalLayout();
		flagLayout.addStyleName("erp-form-group");
		grid.addComponent(flagLayout, 1, 3);
		Label flagLabel = new Label(StringConstants.FLAG);
		flagLabel.addStyleName("erp-form-label erp-min-lg");
		flagLayout.addComponent(flagLabel);
		flag = new TextField();
		flag.addStyleName("erp-form-control");
		flag.addValidator(new StringLengthValidator("The Flag must be 0-50 characters.", 0, 50, true));
		flagLayout.addComponent(flag);

		// classSocietyId布局
		HorizontalLayout classSocietyIdLayout = new HorizontalLayout();
		classSocietyIdLayout.addStyleName("erp-form-group");
		grid.addComponent(classSocietyIdLayout, 1, 4);
		Label classSocietyIdLabel = new Label(StringConstants.CLASS_SOCIETY_ID);
		classSocietyIdLabel.addStyleName("erp-form-label erp-min-lg");
		classSocietyIdLayout.addComponent(classSocietyIdLabel);
		classSocietyIdBox = new ComboBox();
		classSocietyIdBox.addStyleName("erp-form-control");
		classSocietyContainer = new BeanItemContainer<Item>(Item.class);
		classSocietyIdBox.setContainerDataSource(classSocietyContainer);
		classSocietyIdBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		classSocietyIdBox.setItemCaptionPropertyId("name");
		classSocietyIdLayout.addComponent(classSocietyIdBox);

		// draught布局
		HorizontalLayout draughtLayout = new HorizontalLayout();
		draughtLayout.addStyleName("erp-form-group");
		grid.addComponent(draughtLayout, 1, 5);
		Label draughtLabel = new Label(StringConstants.DRAUGHT);
		draughtLabel.addStyleName("erp-form-label erp-min-lg");
		draughtLayout.addComponent(draughtLabel);
		draught = new TextField();
		draught.addStyleName("erp-form-control");
		draught.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Draught is a Double and has 1-3 decimal places."));
		draughtLayout.addComponent(draught);

		// loa布局
		HorizontalLayout loaLayout = new HorizontalLayout();
		loaLayout.addStyleName("erp-form-group");
		grid.addComponent(loaLayout, 1, 6);
		Label loaLabel = new Label(StringConstants.LOA);
		loaLabel.addStyleName("erp-form-label erp-min-lg");
		loaLayout.addComponent(loaLabel);
		loa = new TextField();
		loa.addStyleName("erp-form-control");
		loa.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Loa is a Double and has 1-3 decimal places."));
		loaLayout.addComponent(loa);

		// beam布局
		HorizontalLayout beamLayout = new HorizontalLayout();
		beamLayout.addStyleName("erp-form-group");
		grid.addComponent(beamLayout, 2, 0);
		Label beamLabel = new Label(StringConstants.BEAM);
		beamLabel.addStyleName("erp-form-label erp-min-lg");
		beamLayout.addComponent(beamLabel);
		beam = new TextField();
		beam.addStyleName("erp-form-control");
		beam.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Beam is a Double and has 1-3 decimal places."));
		beamLayout.addComponent(beam);

		// mouldedDepth布局
		HorizontalLayout mouldedDepthLayout = new HorizontalLayout();
		mouldedDepthLayout.addStyleName("erp-form-group");
		grid.addComponent(mouldedDepthLayout, 2, 1);
		Label mouldedDepthLabel = new Label(StringConstants.MOULDED_DEPTH);
		mouldedDepthLabel.addStyleName("erp-form-label erp-min-lg");
		mouldedDepthLayout.addComponent(mouldedDepthLabel);
		mouldedDepth = new TextField();
		mouldedDepth.addStyleName("erp-form-control");
		mouldedDepth.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Moulded Depth is a Double and has 1-3 decimal places."));
		mouldedDepthLayout.addComponent(mouldedDepth);

		// keelToHatchCoamingDistance布局
		HorizontalLayout keelToHatchCoamingDistanceLayout = new HorizontalLayout();
		keelToHatchCoamingDistanceLayout.addStyleName("erp-form-group");
		grid.addComponent(keelToHatchCoamingDistanceLayout, 2, 2);
		Label keelToHatchCoamingDistanceLabel = new Label(StringConstants.KEEL_TO_HATCH_COAMING_DISTANCE);
		keelToHatchCoamingDistanceLabel.addStyleName("erp-form-label erp-min-lg");
		keelToHatchCoamingDistanceLayout.addComponent(keelToHatchCoamingDistanceLabel);
		keelToHatchCoamingDistance = new TextField();
		keelToHatchCoamingDistance.addStyleName("erp-form-control");
		mouldedDepth.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Moulded Depth is a Double and has 1-3 decimal places."));
		keelToHatchCoamingDistanceLayout.addComponent(keelToHatchCoamingDistance);

		// tpc布局
		HorizontalLayout tpcLayout = new HorizontalLayout();
		tpcLayout.addStyleName("erp-form-group");
		grid.addComponent(tpcLayout, 2, 3);
		Label tpcLabel = new Label(StringConstants.TPC);
		tpcLabel.addStyleName("erp-form-label erp-min-lg");
		tpcLayout.addComponent(tpcLabel);
		tpc = new TextField();
		tpc.addStyleName("erp-form-control");
		tpc.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Tpc is a Double and has 1-3 decimal places."));
		tpcLayout.addComponent(tpc);

		// grt布局
		HorizontalLayout grtLayout = new HorizontalLayout();
		grtLayout.addStyleName("erp-form-group");
		grid.addComponent(grtLayout, 2, 4);
		Label grtLabel = new Label(StringConstants.GRT);
		grtLabel.addStyleName("erp-form-label erp-min-lg");
		grtLayout.addComponent(grtLabel);
		grt = new TextField();
		grt.addStyleName("erp-form-control");
		grt.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Grt is a Double and has 1-3 decimal places."));
		grtLayout.addComponent(grt);

		// nrt布局
		HorizontalLayout nrtLayout = new HorizontalLayout();
		nrtLayout.addStyleName("erp-form-group");
		grid.addComponent(nrtLayout, 2, 5);
		Label nrtLabel = new Label(StringConstants.NRT);
		nrtLabel.addStyleName("erp-form-label erp-min-lg");
		nrtLayout.addComponent(nrtLabel);
		nrt = new TextField();
		nrt.addStyleName("erp-form-control");
		nrt.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Nrt is a Double and has 1-3 decimal places."));
		nrtLayout.addComponent(nrt);

		// wlthcNormal布局
		HorizontalLayout wlthcNormalLayout = new HorizontalLayout();
		wlthcNormalLayout.addStyleName("erp-form-group");
		grid.addComponent(wlthcNormalLayout, 2, 6);
		Label wlthcNormalLabel = new Label(StringConstants.WLTHC_NORMAL);
		wlthcNormalLabel.addStyleName("erp-form-label erp-min-lg");
		wlthcNormalLayout.addComponent(wlthcNormalLabel);
		wlthcNormal = new TextField();
		wlthcNormal.addStyleName("erp-form-control");
		wlthcNormal.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Wlthc Normal is a Double and has 1-3 decimal places."));
		wlthcNormalLayout.addComponent(wlthcNormal);

		// wlthcFully布局
		HorizontalLayout wlthcFullyLayout = new HorizontalLayout();
		wlthcFullyLayout.addStyleName("erp-form-group");
		grid.addComponent(wlthcFullyLayout, 3, 0);
		Label wlthcFullyLabel = new Label(StringConstants.WLTHC_FULLY);
		wlthcFullyLabel.addStyleName("erp-form-label erp-min-lg");
		wlthcFullyLayout.addComponent(wlthcFullyLabel);
		wlthcFully = new TextField();
		wlthcFully.addStyleName("erp-form-control");
		wlthcFully.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Wlthc Fully is a Double and has 1-3 decimal places."));
		wlthcFullyLayout.addComponent(wlthcFully);

		// strengthened布局
		HorizontalLayout strengthenedLayout = new HorizontalLayout();
		strengthenedLayout.addStyleName("erp-form-group");
		grid.addComponent(strengthenedLayout, 3, 1);
		Label strengthenedLabel = new Label(StringConstants.STRENGTHENED);
		strengthenedLabel.addStyleName("erp-form-label erp-min-lg");
		strengthenedLayout.addComponent(strengthenedLabel);
		strengthenedCheck = new CheckBox();
		strengthenedCheck.addStyleName("erp-checkbox");
		strengthenedLayout.addComponent(strengthenedCheck);

		// equippedWithCentrelineCompass布局
		HorizontalLayout equippedWithCentrelineCompassLayout = new HorizontalLayout();
		equippedWithCentrelineCompassLayout.addStyleName("erp-form-group");
		grid.addComponent(equippedWithCentrelineCompassLayout, 3, 2);
		Label equippedWithCentrelineCompassLabel = new Label(StringConstants.EQUIPPED_WITH_CENTREL_LINR_COMPASS);
		equippedWithCentrelineCompassLabel.addStyleName("erp-form-label erp-min-lg");
		equippedWithCentrelineCompassLayout.addComponent(equippedWithCentrelineCompassLabel);
		equippedWithCentrelineCompassCheck = new CheckBox();
		equippedWithCentrelineCompassCheck.addStyleName("erp-checkbox");
		equippedWithCentrelineCompassLayout.addComponent(equippedWithCentrelineCompassCheck);

		// lastDrydockDate布局
		HorizontalLayout lastDrydockDateLayout = new HorizontalLayout();
		lastDrydockDateLayout.addStyleName("erp-form-group");
		grid.addComponent(lastDrydockDateLayout, 3, 3);
		Label lastDrydockDateLabel = new Label(StringConstants.LAST_DRYDOCK_DATE);
		lastDrydockDateLabel.addStyleName("erp-form-label erp-min-lg");
		lastDrydockDateLayout.addComponent(lastDrydockDateLabel);
		lastDrydockDate = new DateField();
		lastDrydockDate.addStyleName("erp-form-control");
		lastDrydockDateLayout.addComponent(lastDrydockDate);

		// piClub布局
		HorizontalLayout piClubLayout = new HorizontalLayout();
		piClubLayout.addStyleName("erp-form-group");
		grid.addComponent(piClubLayout, 3, 4);
		Label piClubLabel = new Label(StringConstants.PICLUB);
		piClubLabel.addStyleName("erp-form-label erp-min-lg");
		piClubLayout.addComponent(piClubLabel);
		piClub = new TextField();
		piClub.addStyleName("erp-form-control");
		piClub.addValidator(new StringLengthValidator("The PiClub must be 0-50 characters.", 0, 50, true));
		piClubLayout.addComponent(piClub);

		// hullMachineryValue布局
		HorizontalLayout hullMachineryValuelayout = new HorizontalLayout();
		hullMachineryValuelayout.addStyleName("erp-form-group");
		grid.addComponent(hullMachineryValuelayout, 3, 5);
		Label hullMachineryValueLabel = new Label(StringConstants.HULL_MACHINERY_VALUE);
		hullMachineryValueLabel.addStyleName("erp-form-label erp-min-lg");
		hullMachineryValuelayout.addComponent(hullMachineryValueLabel);
		hullMachineryValue = new TextField();
		hullMachineryValue.addStyleName("erp-form-control");
		hullMachineryValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
				"The Hull Machinery Value is a Double and has 1-3 decimal places."));
		hullMachineryValuelayout.addComponent(hullMachineryValue);

		// insurersDetail布局
		HorizontalLayout insurersDetailLayout = new HorizontalLayout();
		insurersDetailLayout.addStyleName("erp-form-group");
		grid.addComponent(insurersDetailLayout, 3, 6);
		Label insurersDetailLabel = new Label(StringConstants.INSURERS_DETAIL);
		insurersDetailLabel.addStyleName("erp-form-label erp-min-lg");
		insurersDetailLayout.addComponent(insurersDetailLabel);
		insurersDetail = new TextField();
		insurersDetail.addStyleName("erp-form-control");
		insurersDetail
				.addValidator(new StringLengthValidator("The Insurers Detail must be 0-50 characters.", 0, 50, true));
		insurersDetailLayout.addComponent(insurersDetail);

		insurersDetailLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		setCompositionRoot(mainLayout);

	}

	public void initEvent() {
		name.addValueChangeListener(e -> {
			try {
				name.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				name.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		imo.addValueChangeListener(e -> {
			try {
				imo.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				imo.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		mmsi.addValueChangeListener(e -> {
			try {
				mmsi.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				mmsi.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		parameters.addValueChangeListener(e -> {
			try {
				parameters.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				parameters.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		dwt.addValueChangeListener(e -> {
			try {
				String value = dwt.getValue();
				String newstr = dwt.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					dwt.setValue(newstr);
					return;
				}
				dwt.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				dwt.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		keelHeight.addValueChangeListener(e -> {
			try {
				String value = keelHeight.getValue();
				String newstr = keelHeight.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					keelHeight.setValue(newstr);
					return;
				}

				keelHeight.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				keelHeight.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		previousName.addValueChangeListener(e -> {
			try {
				previousName.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				previousName.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		buildDate.addValueChangeListener(e -> {
			try {
				buildDate.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				buildDate.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		flag.addValueChangeListener(e -> {
			try {
				flag.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				flag.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		draught.addValueChangeListener(e -> {
			try {
				String value = draught.getValue();
				String newstr = draught.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					draught.setValue(newstr);
					return;
				}
				draught.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				draught.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		loa.addValueChangeListener(e -> {
			try {
				String value = loa.getValue();
				String newstr = loa.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					loa.setValue(newstr);
					return;
				}
				loa.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				loa.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		beam.addValueChangeListener(e -> {
			try {
				String value = beam.getValue();
				String newstr = beam.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					beam.setValue(newstr);
					return;
				}
				beam.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				beam.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		mouldedDepth.addValueChangeListener(e -> {
			try {
				String value = mouldedDepth.getValue();
				String newstr = mouldedDepth.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					mouldedDepth.setValue(newstr);
					return;
				}
				mouldedDepth.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				mouldedDepth.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		keelToHatchCoamingDistance.addValueChangeListener(e -> {
			try {
				String value = keelToHatchCoamingDistance.getValue();
				String newstr = keelToHatchCoamingDistance.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					keelToHatchCoamingDistance.setValue(newstr);
					return;
				}

				keelToHatchCoamingDistance.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				keelToHatchCoamingDistance.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		tpc.addValueChangeListener(e -> {
			try {
				String value = tpc.getValue();
				String newstr = tpc.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					tpc.setValue(newstr);
					return;
				}

				tpc.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				tpc.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		grt.addValueChangeListener(e -> {
			try {
				String value = grt.getValue();
				String newstr = grt.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					grt.setValue(newstr);
					return;
				}
				grt.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				grt.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		nrt.addValueChangeListener(e -> {
			try {
				String value = nrt.getValue();
				String newstr = nrt.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					nrt.setValue(newstr);
					return;
				}

				nrt.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				nrt.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		wlthcNormal.addValueChangeListener(e -> {
			try {
				String value = wlthcNormal.getValue();
				String newstr = wlthcNormal.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					wlthcNormal.setValue(newstr);
					return;
				}
				wlthcNormal.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				wlthcNormal.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		wlthcFully.addValueChangeListener(e -> {
			try {
				String value = wlthcFully.getValue();
				String newstr = wlthcFully.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					wlthcFully.setValue(newstr);
					return;
				}
				wlthcFully.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				wlthcFully.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		piClub.addValueChangeListener(e -> {
			try {
				piClub.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				piClub.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		hullMachineryValue.addValueChangeListener(e -> {
			try {
				String value = hullMachineryValue.getValue();
				String newstr = hullMachineryValue.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					hullMachineryValue.setValue(newstr);
					return;
				}
				hullMachineryValue.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				hullMachineryValue.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		insurersDetail.addValueChangeListener(e -> {
			try {
				insurersDetail.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				insurersDetail.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		commit.addClickListener(e -> {
			// commit.setEnabled(false);

			if (shipOwnerComboBox.getValue() == null) {
				NotificationUtil.error(StringConstants.SHIP_OWNER_CAN_NOT_BE_NULL);
				return;
			}

			if (shipTypeComboBox.getValue() == null) {
				NotificationUtil.error(StringConstants.SHIP_TYPE_CAN_NOT_BE_NULL);
				return;
			}

			Ship ship = presenter.getShip();

			if (shipTypeComboBox.getValue() != null) {
				Item type = (Item) shipTypeComboBox.getValue();
				ship.setShipTypeId(type.getId());
			} else {
				ship.setShipTypeId(null);
			}

			if (shipOwnerComboBox.getValue() != null) {
				Company owner = (Company) shipOwnerComboBox.getValue();
				ship.setOwnerId(owner.getId());
			} else {
				ship.setOwnerId(null);
			}

			ship.setMmsi(mmsi.getValue());
			ship.setImo(imo.getValue());
			ship.setName(name.getValue());

			ship.setParameters(parameters.getValue());

			if ((dwt.getValue() != null) && (!dwt.getValue().equals("")))
				ship.setDwt(new Integer(dwt.getValue()));

			if ((keelHeight.getValue() != null) && (!keelHeight.getValue().equals("")))
				ship.setKeelHeight(new Double(keelHeight.getValue()));

			ship.setPreviousName(previousName.getValue());
			ship.setBuildDate(buildDate.getValue());
			ship.setFlag(flag.getValue());
			ship.setClassSocietyId((Item) classSocietyIdBox.getValue());

			if ((draught.getValue() != null) && (!draught.getValue().equals("")))
				ship.setDraught(new Double(draught.getValue()));

			if ((loa.getValue() != null) && (!loa.getValue().equals("")))
				ship.setLoa(new Double(loa.getValue()));

			if ((beam.getValue() != null) && (!beam.getValue().equals("")))
				ship.setBeam(new Double(beam.getValue()));

			if ((mouldedDepth.getValue() != null) && (!mouldedDepth.getValue().equals("")))
				ship.setMouldedDepth(new Double(mouldedDepth.getValue()));

			if ((keelToHatchCoamingDistance.getValue() != null) && (!keelToHatchCoamingDistance.getValue().equals("")))
				ship.setKeelToHatchCoamingDistance(new Double(keelToHatchCoamingDistance.getValue()));

			if ((tpc.getValue() != null) && (!tpc.getValue().equals("")))
				ship.setTpc(new Double(tpc.getValue()));

			if ((grt.getValue() != null) && (!grt.getValue().equals("")))
				ship.setGrt(new Double(grt.getValue()));

			if ((nrt.getValue() != null) && (!nrt.getValue().equals("")))
				ship.setNrt(new Double(nrt.getValue()));

			if ((wlthcNormal.getValue() != null) && (!wlthcNormal.getValue().equals("")))
				ship.setWlthcNormal(new Double(wlthcNormal.getValue()));

			if ((wlthcFully.getValue() != null) && (!wlthcFully.getValue().equals("")))
				ship.setWlthcFully(new Double(wlthcFully.getValue()));

			ship.setStrengthened(strengthenedCheck.getValue());

			ship.setEquippedWithCentrelineCompass(equippedWithCentrelineCompassCheck.getValue());

			ship.setLastDrydockDate(lastDrydockDate.getValue());

			ship.setPiClub(piClub.getValue());

			if ((hullMachineryValue.getValue() != null) && (!hullMachineryValue.getValue().equals("")))
				ship.setHullMachineryValue(new Double(hullMachineryValue.getValue()));

			ship.setInsurersDetail(insurersDetail.getValue());

			if (name.getValue().isEmpty())
				showInfo(StringConstants.SHIP_NAME_CANNOT_BE_NULL);
			else {
				presenter.save();
			}

		});
		// 删除
		delete.addClickListener(e -> {
			presenter.delete();
			back();
		});
		// 返回
		back.addClickListener(e -> {
			back();
		});
	}

	public EditShipPresenter getPresenter() {
		return presenter;
	}

	// 将卡片上的信息带过来
	public void initShip(Ship ship, Item type, Company owner) {
		if (owner == null)
			shipOwnerComboBox.clear();
		else
			shipOwnerComboBox.setValue(owner);

		if (type == null)
			shipTypeComboBox.clear();
		else
			shipTypeComboBox.setValue(type);

		if (ship.getImo() == null)
			imo.clear();
		else
			imo.setValue(ship.getImo());

		if (ship.getMmsi() == null)
			mmsi.clear();
		else
			mmsi.setValue(ship.getMmsi());

		if (ship.getName() == null)
			name.clear();
		else
			name.setValue(ship.getName());
		if (ship.getParameters() == null)
			parameters.clear();
		else
			parameters.setValue(ship.getParameters());

		if (ship.getDwt() == null)
			dwt.clear();
		else
			dwt.setValue(ship.getDwt().toString());

		if (ship.getKeelHeight() == null)
			keelHeight.clear();
		else
			keelHeight.setValue(NumberUtils.doubleToString(ship.getKeelHeight()));

		if (ship.getPreviousName() == null)
			previousName.clear();
		else
			previousName.setValue(ship.getPreviousName());

		if (ship.getBuildDate() == null)
			buildDate.clear();
		else
			buildDate.setValue(ship.getBuildDate());

		if (ship.getFlag() == null)
			flag.clear();
		else
			flag.setValue(ship.getFlag());

		if (ship.getClassSocietyId() == null)
			classSocietyIdBox.clear();
		else
			classSocietyIdBox.setValue(ship.getClassSocietyId());

		if (ship.getDraught() == null)
			draught.clear();
		else
			draught.setValue(NumberUtils.doubleToString(ship.getDraught()));

		if (ship.getLoa() == null)
			loa.clear();
		else
			loa.setValue(NumberUtils.doubleToString(ship.getLoa()));

		if (ship.getBeam() == null)
			beam.clear();
		else
			beam.setValue(NumberUtils.doubleToString(ship.getBeam()));

		if (ship.getMouldedDepth() == null)
			mouldedDepth.clear();
		else
			mouldedDepth.setValue(NumberUtils.doubleToString(ship.getMouldedDepth()));

		if (ship.getKeelToHatchCoamingDistance() == null)
			keelToHatchCoamingDistance.clear();
		else
			keelToHatchCoamingDistance.setValue(NumberUtils.doubleToString(ship.getKeelToHatchCoamingDistance()));

		if (ship.getTpc() == null)
			tpc.clear();
		else
			tpc.setValue(NumberUtils.doubleToString(ship.getTpc()));

		if (ship.getGrt() == null)
			grt.clear();
		else
			grt.setValue(NumberUtils.doubleToString(ship.getGrt()));

		if (ship.getNrt() == null)
			nrt.clear();
		else
			nrt.setValue(NumberUtils.doubleToString(ship.getNrt()));

		if (ship.getWlthcNormal() == null)
			wlthcNormal.clear();
		else
			wlthcNormal.setValue(NumberUtils.doubleToString(ship.getWlthcNormal()));

		if (ship.getWlthcFully() == null)
			wlthcFully.clear();
		else
			wlthcFully.setValue(NumberUtils.doubleToString(ship.getWlthcFully()));

		strengthenedCheck.setValue(ship.getStrengthened());
		equippedWithCentrelineCompassCheck.setValue(ship.getEquippedWithCentrelineCompass());

		if (ship.getLastDrydockDate() == null)
			lastDrydockDate.clear();
		else
			lastDrydockDate.setValue(ship.getLastDrydockDate());

		if (ship.getPiClub() == null)
			piClub.clear();
		else
			piClub.setValue(ship.getPiClub());

		if (ship.getHullMachineryValue() == null)
			hullMachineryValue.clear();
		else
			hullMachineryValue.setValue(NumberUtils.doubleToString(ship.getHullMachineryValue()));

		if (ship.getInsurersDetail() == null)
			insurersDetail.clear();
		else
			insurersDetail.setValue(ship.getInsurersDetail());

	}

	// 初始化下拉框
	public void initShipTypeOwnerCombox(List<Item> shipTypeList, List<Company> shipOwnerList) {
		shipTypeContainer.removeAllItems();
		shipTypeContainer.addAll(shipTypeList);

		shipOwnerContainer.removeAllItems();
		shipOwnerContainer.addAll(shipOwnerList);
	}

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
	}

	// 返回并刷新
	public void back() {
		UI.getCurrent().getNavigator().navigateTo(ShipManageView.SHIP_MANAGE_VIEW);
		ShipManageView shipManageView = (ShipManageView) UI.getCurrent().getNavigator().getCurrentView();
		shipManageView.refresh();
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
		return StringConstants.Ship_details;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.SHIP;
	}

	@Override
	public String getViewName() {
		return EDITSHIP_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ShipManageView.SHIP_MANAGE_VIEW;
	}

	@Override
	public void setClassSocietyList(List<Item> classSocietyList) {
		classSocietyContainer.removeAllItems();
		classSocietyContainer.addAll(classSocietyList);

	}
}
