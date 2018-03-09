package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.Ship;

/**
 * The persistent class for the ship database table.
 * 
 */
@Entity
@Table(name = "ship_history")
public class ShipHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private String imo;

	private String mmsi;

	private String name;

	@Column(name = "owner_id")
	private Integer ownerId;

	@Column(name = "ship_type_id")
	private Integer shipTypeId;

	private String parameters;

	private Integer dwt;

	@Column(name = "keel_height")
	private BigDecimal keelHeight;

	@Column(name = "previous_name")
	private String previousName;

	@Column(name = "date_of_build")
	private Date buildDate;

	private String flag;

	@Column(name = "class_society_id")
	private Integer classSocietyId;

	private BigDecimal draught;

	private BigDecimal loa;

	private BigDecimal beam;

	@Column(name = "moulded_depth")
	private BigDecimal mouldedDepth;

	@Column(name = "keel_to_hatch_coaming_distance")
	private BigDecimal keelToHatchCoamingDistance;

	private BigDecimal tpc;

	private BigDecimal grt;

	private BigDecimal nrt;

	@Column(name = "wlthc_normal")
	private BigDecimal wlthcNormal;

	@Column(name = "wlthc_fully")
	private BigDecimal wlthcFully;

	private Boolean strengthened;

	@Column(name = "equipped_with_centreline_compass")
	private Boolean equippedWithCentrelineCompass;

	@Column(name = "last_drydock_date")
	private Date lastDrydockDate;

	@Column(name = "p_i_club")
	private String piClub;

	@Column(name = "hull_machinery_value")
	private BigDecimal hullMachineryValue;

	@Column(name = "insurers_detail")
	private String insurersDetail;

	@Column(name = "ship_id")
	private Integer shipId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public ShipHistory() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getImo() {
		return this.imo;
	}

	public void setImo(String imo) {
		this.imo = imo;
	}

	public String getMmsi() {
		return this.mmsi;
	}

	public void setMmsi(String mmsi) {
		this.mmsi = mmsi;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getOwnerId() {
		return this.ownerId;
	}

	public void setOwnerId(Integer ownerId) {
		this.ownerId = ownerId;
	}

	public Integer getShipTypeId() {
		return this.shipTypeId;
	}

	public void setShipTypeId(Integer shipTypeId) {
		this.shipTypeId = shipTypeId;
	}

	public String getParameters() {
		return parameters;
	}

	public void setParameters(String parameters) {
		this.parameters = parameters;
	}

	public Integer getDwt() {
		return dwt;
	}

	public void setDwt(Integer dwt) {
		this.dwt = dwt;
	}

	public BigDecimal getKeelHeight() {
		return keelHeight;
	}

	public void setKeelHeight(BigDecimal keelHeight) {
		this.keelHeight = keelHeight;
	}

	public String getPreviousName() {
		return previousName;
	}

	public void setPreviousName(String previousName) {
		this.previousName = previousName;
	}

	public Date getBuildDate() {
		return buildDate;
	}

	public void setBuildDate(Date buildDate) {
		this.buildDate = buildDate;
	}

	public String getFlag() {
		return flag;
	}

	public void setFlag(String flag) {
		this.flag = flag;
	}

	public BigDecimal getDraught() {
		return draught;
	}

	public void setDraught(BigDecimal draught) {
		this.draught = draught;
	}

	public BigDecimal getLoa() {
		return loa;
	}

	public void setLoa(BigDecimal loa) {
		this.loa = loa;
	}

	public BigDecimal getBeam() {
		return beam;
	}

	public void setBeam(BigDecimal beam) {
		this.beam = beam;
	}

	public BigDecimal getMouldedDepth() {
		return mouldedDepth;
	}

	public void setMouldedDepth(BigDecimal mouldedDepth) {
		this.mouldedDepth = mouldedDepth;
	}

	public BigDecimal getKeelToHatchCoamingDistance() {
		return keelToHatchCoamingDistance;
	}

	public void setKeelToHatchCoamingDistance(BigDecimal keelToHatchCoamingDistance) {
		this.keelToHatchCoamingDistance = keelToHatchCoamingDistance;
	}

	public BigDecimal getTpc() {
		return tpc;
	}

	public void setTpc(BigDecimal tpc) {
		this.tpc = tpc;
	}

	public BigDecimal getGrt() {
		return grt;
	}

	public void setGrt(BigDecimal grt) {
		this.grt = grt;
	}

	public BigDecimal getNrt() {
		return nrt;
	}

	public void setNrt(BigDecimal nrt) {
		this.nrt = nrt;
	}

	public BigDecimal getWlthcNormal() {
		return wlthcNormal;
	}

	public void setWlthcNormal(BigDecimal wlthcNormal) {
		this.wlthcNormal = wlthcNormal;
	}

	public BigDecimal getWlthcFully() {
		return wlthcFully;
	}

	public void setWlthcFully(BigDecimal wlthcFully) {
		this.wlthcFully = wlthcFully;
	}

	public Boolean getStrengthened() {
		return strengthened;
	}

	public void setStrengthened(Boolean strengthened) {
		this.strengthened = strengthened;
	}

	public Boolean getEquippedWithCentrelineCompass() {
		return equippedWithCentrelineCompass;
	}

	public void setEquippedWithCentrelineCompass(Boolean equippedWithCentrelineCompass) {
		this.equippedWithCentrelineCompass = equippedWithCentrelineCompass;
	}

	public Date getLastDrydockDate() {
		return lastDrydockDate;
	}

	public void setLastDrydockDate(Date lastDrydockDate) {
		this.lastDrydockDate = lastDrydockDate;
	}

	public String getPiClub() {
		return piClub;
	}

	public void setPiClub(String piClub) {
		this.piClub = piClub;
	}

	public BigDecimal getHullMachineryValue() {
		return hullMachineryValue;
	}

	public void setHullMachineryValue(BigDecimal hullMachineryValue) {
		this.hullMachineryValue = hullMachineryValue;
	}

	public String getInsurersDetail() {
		return insurersDetail;
	}

	public void setInsurersDetail(String insurersDetail) {
		this.insurersDetail = insurersDetail;
	}

	public Integer getClassSocietyId() {
		return classSocietyId;
	}

	public void setClassSocietyId(Integer classSocietyId) {
		this.classSocietyId = classSocietyId;
	}

	public Integer getShipId() {
		return shipId;
	}

	public void setShipId(Integer shipId) {
		this.shipId = shipId;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Integer getUpdateUserId() {
		return updateUserId;
	}

	public void setUpdateUserId(Integer updateUserId) {
		this.updateUserId = updateUserId;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public Integer getOperationType() {
		return operationType;
	}

	public void setOperationType(Integer operationType) {
		this.operationType = operationType;
	}

	@Override
	public void paste(Object obj) {
		Ship ship = (Ship) obj;
		this.imo = ship.getImo();
		this.mmsi = ship.getMmsi();
		this.name = ship.getName();
		this.ownerId = ship.getOwnerId();
		this.shipTypeId = ship.getShipTypeId();
		this.parameters = ship.getParameters();
		this.dwt = ship.getDwt();
		this.keelHeight = ship.getKeelHeight();
		this.previousName = ship.getPreviousName();
		this.buildDate = ship.getBuildDate();
		this.flag = ship.getFlag();
		if (ship.getClassSocietyId() != null) {
			this.classSocietyId = ship.getClassSocietyId().getId();
		}
		this.draught = ship.getDraught();
		this.loa = ship.getLoa();
		this.beam = ship.getBeam();
		this.mouldedDepth = ship.getMouldedDepth();
		this.keelToHatchCoamingDistance = ship.getKeelToHatchCoamingDistance();
		this.tpc = ship.getTpc();
		this.grt = ship.getGrt();
		this.nrt = ship.getNrt();
		this.wlthcNormal = ship.getWlthcNormal();
		this.wlthcFully = ship.getWlthcFully();
		this.strengthened = ship.getStrengthened();
		this.equippedWithCentrelineCompass = ship.getEquippedWithCentrelineCompass();
		this.lastDrydockDate = ship.getLastDrydockDate();
		this.piClub = ship.getPiClub();
		this.hullMachineryValue = ship.getHullMachineryValue();
		this.insurersDetail = ship.getInsurersDetail();
		this.shipId = ship.getId();
	}

}