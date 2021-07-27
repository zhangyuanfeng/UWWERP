package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.Item;
import com.bpt.entity.LongTermContract;

@Entity
@Table(name = "long_term_contract_history")
public class LongTermContractHistory implements BaseEntityHistory {
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@Column(name = "lt_contract_ref")
	private String ltContractRef;
	
	@Column(name = "int_bu")
	private Integer intBuId;
	
	@Column(name = "counterparty")
	private Integer counterpartyId;
	
	@Column(name = "status_id")
	private Integer statusId;
	
	@Column(name = "trader_id")
	private Integer traderId;
	
	@Column(name = "operator_id")
	private Integer operatorId;
	
	@Column(name = "broker_id")
	private Integer brokerId;
	
	@Column(name = "contract_create_date")
	private Date contractCreateDate;
	
	@Column(name = "contract_date")
	private Date contractDate;
	
	@Column(name = "contract_expired_date")
	private Date contractExpiredDate;
	
	private BigDecimal quantity;
	
	@Column(name = "quantity_unit")
	private Integer quantityUnitId;
	
	@Column(name = "regard_as_id")
	private Integer regardAsId;
	
	@Column(name = "counterparty_ref")
	private String counterpartyRef;
	
	@Column(name = "additional_remarks")
	private String additionalRemarks;

	@Column(name = "long_term_contract_id")
	private Integer longTermContractId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;
	
	@Column(name = "role_id")
	private Integer role_id;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getLtContractRef() {
		return ltContractRef;
	}

	public void setLtContractRef(String ltContractRef) {
		this.ltContractRef = ltContractRef;
	}

	public Integer getIntBuId() {
		return intBuId;
	}

	public void setIntBuId(Integer intBuId) {
		this.intBuId = intBuId;
	}

	public Integer getCounterpartyId() {
		return counterpartyId;
	}

	public void setCounterpartyId(Integer counterpartyId) {
		this.counterpartyId = counterpartyId;
	}

	public Integer getStatusId() {
		return statusId;
	}

	public void setStatusId(Integer statusId) {
		this.statusId = statusId;
	}

	public Integer getTraderId() {
		return traderId;
	}

	public void setTraderId(Integer traderId) {
		this.traderId = traderId;
	}

	public Integer getOperatorId() {
		return operatorId;
	}

	public void setOperatorId(Integer operatorId) {
		this.operatorId = operatorId;
	}

	public Integer getBrokerId() {
		return brokerId;
	}

	public void setBrokerId(Integer brokerId) {
		this.brokerId = brokerId;
	}

	public Date getContractCreateDate() {
		return contractCreateDate;
	}

	public void setContractCreateDate(Date contractCreateDate) {
		this.contractCreateDate = contractCreateDate;
	}

	public Date getContractDate() {
		return contractDate;
	}

	public void setContractDate(Date contractDate) {
		this.contractDate = contractDate;
	}

	public Date getContractExpiredDate() {
		return contractExpiredDate;
	}

	public void setContractExpiredDate(Date contractExpiredDate) {
		this.contractExpiredDate = contractExpiredDate;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	public Integer getQuantityUnitId() {
		return quantityUnitId;
	}

	public void setQuantityUnitId(Integer quantityUnitId) {
		this.quantityUnitId = quantityUnitId;
	}

	public Integer getRegardAsId() {
		return regardAsId;
	}

	public void setRegardAsId(Integer regardAsId) {
		this.regardAsId = regardAsId;
	}

	public String getCounterpartyRef() {
		return counterpartyRef;
	}

	public void setCounterpartyRef(String counterpartyRef) {
		this.counterpartyRef = counterpartyRef;
	}

	public String getAdditionalRemarks() {
		return additionalRemarks;
	}

	public void setAdditionalRemarks(String additionalRemarks) {
		this.additionalRemarks = additionalRemarks;
	}

	public Integer getLongTermContractId() {
		return longTermContractId;
	}

	public void setLongTermContractId(Integer longTermContractId) {
		this.longTermContractId = longTermContractId;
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
	
	

	public Integer getRole_id() {
		return role_id;
	}

	public void setRole_id(Integer role_id) {
		this.role_id = role_id;
	}

	@Override
	public void paste(Object obj) {
		LongTermContract longTermContract = (LongTermContract) obj;
		this.ltContractRef = longTermContract.getLtContractRef();
		if (longTermContract.getIntBu() != null)
			this.intBuId = longTermContract.getIntBu().getId();
		if (longTermContract.getCounterparty() != null)
			this.counterpartyId = longTermContract.getCounterparty().getId();
		if (longTermContract.getStatus()  != null)
			this.statusId = longTermContract.getStatus().getId();
		if (longTermContract.getTrader() != null)
			this.traderId = longTermContract.getTrader().getId();
		if (longTermContract.getOperator() != null)
			this.operatorId = longTermContract.getOperator().getId();
		if (longTermContract.getBroker() != null)
			this.brokerId = longTermContract.getBroker().getId();
		this.contractCreateDate = longTermContract.getContractCreateDate();
		this.contractDate = longTermContract.getContractDate();
		this.contractExpiredDate = longTermContract.getContractExpiredDate();
		this.quantity = longTermContract.getQuantity();
		if (longTermContract.getQuantityUnit() != null)
			this.quantityUnitId = longTermContract.getQuantityUnit().getId();
		if (longTermContract.getRegardAs() != null)
			this.regardAsId = longTermContract.getRegardAs().getId();
		this.counterpartyRef = longTermContract.getCounterpartyRef();
		this.additionalRemarks = longTermContract.getAdditionalRemarks();
		this.longTermContractId = longTermContract.getId();
		if(longTermContract.getRole()!=null)
			this.role_id = longTermContract.getRole().getId();
	}

}
