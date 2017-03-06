package com.bpt.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;


/**
 * The persistent class for the ship database table.
 * 
 */
@Entity
@NamedQuery(name="Ship.findAll", query="SELECT s FROM Ship s")
public class Ship implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private String imo;

	private String mmsi;

	private String name;

	@Column(name="owner_id")
	private Integer ownerId;

	@Column(name="ship_type_id")
	private Integer shipTypeId;

	//bi-directional many-to-one association to ContractShipmentInfo
	@OneToMany(mappedBy="ship")
	private List<ContractShipmentInfo> contractShipmentInfos;
	
	private String parameters;
	
	private Integer dwt;
	
	@Column(name="keel_height")
	private Double keelHeight;
	
	@Column(name="previous_name")
	private String previousName;
	
	@Column(name="date_of_build")
	private Date buildDate;
	
	private String flag;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "class_society_id")
	private Item classSocietyId ;
	
	private Double draught;
	
	private Double loa;
	
	private Double beam;
	
	@Column(name="moulded_depth")
	private Double mouldedDepth;
	
	@Column(name="keel_to_hatch_coaming_distance")
	private Double keelToHatchCoamingDistance;
	
	private Double tpc;
	
	private Double grt;
	
	private Double nrt;
	
	@Column(name="wlthc_normal")
	private Double wlthcNormal;
	
	@Column(name="wlthc_fully")
	private Double wlthcFully;
	
	private Boolean strengthened;
	
	@Column(name="equipped_with_centreline_compass")
	private Boolean equippedWithCentrelineCompass;
	
	@Column(name="last_drydock_date")
	private  Date lastDrydockDate;
	
	@Column(name="p_i_club")
	private String piClub;
	
	@Column(name="hull_machinery_value")
	private Double hullMachineryValue;
	
	@Column(name="insurers_detail")
	private String insurersDetail; 
	
	public Ship() {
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

	public List<ContractShipmentInfo> getContractShipmentInfos() {
		return this.contractShipmentInfos;
	}

	public void setContractShipmentInfos(List<ContractShipmentInfo> contractShipmentInfos) {
		this.contractShipmentInfos = contractShipmentInfos;
	}

	public ContractShipmentInfo addContractShipmentInfo(ContractShipmentInfo contractShipmentInfo) {
		getContractShipmentInfos().add(contractShipmentInfo);
		contractShipmentInfo.setShip(this);

		return contractShipmentInfo;
	}

	public ContractShipmentInfo removeContractShipmentInfo(ContractShipmentInfo contractShipmentInfo) {
		getContractShipmentInfos().remove(contractShipmentInfo);
		contractShipmentInfo.setShip(null);

		return contractShipmentInfo;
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

	public Double getKeelHeight() {
		return keelHeight;
	}

	public void setKeelHeight(Double keelHeight) {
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

	public Item getClassSocietyId() {
		return classSocietyId;
	}

	public void setClassSocietyId(Item classSocietyId) {
		this.classSocietyId = classSocietyId;
	}

	public Double getDraught() {
		return draught;
	}

	public void setDraught(Double draught) {
		this.draught = draught;
	}

	public Double getLoa() {
		return loa;
	}

	public void setLoa(Double loa) {
		this.loa = loa;
	}

	public Double getBeam() {
		return beam;
	}

	public void setBeam(Double beam) {
		this.beam = beam;
	}

	public Double getMouldedDepth() {
		return mouldedDepth;
	}

	public void setMouldedDepth(Double mouldedDepth) {
		this.mouldedDepth = mouldedDepth;
	}

	public Double getKeelToHatchCoamingDistance() {
		return keelToHatchCoamingDistance;
	}

	public void setKeelToHatchCoamingDistance(Double keelToHatchCoamingDistance) {
		this.keelToHatchCoamingDistance = keelToHatchCoamingDistance;
	}

	public Double getTpc() {
		return tpc;
	}

	public void setTpc(Double tpc) {
		this.tpc = tpc;
	}

	public Double getGrt() {
		return grt;
	}

	public void setGrt(Double grt) {
		this.grt = grt;
	}

	public Double getNrt() {
		return nrt;
	}

	public void setNrt(Double nrt) {
		this.nrt = nrt;
	}

	public Double getWlthcNormal() {
		return wlthcNormal;
	}

	public void setWlthcNormal(Double wlthcNormal) {
		this.wlthcNormal = wlthcNormal;
	}

	public Double getWlthcFully() {
		return wlthcFully;
	}

	public void setWlthcFully(Double wlthcFully) {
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

	public Double getHullMachineryValue() {
		return hullMachineryValue;
	}

	public void setHullMachineryValue(Double hullMachineryValue) {
		this.hullMachineryValue = hullMachineryValue;
	}

	public String getInsurersDetail() {
		return insurersDetail;
	}

	public void setInsurersDetail(String insurersDetail) {
		this.insurersDetail = insurersDetail;
	}

	@Override
	public int hashCode() {
		final int prime = 33;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Ship other = (Ship) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}
}