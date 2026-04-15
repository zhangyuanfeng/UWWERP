package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import com.bpt.aop.history.BaseEntity;
import com.bpt.listener.ContractShipmentEventListener;

/**
 * The persistent class for the contract_shipment_event database table.
 *
 */
@Entity
@Table(name = "contract_shipment_event")
@EntityListeners({ ContractShipmentEventListener.class })
@NamedQuery(name = "ContractShipmentEvent.findAll", query = "SELECT c FROM ContractShipmentEvent c")
public class ContractShipmentEvent implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private String detail;

	@Column(name = "event_name")
	private String eventName;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "event_id")
	private Item eventId;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "event_time")
	private Date eventTime;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "updated_by")
	private User updatedBy;

	@Column(name = "updated_time")
	private Date updatedTime;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contract_id")
	private Contract contract;

	@Transient
	private Contractresource contractresource;

	@Column(name = "contractresource_id")
	private Integer contractresourceId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "vessel_id")
	private Ship vessel;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "broker_id")
	private Company broker;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "location_id")
	private Place location;

	@Column(name = "paramenter_update")
	private Integer paramenterUpdateNeed;

	@Column(name = "demurrage_rate")
	private BigDecimal demurrageRate;

	@Column(name = "discharge_rate")
	private BigDecimal dischargeRate;

	@Column(name = "insured_amount")
	private BigDecimal insuredAmount;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "insurance_cover_id")
	private Item insuranceCover;

	@Column(name = "upon_obl")
	private String uponObl;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "anget_nominator")
	private Company angetNominator;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "disport_agent")
	private Company disportAgent;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "port_of_loading")
	private Port loadingPort;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "port_of_unloading")
	private Port unloadingPort;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "subevent_type")
	private Item subeventType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "create_by")
	private User createBy;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "discharge_start")
	private Date dischargeStart;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "discharge_end")
	private Date dischargeEnd;

	/**
	 * 附件
	 */
	@OneToMany(mappedBy = "contractShipmentEvent", fetch = FetchType.EAGER)
	private Set<ContractEventFile> contractEventFileList;

	@Column(name = "dhl")
	private String dhl;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "confirm_lc_bank_id")
	private Company confirmLcBank;

	@Column(name = "out_database_id")
	private Integer databaseId;

	@Column(name = "out_database_name")
	private String databaseName;

	//bl_disport_mapping
	@Column(name = "bdm_id")
	private Integer bdmId;

	public Integer getBdmId() {
		return bdmId;
	}

	public void setBdmId(Integer bdmId) {
		this.bdmId = bdmId;
	}

	public Integer getDatabaseId() {
		return databaseId;
	}

	public void setDatabaseId(Integer databaseId) {
		this.databaseId = databaseId;
	}

	public String getDatabaseName() {
		return databaseName;
	}

	public void setDatabaseName(String databaseName) {
		this.databaseName = databaseName;
	}

	public Company getConfirmLcBank() {
		return confirmLcBank;
	}

	public void setConfirmLcBank(Company confirmLcBank) {
		this.confirmLcBank = confirmLcBank;
	}

	public Set<ContractEventFile> getContractEventFileList() {
		return contractEventFileList;
	}

	public void setContractEventFileList(Set<ContractEventFile> contractEventFileList) {
		this.contractEventFileList = contractEventFileList;
	}

	public ContractShipmentEvent() {
	}

	public String getDetail() {
		return this.detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	public Date getEventTime() {
		return this.eventTime;
	}

	public void setEventTime(Date eventTime) {
		this.eventTime = eventTime;
	}

	public User getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(User updatedBy) {
		this.updatedBy = updatedBy;
	}

	public Date getUpdatedTime() {
		return this.updatedTime;
	}

	public void setUpdatedTime(Date updatedTime) {
		this.updatedTime = updatedTime;
	}

	public String getEventName() {
		return eventName;
	}

	public void setEventName(String eventName) {
		this.eventName = eventName;
	}

	public Item getEventId() {
		return eventId;
	}

	public void setEventId(Item eventId) {
		this.eventId = eventId;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getId() {
		return this.id;
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public Contractresource getContractresource() {
		return contractresource;
	}

	
	
	public Company getBroker() {
		return broker;
	}

	public void setBroker(Company broker) {
		this.broker = broker;
	}

	public void setContractresource(Contractresource contractresource) {
		if (contractresource != null) {
			this.contractresource = contractresource;
			this.contractresourceId = contractresource.getId();
		} else {
			this.contractresource = null;
			this.contractresourceId = null;
		}
	}

	public Place getLocation() {
		return location;
	}

	public void setLocation(Place location) {
		this.location = location;
	}

	public Ship getVessel() {
		return vessel;
	}

	public void setVessel(Ship vessel) {
		this.vessel = vessel;
	}

	public Integer getParamenterUpdateNeed() {
		return paramenterUpdateNeed;
	}

	public void setParamenterUpdateNeed(Integer paramenterUpdateNeed) {
		this.paramenterUpdateNeed = paramenterUpdateNeed;
	}

	public BigDecimal getDemurrageRate() {
		return demurrageRate;
	}

	public void setDemurrageRate(BigDecimal demurrageRate) {
		this.demurrageRate = demurrageRate;
	}

	public BigDecimal getInsuredAmount() {
		return insuredAmount;
	}

	public void setInsuredAmount(BigDecimal insuredAmount) {
		this.insuredAmount = insuredAmount;
	}

	public Item getInsuranceCover() {
		return insuranceCover;
	}

	public void setInsuranceCover(Item insuranceCover) {
		this.insuranceCover = insuranceCover;
	}

	public String getUponObl() {
		return uponObl;
	}

	public void setUponObl(String uponObl) {
		this.uponObl = uponObl;
	}

	public Company getAngetNominator() {
		return angetNominator;
	}

	public void setAngetNominator(Company angetNominator) {
		this.angetNominator = angetNominator;
	}

	public Company getDisportAgent() {
		return disportAgent;
	}

	public void setDisportAgent(Company disportAgent) {
		this.disportAgent = disportAgent;
	}

	public Port getLoadingPort() {
		return loadingPort;
	}

	public void setLoadingPort(Port loadingPort) {
		this.loadingPort = loadingPort;
	}

	public Port getUnloadingPort() {
		return unloadingPort;
	}

	public void setUnloadingPort(Port unloadingPort) {
		this.unloadingPort = unloadingPort;
	}

	public Item getSubeventType() {
		return subeventType;
	}

	public void setSubeventType(Item subeventType) {
		this.subeventType = subeventType;
	}

	public User getCreateBy() {
		return createBy;
	}

	public void setCreateBy(User createBy) {
		this.createBy = createBy;
	}

	public Date getDischargeStart() {
		return dischargeStart;
	}

	public void setDischargeStart(Date dischargeStart) {
		this.dischargeStart = dischargeStart;
	}

	public Date getDischargeEnd() {
		return dischargeEnd;
	}

	public void setDischargeEnd(Date dischargeEnd) {
		this.dischargeEnd = dischargeEnd;
	}

	public BigDecimal getDischargeRate() {
		return dischargeRate;
	}

	public void setDischargeRate(BigDecimal dischargeRate) {
		this.dischargeRate = dischargeRate;
	}

	public Integer getContractresourceId() {
		return contractresourceId;
	}

	public void setContractresourceId(Integer contractresourceId) {
		this.contractresourceId = contractresourceId;
	}

	public String getDhl() {
		return dhl;
	}

	public void setDhl(String dhl) {
		this.dhl = dhl;
	}

	@Override
	public int hashCode() {
		final int prime = 35;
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
		ContractShipmentEvent other = (ContractShipmentEvent) obj;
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
		ContractShipmentEvent other = (ContractShipmentEvent) obj;
		if (angetNominator == null) {
			if (other.angetNominator != null)
				return false;
		} else if (!angetNominator.equals(other.angetNominator))
			return false;
		if (contract == null) {
			if (other.contract != null)
				return false;
		} else if (!contract.equals(other.contract))
			return false;
		if (contractEventFileList == null) {
			if (other.contractEventFileList != null)
				return false;
		} else if (!contractEventFileList.equals(other.contractEventFileList))
			return false;
		if (contractresourceId == null) {
			if (other.contractresourceId != null)
				return false;
		} else if (!contractresourceId.equals(other.contractresourceId))
			return false;
		if (demurrageRate == null) {
			if (other.demurrageRate != null)
				return false;
		} else if (!demurrageRate.equals(other.demurrageRate))
			return false;
		if (detail == null) {
			if (other.detail != null)
				return false;
		} else if (!detail.equals(other.detail))
			return false;
		if (disportAgent == null) {
			if (other.disportAgent != null)
				return false;
		} else if (!disportAgent.equals(other.disportAgent))
			return false;
		if (eventId == null) {
			if (other.eventId != null)
				return false;
		} else if (!eventId.equals(other.eventId))
			return false;
		if (eventName == null) {
			if (other.eventName != null)
				return false;
		} else if (!eventName.equals(other.eventName))
			return false;
		if (eventTime == null) {
			if (other.eventTime != null)
				return false;
		} else if (!eventTime.equals(other.eventTime))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (insuranceCover == null) {
			if (other.insuranceCover != null)
				return false;
		} else if (!insuranceCover.equals(other.insuranceCover))
			return false;
		if (insuredAmount == null) {
			if (other.insuredAmount != null)
				return false;
		} else if (!insuredAmount.equals(other.insuredAmount))
			return false;
		if (loadingPort == null) {
			if (other.loadingPort != null)
				return false;
		} else if (!loadingPort.equals(other.loadingPort))
			return false;
		if (location == null) {
			if (other.location != null)
				return false;
		} else if (!location.equals(other.location))
			return false;
		if (paramenterUpdateNeed == null) {
			if (other.paramenterUpdateNeed != null)
				return false;
		} else if (!paramenterUpdateNeed.equals(other.paramenterUpdateNeed))
			return false;
		if (subeventType == null) {
			if (other.subeventType != null)
				return false;
		} else if (!subeventType.equals(other.subeventType))
			return false;
		if (unloadingPort == null) {
			if (other.unloadingPort != null)
				return false;
		} else if (!unloadingPort.equals(other.unloadingPort))
			return false;
		if (updatedBy == null) {
			if (other.updatedBy != null)
				return false;
		} else if (!updatedBy.equals(other.updatedBy))
			return false;
		if (updatedTime == null) {
			if (other.updatedTime != null)
				return false;
		} else if (!updatedTime.equals(other.updatedTime))
			return false;
		if (uponObl == null) {
			if (other.uponObl != null)
				return false;
		} else if (!uponObl.equals(other.uponObl))
			return false;
		if (vessel == null) {
			if (other.vessel != null)
				return false;
		} else if (!vessel.equals(other.vessel))
			return false;
		if (dhl == null) {
			if (other.dhl != null)
				return false;
		} else if (!dhl.equals(other.dhl))
			return false;
		if (databaseId == null) {
			if (other.databaseId != null)
				return false;
		} else if (!databaseId.equals(other.databaseId))
			return false;
		if (databaseName == null) {
			if (other.databaseName != null)
				return false;
		} else if (!databaseName.equals(other.databaseName))
			return false;
		if (bdmId == null) {
			if (other.bdmId != null)
				return false;
		} else if (!bdmId.equals(other.bdmId))
			return false;
		return true;
	}

}