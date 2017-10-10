package com.bpt.ui.view.manage.ship.ship.create;

import java.math.BigDecimal;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreateShipWindowImpl extends Window implements CreateShipWindow {

	private CreateShipPresenter presenter;
	private BeanItemContainer<Item> shipTypeContainer;
	private ComboBox shipTypeComboBox;
	private BeanItemContainer<Company> shipOwnerContainer;
	private ComboBox shipOwnerComboBox;
	private TextField imo;
	private TextField mmsi;
	private TextField name;
	private Button submit;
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
	private ShipSubmitAfter shipSubmitAfter;
	@Autowired
	private ApplicationContext context;

	public CreateShipWindowImpl(ShipSubmitAfter shipSubmitAfter) {
		this.shipSubmitAfter = shipSubmitAfter;
		initUI();
		initEvent();
	}

	@PostConstruct
	private void initPresenter() {
		presenter = context.getBean(CreateShipPresenter.class, CreateShipWindowImpl.this);
		presenter.init();
	}

	private void initEvent() {
		name.addValueChangeListener(e -> {
			try {
				name.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				name.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		imo.addValueChangeListener(e -> {
			try {
				imo.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				imo.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		mmsi.addValueChangeListener(e -> {
			try {
				mmsi.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				mmsi.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		parameters.addValueChangeListener(e -> {
			try {
				parameters.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				parameters.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				dwt.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				keelHeight.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		previousName.addValueChangeListener(e -> {
			try {
				previousName.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				previousName.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		buildDate.addValueChangeListener(e -> {
			try {
				buildDate.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				buildDate.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		flag.addValueChangeListener(e -> {
			try {
				flag.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				flag.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				draught.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				loa.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				beam.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				mouldedDepth.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				keelToHatchCoamingDistance.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				tpc.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				grt.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				nrt.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				wlthcNormal.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				wlthcFully.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		piClub.addValueChangeListener(e -> {
			try {
				piClub.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				piClub.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				hullMachineryValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		insurersDetail.addValueChangeListener(e -> {
			try {
				insurersDetail.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				insurersDetail.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		submit.addClickListener(e -> {
			submit.setEnabled(false);
			if (shipOwnerComboBox.getValue() == null) {
				showError(StringConstants.SHIP_OWNER_CAN_NOT_BE_NULL);
				return;
			}

			if (shipTypeComboBox.getValue() == null) {
				showError(StringConstants.SHIP_TYPE_CAN_NOT_BE_NULL);
				return;
			}

			if (name.getValue().isEmpty()) {
				showError(StringConstants.SHIP_NAME_CANNOT_BE_NULL);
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
				ship.setKeelHeight(new BigDecimal(keelHeight.getValue()));

			ship.setPreviousName(previousName.getValue());
			ship.setBuildDate(buildDate.getValue());
			ship.setFlag(flag.getValue());
			ship.setClassSocietyId((Item) classSocietyIdBox.getValue());

			if ((draught.getValue() != null) && (!draught.getValue().equals("")))
				ship.setDraught(new BigDecimal(draught.getValue()));

			if ((loa.getValue() != null) && (!loa.getValue().equals("")))
				ship.setLoa(new BigDecimal(loa.getValue()));

			if ((beam.getValue() != null) && (!beam.getValue().equals("")))
				ship.setBeam(new BigDecimal(beam.getValue()));

			if ((mouldedDepth.getValue() != null) && (!mouldedDepth.getValue().equals("")))
				ship.setMouldedDepth(new BigDecimal(mouldedDepth.getValue()));

			if ((keelToHatchCoamingDistance.getValue() != null) && (!keelToHatchCoamingDistance.getValue().equals("")))
				ship.setKeelToHatchCoamingDistance(new BigDecimal(keelToHatchCoamingDistance.getValue()));

			if ((tpc.getValue() != null) && (!tpc.getValue().equals("")))
				ship.setTpc(new BigDecimal(tpc.getValue()));

			if ((grt.getValue() != null) && (!grt.getValue().equals("")))
				ship.setGrt(new BigDecimal(grt.getValue()));

			if ((nrt.getValue() != null) && (!nrt.getValue().equals("")))
				ship.setNrt(new BigDecimal(nrt.getValue()));

			if ((wlthcNormal.getValue() != null) && (!wlthcNormal.getValue().equals("")))
				ship.setWlthcNormal(new BigDecimal(wlthcNormal.getValue()));

			if ((wlthcFully.getValue() != null) && (!wlthcFully.getValue().equals("")))
				ship.setWlthcFully(new BigDecimal(wlthcFully.getValue()));

			ship.setStrengthened(strengthenedCheck.getValue());

			ship.setEquippedWithCentrelineCompass(equippedWithCentrelineCompassCheck.getValue());

			ship.setLastDrydockDate(lastDrydockDate.getValue());

			ship.setPiClub(piClub.getValue());

			if ((hullMachineryValue.getValue() != null) && (!hullMachineryValue.getValue().equals("")))
				ship.setHullMachineryValue(new BigDecimal(hullMachineryValue.getValue()));

			ship.setInsurersDetail(insurersDetail.getValue());

			presenter.submit();

		});

	}

	private void initUI() {

		setCaption("Add Ship");
		center();
		setModal(true);
		setWidth("1050px");

		// panel上放垂直布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		// 信息表格放在垂直布局中
		GridLayout grid = new GridLayout(4, 8);
		grid.addStyleName("erp-form");
		grid.setSpacing(true);
		grid.setWidth("100%");
		mainLayout.addComponent(grid);

		// 各个字段信息都放在表格中
		// Ship Owner布局
		VerticalLayout shipOwnerLayout = new VerticalLayout();
		grid.addComponent(shipOwnerLayout, 0, 0);

		Label shipOwnerLabel = new Label(StringConstants.SHIP_OWNER);
		shipOwnerLayout.addComponent(shipOwnerLabel);
		shipOwnerComboBox = new ComboBox();
		shipOwnerComboBox.setRequired(true);
		shipOwnerComboBox.setRequiredError(StringConstants.SHIP_OWNER_CAN_NOT_BE_NULL);
		shipOwnerContainer = new BeanItemContainer<Company>(Company.class);
		shipOwnerComboBox.setContainerDataSource(shipOwnerContainer);
		shipOwnerComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		shipOwnerComboBox.setItemCaptionPropertyId("companyName");
		shipOwnerLayout.addComponent(shipOwnerComboBox);

		// Ship Type布局
		VerticalLayout shipTypeLayout = new VerticalLayout();
		grid.addComponent(shipTypeLayout, 0, 1);

		Label shipTypeLabel = new Label(StringConstants.SHIP_TYPE);
		shipTypeLayout.addComponent(shipTypeLabel);
		shipTypeComboBox = new ComboBox();
		shipTypeComboBox.setRequired(true);
		shipTypeComboBox.setRequiredError(StringConstants.SHIP_TYPE_CAN_NOT_BE_NULL);
		shipTypeContainer = new BeanItemContainer<Item>(Item.class);
		shipTypeComboBox.setContainerDataSource(shipTypeContainer);
		shipTypeComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		shipTypeComboBox.setItemCaptionPropertyId("name");
		shipTypeLayout.addComponent(shipTypeComboBox);

		// Ship IMO布局
		VerticalLayout imoLayout = new VerticalLayout();
		grid.addComponent(imoLayout, 0, 2);

		Label imoLabel = new Label(StringConstants.SHIP_IMO);
		imoLayout.addComponent(imoLabel);
		imo = new TextField();
		imo.addValidator(new StringLengthValidator("The Ship IMO must be 0-50 characters.", 0, 50, true));
		imoLayout.addComponent(imo);

		// Ship MMSI布局
		VerticalLayout mmsiLayout = new VerticalLayout();
		grid.addComponent(mmsiLayout, 0, 3);

		Label mmsiLabel = new Label(StringConstants.SHIP_MMSI);
		mmsiLayout.addComponent(mmsiLabel);
		mmsi = new TextField();
		mmsi.addValidator(new StringLengthValidator("The Ship MMSI must be 0-50 characters.", 0, 50, true));
		mmsiLayout.addComponent(mmsi);

		// Ship Name布局
		VerticalLayout nameLayout = new VerticalLayout();
		grid.addComponent(nameLayout, 0, 4);

		Label nameLabel = new Label(StringConstants.SHIP_NAME);
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.setRequired(true);
		name.setRequiredError(StringConstants.SHIP_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Ship Name must be 1-255 characters.", 1, 255, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);

		// parameters布局
		VerticalLayout parametersLayout = new VerticalLayout();
		grid.addComponent(parametersLayout, 0, 5);

		Label parametersLabel = new Label(StringConstants.PARAMETERS);
		parametersLayout.addComponent(parametersLabel);
		parameters = new TextField();
		parameters.addValidator(new StringLengthValidator("The Parameters must be 0-50 characters.", 0, 50, true));
		parametersLayout.addComponent(parameters);

		// dwt布局
		VerticalLayout dwtLayout = new VerticalLayout();
		grid.addComponent(dwtLayout, 0, 6);

		Label dwtLabel = new Label(StringConstants.DWT);
		dwtLayout.addComponent(dwtLabel);
		dwt = new TextField();
		dwt.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Dwt is a BigDecimal and has 1-3 decimal places."));
		dwtLayout.addComponent(dwt);

		// keel height布局
		VerticalLayout keelHeightLayout = new VerticalLayout();
		grid.addComponent(keelHeightLayout, 1, 0);

		Label keelHeightLabel = new Label(StringConstants.KEEL_HEIGHT);
		keelHeightLayout.addComponent(keelHeightLabel);
		keelHeight = new TextField();
		keelHeight.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Keel Height is a BigDecimal and has 1-3 decimal places."));
		keelHeightLayout.addComponent(keelHeight);

		// previous name布局
		VerticalLayout previousNameLayout = new VerticalLayout();
		grid.addComponent(previousNameLayout, 1, 1);

		Label previousNameLabel = new Label(StringConstants.PREVIOUS_NAME);
		previousNameLayout.addComponent(previousNameLabel);
		previousName = new TextField();
		previousName.addValidator(new StringLengthValidator("The PreviousName must be 0-50 characters.", 0, 50, true));
		previousNameLayout.addComponent(previousName);

		// buildDate布局
		VerticalLayout buildDateLayout = new VerticalLayout();
		grid.addComponent(buildDateLayout, 1, 2);

		Label buildDateLabel = new Label(StringConstants.BUILD_DATE);
		buildDateLayout.addComponent(buildDateLabel);
		buildDate = new DateField();
		buildDateLayout.addComponent(buildDate);

		// flag布局
		VerticalLayout flagLayout = new VerticalLayout();
		grid.addComponent(flagLayout, 1, 3);

		Label flagLabel = new Label(StringConstants.FLAG);
		flagLayout.addComponent(flagLabel);
		flag = new TextField();
		flag.addValidator(new StringLengthValidator("The Flag must be 0-50 characters.", 0, 50, true));
		flagLayout.addComponent(flag);

		// classSocietyId布局
		VerticalLayout classSocietyIdLayout = new VerticalLayout();
		grid.addComponent(classSocietyIdLayout, 1, 4);

		Label classSocietyIdLabel = new Label(StringConstants.CLASS_SOCIETY_ID);
		classSocietyIdLayout.addComponent(classSocietyIdLabel);
		classSocietyIdBox = new ComboBox();
		classSocietyContainer = new BeanItemContainer<Item>(Item.class);
		classSocietyIdBox.setContainerDataSource(classSocietyContainer);
		classSocietyIdBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		classSocietyIdBox.setItemCaptionPropertyId("name");
		classSocietyIdLayout.addComponent(classSocietyIdBox);

		// draught布局
		VerticalLayout draughtLayout = new VerticalLayout();
		grid.addComponent(draughtLayout, 1, 5);

		Label draughtLabel = new Label(StringConstants.DRAUGHT);
		draughtLayout.addComponent(draughtLabel);
		draught = new TextField();
		draught.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Draught is a BigDecimal and has 1-3 decimal places."));
		draughtLayout.addComponent(draught);

		// loa布局
		VerticalLayout loaLayout = new VerticalLayout();
		grid.addComponent(loaLayout, 1, 6);

		Label loaLabel = new Label(StringConstants.LOA);
		loaLayout.addComponent(loaLabel);
		loa = new TextField();
		loa.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Loa is a BigDecimal and has 1-3 decimal places."));
		loaLayout.addComponent(loa);

		// beam布局
		VerticalLayout beamLayout = new VerticalLayout();
		grid.addComponent(beamLayout, 2, 0);

		Label beamLabel = new Label(StringConstants.BEAM);
		beamLayout.addComponent(beamLabel);
		beam = new TextField();
		beam.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Beam is a BigDecimal and has 1-3 decimal places."));
		beamLayout.addComponent(beam);

		// mouldedDepth布局
		VerticalLayout mouldedDepthLayout = new VerticalLayout();
		grid.addComponent(mouldedDepthLayout, 2, 1);

		Label mouldedDepthLabel = new Label(StringConstants.MOULDED_DEPTH);
		mouldedDepthLayout.addComponent(mouldedDepthLabel);
		mouldedDepth = new TextField();
		mouldedDepth.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Moulded Depth is a BigDecimal and has 1-3 decimal places."));
		mouldedDepthLayout.addComponent(mouldedDepth);

		// keelToHatchCoamingDistance布局
		VerticalLayout keelToHatchCoamingDistanceLayout = new VerticalLayout();
		grid.addComponent(keelToHatchCoamingDistanceLayout, 2, 2);

		Label keelToHatchCoamingDistanceLabel = new Label(StringConstants.KEEL_TO_HATCH_COAMING_DISTANCE);
		keelToHatchCoamingDistanceLayout.addComponent(keelToHatchCoamingDistanceLabel);
		keelToHatchCoamingDistance = new TextField();
		mouldedDepth.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Moulded Depth is a BigDecimal and has 1-3 decimal places."));
		keelToHatchCoamingDistanceLayout.addComponent(keelToHatchCoamingDistance);

		// tpc布局
		VerticalLayout tpcLayout = new VerticalLayout();
		grid.addComponent(tpcLayout, 2, 3);

		Label tpcLabel = new Label(StringConstants.TPC);
		tpcLayout.addComponent(tpcLabel);
		tpc = new TextField();
		tpc.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Tpc is a BigDecimal and has 1-3 decimal places."));
		tpcLayout.addComponent(tpc);

		// grt布局
		VerticalLayout grtLayout = new VerticalLayout();
		grid.addComponent(grtLayout, 2, 4);

		Label grtLabel = new Label(StringConstants.GRT);
		grtLayout.addComponent(grtLabel);
		grt = new TextField();
		grt.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Grt is a BigDecimal and has 1-3 decimal places."));
		grtLayout.addComponent(grt);

		// nrt布局
		VerticalLayout nrtLayout = new VerticalLayout();
		grid.addComponent(nrtLayout, 2, 5);

		Label nrtLabel = new Label(StringConstants.NRT);
		nrtLayout.addComponent(nrtLabel);
		nrt = new TextField();
		nrt.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Nrt is a BigDecimal and has 1-3 decimal places."));
		nrtLayout.addComponent(nrt);

		// wlthcNormal布局
		VerticalLayout wlthcNormalLayout = new VerticalLayout();
		grid.addComponent(wlthcNormalLayout, 2, 6);

		Label wlthcNormalLabel = new Label(StringConstants.WLTHC_NORMAL);
		wlthcNormalLayout.addComponent(wlthcNormalLabel);
		wlthcNormal = new TextField();
		wlthcNormal.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Wlthc Normal is a BigDecimal and has 1-3 decimal places."));
		wlthcNormalLayout.addComponent(wlthcNormal);

		// wlthcFully布局
		VerticalLayout wlthcFullyLayout = new VerticalLayout();
		grid.addComponent(wlthcFullyLayout, 3, 0);

		Label wlthcFullyLabel = new Label(StringConstants.WLTHC_FULLY);
		wlthcFullyLayout.addComponent(wlthcFullyLabel);
		wlthcFully = new TextField();
		wlthcFully.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Wlthc Fully is a BigDecimal and has 1-3 decimal places."));
		wlthcFullyLayout.addComponent(wlthcFully);

		// strengthened布局
		VerticalLayout strengthenedLayout = new VerticalLayout();
		grid.addComponent(strengthenedLayout, 3, 1);

		Label strengthenedLabel = new Label(StringConstants.STRENGTHENED);
		strengthenedLayout.addComponent(strengthenedLabel);
		strengthenedCheck = new CheckBox();
		strengthenedCheck.addStyleName("erp-checkbox");
		strengthenedLayout.addComponent(strengthenedCheck);

		// equippedWithCentrelineCompass布局
		VerticalLayout equippedWithCentrelineCompassLayout = new VerticalLayout();
		grid.addComponent(equippedWithCentrelineCompassLayout, 3, 2);

		Label equippedWithCentrelineCompassLabel = new Label(StringConstants.EQUIPPED_WITH_CENTREL_LINR_COMPASS);
		equippedWithCentrelineCompassLayout.addComponent(equippedWithCentrelineCompassLabel);
		equippedWithCentrelineCompassCheck = new CheckBox();
		equippedWithCentrelineCompassCheck.addStyleName("erp-checkbox");
		equippedWithCentrelineCompassLayout.addComponent(equippedWithCentrelineCompassCheck);

		// lastDrydockDate布局
		VerticalLayout lastDrydockDateLayout = new VerticalLayout();
		grid.addComponent(lastDrydockDateLayout, 3, 3);

		Label lastDrydockDateLabel = new Label(StringConstants.LAST_DRYDOCK_DATE);
		lastDrydockDateLayout.addComponent(lastDrydockDateLabel);
		lastDrydockDate = new DateField();
		lastDrydockDateLayout.addComponent(lastDrydockDate);

		// piClub布局
		VerticalLayout piClubLayout = new VerticalLayout();
		grid.addComponent(piClubLayout, 3, 4);

		Label piClubLabel = new Label(StringConstants.PICLUB);
		piClubLayout.addComponent(piClubLabel);
		piClub = new TextField();
		piClub.addValidator(new StringLengthValidator("The PiClub must be 0-50 characters.", 0, 50, true));
		piClubLayout.addComponent(piClub);

		// hullMachineryValue布局
		VerticalLayout hullMachineryValuelayout = new VerticalLayout();
		grid.addComponent(hullMachineryValuelayout, 3, 5);

		Label hullMachineryValueLabel = new Label(StringConstants.HULL_MACHINERY_VALUE);
		hullMachineryValuelayout.addComponent(hullMachineryValueLabel);
		hullMachineryValue = new TextField();
		hullMachineryValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Hull Machinery Value is a BigDecimal and has 1-3 decimal places."));
		hullMachineryValuelayout.addComponent(hullMachineryValue);

		// insurersDetail布局
		VerticalLayout insurersDetailLayout = new VerticalLayout();
		grid.addComponent(insurersDetailLayout, 3, 6);

		Label insurersDetailLabel = new Label(StringConstants.INSURERS_DETAIL);
		insurersDetailLayout.addComponent(insurersDetailLabel);
		insurersDetail = new TextField();
		insurersDetail
				.addValidator(new StringLengthValidator("The Insurers Detail must be 0-50 characters.", 0, 50, true));
		insurersDetailLayout.addComponent(insurersDetail);

		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

	}

	@Override
	public void setShipTypeOwnerList(List<Item> shipTypeList, List<Company> shipOwnerList) {
		shipTypeContainer.removeAllItems();
		shipTypeContainer.addAll(shipTypeList);

		shipOwnerContainer.removeAllItems();
		shipOwnerContainer.addAll(shipOwnerList);
	}

	@Override
	public void showError(String info) {
		NotificationUtil.error(info);
	}

	@Override
	public void setShip(Ship ship, Item type, Company owner) {
		if (owner != null)
			shipOwnerComboBox.setValue(owner);

		if (type != null)
			shipTypeComboBox.setValue(type);

		if (ship.getImo() != null)
			imo.setValue(ship.getImo());

		if (ship.getMmsi() != null)
			mmsi.setValue(ship.getMmsi());

		if (ship.getName() != null)
			name.setValue(ship.getName());
	}

	@Override
	public void submitAfter() {
		close();
		shipSubmitAfter.sumbit(presenter.getShip());
	}

	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}

	@Override
	public void setClassSocietyList(List<Item> classSocietyList) {
		classSocietyContainer.removeAllItems();
		classSocietyContainer.addAll(classSocietyList);

	}
}
