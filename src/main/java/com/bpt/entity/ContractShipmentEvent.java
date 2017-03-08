package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.Date;
import java.util.Set;
import java.sql.Timestamp;

/**
 * The persistent class for the contract_shipment_event database table.
 * 
 */
@Entity
@Table(name = "contract_shipment_event")
@NamedQuery(name = "ContractShipmentEvent.findAll", query = "SELECT c FROM ContractShipmentEvent c")
public class ContractShipmentEvent implements Serializable {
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

	@Temporal(TemporalType.DATE)
	@Column(name = "event_time")
	private Date eventTime;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "updated_by")
	private User updatedBy;

	@Column(name = "updated_time")
	private Timestamp updatedTime;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contract_id")
	private Contract contract;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contractresource_id")
	private Contractresource contractresource;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "vessel_id")
	private Ship vessel;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "location_id")
	private Place location;

	@Column(name = "paramenter_update")
	private Integer paramenterUpdateNeed;

	@Column(name = "demurrage_rate")
	private Double demurrageRate;

	@Column(name = "insured_amount")
	private Double insuredAmount;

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

	
	/**
	 * 附件
	 */
	@OneToMany(mappedBy = "contractShipmentEvent", fetch = FetchType.EAGER)
	private Set<ContractEventFile> contractEventFileList;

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

	public Timestamp getUpdatedTime() {
		return this.updatedTime;
	}

	public void setUpdatedTime(Timestamp updatedTime) {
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

	public void setContractresource(Contractresource contractresource) {
		this.contractresource = contractresource;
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
	
	

	public Double getDemurrageRate() {
		return demurrageRate;
	}

	public void setDemurrageRate(Double demurrageRate) {
		this.demurrageRate = demurrageRate;
	}

	public Double getInsuredAmount() {
		return insuredAmount;
	}

	public void setInsuredAmount(Double insuredAmount) {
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
}