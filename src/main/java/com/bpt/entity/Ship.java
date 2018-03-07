package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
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

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

/**
 * The persistent class for the ship database table.
 *
 */
@Entity
@NamedQuery(name = "Ship.findAll", query = "SELECT s FROM Ship s")
public class Ship implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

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

	// bi-directional many-to-one association to ContractShipmentInfo
	@OneToMany(mappedBy = "ship")
	private List<ContractShipmentInfo> contractShipmentInfos;

	private String parameters;

	private Integer dwt;

	@Column(name = "keel_height")
	private BigDecimal keelHeight;

	@Column(name = "previous_name")
	private String previousName;

	@Column(name = "date_of_build")
	private Date buildDate;

	private String flag;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "class_society_id")
	private Item classSocietyId;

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

	public Item getClassSocietyId() {
		return classSocietyId;
	}

	public void setClassSocietyId(Item classSocietyId) {
		this.classSocietyId = classSocietyId;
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

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Ship other = (Ship) obj;
		if (beam == null) {
			if (other.beam != null)
				return false;
		} else if (!beam.equals(other.beam))
			return false;
		if (buildDate == null) {
			if (other.buildDate != null)
				return false;
		} else if (!buildDate.equals(other.buildDate))
			return false;
		if (classSocietyId == null) {
			if (other.classSocietyId != null)
				return false;
		} else if (!classSocietyId.equals(other.classSocietyId))
			return false;
		if (contractShipmentInfos == null) {
			if (other.contractShipmentInfos != null)
				return false;
		} else if (!contractShipmentInfos.equals(other.contractShipmentInfos))
			return false;
		if (draught == null) {
			if (other.draught != null)
				return false;
		} else if (!draught.equals(other.draught))
			return false;
		if (dwt == null) {
			if (other.dwt != null)
				return false;
		} else if (!dwt.equals(other.dwt))
			return false;
		if (equippedWithCentrelineCompass == null) {
			if (other.equippedWithCentrelineCompass != null)
				return false;
		} else if (!equippedWithCentrelineCompass.equals(other.equippedWithCentrelineCompass))
			return false;
		if (flag == null) {
			if (other.flag != null)
				return false;
		} else if (!flag.equals(other.flag))
			return false;
		if (grt == null) {
			if (other.grt != null)
				return false;
		} else if (!grt.equals(other.grt))
			return false;
		if (hullMachineryValue == null) {
			if (other.hullMachineryValue != null)
				return false;
		} else if (!hullMachineryValue.equals(other.hullMachineryValue))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (imo == null) {
			if (other.imo != null)
				return false;
		} else if (!imo.equals(other.imo))
			return false;
		if (insurersDetail == null) {
			if (other.insurersDetail != null)
				return false;
		} else if (!insurersDetail.equals(other.insurersDetail))
			return false;
		if (keelHeight == null) {
			if (other.keelHeight != null)
				return false;
		} else if (!keelHeight.equals(other.keelHeight))
			return false;
		if (keelToHatchCoamingDistance == null) {
			if (other.keelToHatchCoamingDistance != null)
				return false;
		} else if (!keelToHatchCoamingDistance.equals(other.keelToHatchCoamingDistance))
			return false;
		if (lastDrydockDate == null) {
			if (other.lastDrydockDate != null)
				return false;
		} else if (!lastDrydockDate.equals(other.lastDrydockDate))
			return false;
		if (loa == null) {
			if (other.loa != null)
				return false;
		} else if (!loa.equals(other.loa))
			return false;
		if (mmsi == null) {
			if (other.mmsi != null)
				return false;
		} else if (!mmsi.equals(other.mmsi))
			return false;
		if (mouldedDepth == null) {
			if (other.mouldedDepth != null)
				return false;
		} else if (!mouldedDepth.equals(other.mouldedDepth))
			return false;
		if (name == null) {
			if (other.name != null)
				return false;
		} else if (!name.equals(other.name))
			return false;
		if (nrt == null) {
			if (other.nrt != null)
				return false;
		} else if (!nrt.equals(other.nrt))
			return false;
		if (ownerId == null) {
			if (other.ownerId != null)
				return false;
		} else if (!ownerId.equals(other.ownerId))
			return false;
		if (parameters == null) {
			if (other.parameters != null)
				return false;
		} else if (!parameters.equals(other.parameters))
			return false;
		if (piClub == null) {
			if (other.piClub != null)
				return false;
		} else if (!piClub.equals(other.piClub))
			return false;
		if (previousName == null) {
			if (other.previousName != null)
				return false;
		} else if (!previousName.equals(other.previousName))
			return false;
		if (shipTypeId == null) {
			if (other.shipTypeId != null)
				return false;
		} else if (!shipTypeId.equals(other.shipTypeId))
			return false;
		if (strengthened == null) {
			if (other.strengthened != null)
				return false;
		} else if (!strengthened.equals(other.strengthened))
			return false;
		if (tpc == null) {
			if (other.tpc != null)
				return false;
		} else if (!tpc.equals(other.tpc))
			return false;
		if (wlthcFully == null) {
			if (other.wlthcFully != null)
				return false;
		} else if (!wlthcFully.equals(other.wlthcFully))
			return false;
		if (wlthcNormal == null) {
			if (other.wlthcNormal != null)
				return false;
		} else if (!wlthcNormal.equals(other.wlthcNormal))
			return false;
		return true;
	}

}