package com.bpt.entity.history;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.ContractShipmentEvent;

/**
 * The persistent class for the contract_shipment_event database table.
 * 
 */
@Entity
@Table(name = "contract_shipment_event_history")
public class ContractShipmentEventHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private String detail;

	@Column(name = "event_name")
	private String eventName;

	@Column(name = "event_id")
	private Integer eventId;

	@Temporal(TemporalType.DATE)
	@Column(name = "event_time")
	private Date eventTime;

	@Column(name = "updated_by")
	private Integer updatedBy;

	@Column(name = "updated_time")
	private Timestamp updatedTime;

	@Column(name = "contract_id")
	private Integer contractId;

	@Column(name = "contractresource_id")
	private Integer contractresourceId;

	@Column(name = "vessel_id")
	private Integer vesselId;

	@Column(name = "location_id")
	private Integer locationId;

	@Column(name = "paramenter_update")
	private Integer paramenterUpdateNeed;

	@Column(name = "demurrage_rate")
	private BigDecimal demurrageRate;

	@Column(name = "insured_amount")
	private BigDecimal insuredAmount;

	@Column(name = "insurance_cover_id")
	private Integer insuranceCoverId;

	@Column(name = "upon_obl")
	private String uponObl;

	@Column(name = "anget_nominator")
	private Integer angetNominatorId;

	@Column(name = "disport_agent")
	private Integer disportAgentId;

	@Column(name = "port_of_loading")
	private Integer loadingPortId;

	@Column(name = "port_of_unloading")
	private Integer unloadingPortId;

	@Column(name = "subevent_type")
	private Integer subeventTypeId;

	@Column(name = "contract_shipment_event_id")
	private Integer contractShipmentEventId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	@Column(name = "dhl")
	private String dhl;

	@Column(name = "confirm_lc_bank_id")
	private Integer confirmLcBankId;

	@Column(name = "out_database_id")
	private Integer databaseId;

	@Column(name = "out_database_name")
	private String databaseName;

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

	public Integer getConfirmLcBankId() {
		return confirmLcBankId;
	}

	public void setConfirmLcBankId(Integer confirmLcBankId) {
		this.confirmLcBankId = confirmLcBankId;
	}

	public ContractShipmentEventHistory() {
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

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getEventName() {
		return eventName;
	}

	public void setEventName(String eventName) {
		this.eventName = eventName;
	}

	public Integer getEventId() {
		return eventId;
	}

	public void setEventId(Integer eventId) {
		this.eventId = eventId;
	}

	public Integer getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(Integer updatedBy) {
		this.updatedBy = updatedBy;
	}

	public Timestamp getUpdatedTime() {
		return updatedTime;
	}

	public void setUpdatedTime(Timestamp updatedTime) {
		this.updatedTime = updatedTime;
	}

	public Integer getContractId() {
		return contractId;
	}

	public void setContractId(Integer contractId) {
		this.contractId = contractId;
	}

	public Integer getContractresourceId() {
		return contractresourceId;
	}

	public void setContractresourceId(Integer contractresourceId) {
		this.contractresourceId = contractresourceId;
	}

	public Integer getVesselId() {
		return vesselId;
	}

	public void setVesselId(Integer vesselId) {
		this.vesselId = vesselId;
	}

	public Integer getLocationId() {
		return locationId;
	}

	public void setLocationId(Integer locationId) {
		this.locationId = locationId;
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

	public Integer getInsuranceCoverId() {
		return insuranceCoverId;
	}

	public void setInsuranceCoverId(Integer insuranceCoverId) {
		this.insuranceCoverId = insuranceCoverId;
	}

	public String getUponObl() {
		return uponObl;
	}

	public void setUponObl(String uponObl) {
		this.uponObl = uponObl;
	}

	public Integer getAngetNominatorId() {
		return angetNominatorId;
	}

	public void setAngetNominatorId(Integer angetNominatorId) {
		this.angetNominatorId = angetNominatorId;
	}

	public Integer getDisportAgentId() {
		return disportAgentId;
	}

	public void setDisportAgentId(Integer disportAgentId) {
		this.disportAgentId = disportAgentId;
	}

	public Integer getLoadingPortId() {
		return loadingPortId;
	}

	public void setLoadingPortId(Integer loadingPortId) {
		this.loadingPortId = loadingPortId;
	}

	public Integer getUnloadingPortId() {
		return unloadingPortId;
	}

	public void setUnloadingPortId(Integer unloadingPortId) {
		this.unloadingPortId = unloadingPortId;
	}

	public Integer getSubeventTypeId() {
		return subeventTypeId;
	}

	public void setSubeventTypeId(Integer subeventTypeId) {
		this.subeventTypeId = subeventTypeId;
	}

	public Integer getContractShipmentEventId() {
		return contractShipmentEventId;
	}

	public void setContractShipmentEventId(Integer contractShipmentEventId) {
		this.contractShipmentEventId = contractShipmentEventId;
	}

	public Integer getVersion() {
		return version;
	}

	public Integer getUpdateUserId() {
		return updateUserId;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public Integer getOperationType() {
		return operationType;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public void setUpdateUserId(Integer updateUserId) {
		this.updateUserId = updateUserId;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public void setOperationType(Integer operationType) {
		this.operationType = operationType;
	}

	public String getDhl() {
		return dhl;
	}

	public void setDhl(String dhl) {
		this.dhl = dhl;
	}

	@Override
	public void paste(Object obj) {
		ContractShipmentEvent contractShipmentEvent = (ContractShipmentEvent) obj;
		this.contractShipmentEventId = contractShipmentEvent.getId();
		if (contractShipmentEvent.getAngetNominator() != null) {
			this.angetNominatorId = contractShipmentEvent.getAngetNominator().getId();
		} else {
			this.angetNominatorId = null;
		}
		if (contractShipmentEvent.getContract() != null) {
			this.contractId = contractShipmentEvent.getContract().getId();
		} else {
			this.contractId = null;
		}
		if (contractShipmentEvent.getContractresource() != null) {
			this.contractresourceId = contractShipmentEvent.getContractresource().getId();
		} else {
			this.contractresourceId = null;
		}
		this.demurrageRate = contractShipmentEvent.getDemurrageRate();
		this.detail = contractShipmentEvent.getDetail();
		if (contractShipmentEvent.getDisportAgent() != null) {
			this.disportAgentId = contractShipmentEvent.getDisportAgent().getId();
		} else {
			this.disportAgentId = null;
		}
		if (contractShipmentEvent.getEventId() != null) {
			this.eventId = contractShipmentEvent.getEventId().getId();
		} else {
			this.eventId = null;
		}
		this.eventName = contractShipmentEvent.getEventName();
		this.eventTime = contractShipmentEvent.getEventTime();
		if (contractShipmentEvent.getInsuranceCover() != null) {
			this.insuranceCoverId = contractShipmentEvent.getInsuranceCover().getId();
		} else {
			this.insuranceCoverId = null;
		}
		this.insuredAmount = contractShipmentEvent.getInsuredAmount();
		if (contractShipmentEvent.getLoadingPort() != null) {
			this.loadingPortId = contractShipmentEvent.getLoadingPort().getId();
		} else {
			this.loadingPortId = null;
		}
		if (contractShipmentEvent.getLocation() != null) {
			this.locationId = contractShipmentEvent.getLocation().getId();
		} else {
			this.locationId = null;
		}
		this.paramenterUpdateNeed = contractShipmentEvent.getParamenterUpdateNeed();
		if (contractShipmentEvent.getSubeventType() != null) {
			this.subeventTypeId = contractShipmentEvent.getSubeventType().getId();
		} else {
			this.subeventTypeId = null;
		}
		if (contractShipmentEvent.getUpdatedBy() != null) {
			this.updatedBy = contractShipmentEvent.getUpdatedBy().getId();
		} else {
			this.updatedBy = null;
		}
		this.updatedTime = contractShipmentEvent.getUpdatedTime();
		if (contractShipmentEvent.getUnloadingPort() != null) {
			this.unloadingPortId = contractShipmentEvent.getUnloadingPort().getId();
		} else {
			this.unloadingPortId = null;
		}
		this.uponObl = contractShipmentEvent.getUponObl();
		if (contractShipmentEvent.getVessel() != null) {
			this.vesselId = contractShipmentEvent.getVessel().getId();
		} else {
			this.vesselId = null;
		}

		this.dhl = contractShipmentEvent.getDhl();

		if (contractShipmentEvent.getConfirmLcBank() == null)
			this.confirmLcBankId = null;
		else
			this.confirmLcBankId = contractShipmentEvent.getConfirmLcBank().getId();

		this.databaseId = contractShipmentEvent.getDatabaseId();
		this.databaseName = contractShipmentEvent.getDatabaseName();
	}

}