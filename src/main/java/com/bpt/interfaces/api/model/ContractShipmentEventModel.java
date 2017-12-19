package com.bpt.interfaces.api.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Place;
import com.bpt.entity.Port;
import com.bpt.entity.Ship;
import com.bpt.entity.User;

public class ContractShipmentEventModel {

	private String detail;

	private String eventName;

	private Integer eventId;

	private Date eventTime;

	private Integer updatedById;

	private Timestamp updatedTime;

	private Integer contractId;

	private Integer contractresourceId;

	private Integer vesselId;

	private Integer locationId;

	private Integer paramenterUpdateNeed;

	private BigDecimal demurrageRate;

	private BigDecimal dischargeRate;

	private BigDecimal insuredAmount;

	private Integer insuranceCoverId;

	private String uponObl;

	private Integer angetNominatorId;

	private Integer disportAgentId;

	private Integer loadingPortId;

	private Integer unloadingPortId;

	private Integer subeventTypeId;

	private Integer createById;

	private Date dischargeStart;

	private Date dischargeEnd;

	private String dhl;

	private Integer confirmLcBankId;

	private Integer databaseId;

	private String databaseName;

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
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

	public Date getEventTime() {
		return eventTime;
	}

	public void setEventTime(Date eventTime) {
		this.eventTime = eventTime;
	}

	public Integer getUpdatedById() {
		return updatedById;
	}

	public void setUpdatedById(Integer updatedById) {
		this.updatedById = updatedById;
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

	public BigDecimal getDischargeRate() {
		return dischargeRate;
	}

	public void setDischargeRate(BigDecimal dischargeRate) {
		this.dischargeRate = dischargeRate;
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

	public Integer getCreateById() {
		return createById;
	}

	public void setCreateById(Integer createById) {
		this.createById = createById;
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

	public String getDhl() {
		return dhl;
	}

	public void setDhl(String dhl) {
		this.dhl = dhl;
	}

	public Integer getConfirmLcBankId() {
		return confirmLcBankId;
	}

	public void setConfirmLcBankId(Integer confirmLcBankId) {
		this.confirmLcBankId = confirmLcBankId;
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

}
