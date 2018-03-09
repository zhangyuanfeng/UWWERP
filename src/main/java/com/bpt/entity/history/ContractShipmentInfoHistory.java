package com.bpt.entity.history;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.ContractShipmentInfo;

import java.util.Date;

/**
 * The persistent class for the contract_shipment_info database table.
 * 
 */
@Entity
@Table(name = "contract_shipment_info_history")
public class ContractShipmentInfoHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "end_date")
	private Date endDate;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "start_date")
	private Date startDate;

	private String type;

	@Column(name = "contract_id")
	private Integer contractId;

	@Column(name = "port_id")
	private Integer portId;

	@Column(name = "ship_id")
	private Integer shipId;

	@Column(name = "contract_shipment_info_id")
	private Integer contractShipmentInfoId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public ContractShipmentInfoHistory() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getEndDate() {
		return this.endDate;
	}

	public void setEndDate(Date endDate) {
		this.endDate = endDate;
	}

	public Date getStartDate() {
		return this.startDate;
	}

	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}

	public String getType() {
		return this.type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Integer getContractId() {
		return contractId;
	}

	public void setContractId(Integer contractId) {
		this.contractId = contractId;
	}

	public Integer getPortId() {
		return portId;
	}

	public void setPortId(Integer portId) {
		this.portId = portId;
	}

	public Integer getShipId() {
		return shipId;
	}

	public void setShipId(Integer shipId) {
		this.shipId = shipId;
	}

	public Integer getContractShipmentInfoId() {
		return contractShipmentInfoId;
	}

	public void setContractShipmentInfoId(Integer contractShipmentInfoId) {
		this.contractShipmentInfoId = contractShipmentInfoId;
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
		ContractShipmentInfo contractShipmentInfo = (ContractShipmentInfo) obj;
		if (contractShipmentInfo.getContract() != null) {
			this.contractId = contractShipmentInfo.getContract().getId();
		} else {
			this.contractId = null;
		}
		this.contractShipmentInfoId = contractShipmentInfo.getId();
		if (contractShipmentInfo.getPort() != null) {
			this.portId = contractShipmentInfo.getPort().getId();
		} else {
			this.portId = null;
		}
		if (contractShipmentInfo.getShip() != null) {
			this.shipId = contractShipmentInfo.getShip().getId();
		} else {
			this.shipId = null;
		}
		this.startDate = contractShipmentInfo.getStartDate();
		this.type = contractShipmentInfo.getType();
	}

}