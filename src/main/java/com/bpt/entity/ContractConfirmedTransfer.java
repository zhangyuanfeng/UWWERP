package com.bpt.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "contract_confirmed_transfer")
@NamedQuery(name = "ContractConfirmedTransfer.findAll", query = "SELECT c FROM ContractConfirmedTransfer c")
public class ContractConfirmedTransfer implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contract_id")
	private Contract contract;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "event_id")
	private ContractShipmentEvent contractShipmentEvent;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "trader_id")
	private User trader;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "profit_center_id")
	private CompanyTeam profitCenter;
	
	@Column(name = "transfer_description")
	private String transferDescription;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "create_by")
	private User createBy;

	@Column(name = "create_time")
	private Date createTime;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "latest_trader_id")
	private User latestTrader;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "latest_profit_center_id")
	private CompanyTeam latestProfitCenter;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public User getTrader() {
		return trader;
	}

	public void setTrader(User trader) {
		this.trader = trader;
	}

	public CompanyTeam getProfitCenter() {
		return profitCenter;
	}

	public void setProfitCenter(CompanyTeam profitCenter) {
		this.profitCenter = profitCenter;
	}

	public String getTransferDescription() {
		return transferDescription;
	}

	public void setTransferDescription(String transferDescription) {
		this.transferDescription = transferDescription;
	}

	public User getCreateBy() {
		return createBy;
	}

	public void setCreateBy(User createBy) {
		this.createBy = createBy;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public User getLatestTrader() {
		return latestTrader;
	}

	public void setLatestTrader(User latestTrader) {
		this.latestTrader = latestTrader;
	}

	public CompanyTeam getLatestProfitCenter() {
		return latestProfitCenter;
	}

	public void setLatestProfitCenter(CompanyTeam latestProfitCenter) {
		this.latestProfitCenter = latestProfitCenter;
	}
	
	public ContractShipmentEvent getContractShipmentEvent() {
		return contractShipmentEvent;
	}

	public void setContractShipmentEvent(ContractShipmentEvent contractShipmentEvent) {
		this.contractShipmentEvent = contractShipmentEvent;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((contractShipmentEvent == null) ? 0 : contractShipmentEvent.hashCode());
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
		ContractConfirmedTransfer other = (ContractConfirmedTransfer) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}
}
