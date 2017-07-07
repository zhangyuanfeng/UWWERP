package com.bpt.entity;

import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.bpt.aop.history.BaseEntity;

@Entity
@Table(name = "loi_detail")
public class LoiDetail implements BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "loi_id")
	private Loi loi;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "resource_id")
	private Contractresource resource;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "disport_id")
	private Port disport;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "counterparty_id")
	private Company counterparty;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "loi_deliver_to")
	private Company deliver;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "loi_issued_by")
	private Company issuer;
	
	@Transient
	private Item LoiStatus;
	
	@Transient
	private Commodity commodity;
	@Transient
	private Ship vessel;
	@Transient
	private ContractShipmentEvent movement;
	@Transient
	private Date blDate;
	@Transient
	private String blAmount;
	@Transient
	private Company agent;
	@Transient
	private Company agentNomination;
	@Transient
	private Company lcCounterparty;
	@Transient
	private Item lcStatus;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Loi getLoi() {
		return loi;
	}

	public void setLoi(Loi loi) {
		this.loi = loi;
	}

	public Contractresource getResource() {
		return resource;
	}

	public void setResource(Contractresource resource) {
		this.resource = resource;
	}

	public Port getDisport() {
		return disport;
	}

	public void setDisport(Port disport) {
		this.disport = disport;
	}

	public Company getCounterparty() {
		return counterparty;
	}

	public void setCounterparty(Company counterparty) {
		this.counterparty = counterparty;
	}

	public Company getDeliver() {
		return deliver;
	}

	public void setDeliver(Company deliver) {
		this.deliver = deliver;
	}

	public Company getIssuer() {
		return issuer;
	}

	public void setIssuer(Company issuer) {
		this.issuer = issuer;
	}

	public Item getLoiStatus() {
		return LoiStatus;
	}

	public void setLoiStatus(Item loiStatus) {
		LoiStatus = loiStatus;
	}

	public Commodity getCommodity() {
		return commodity;
	}

	public void setCommodity(Commodity commodity) {
		this.commodity = commodity;
	}

	public Ship getVessel() {
		return vessel;
	}

	public void setVessel(Ship vessel) {
		this.vessel = vessel;
	}

	public ContractShipmentEvent getMovement() {
		return movement;
	}

	public void setMovement(ContractShipmentEvent movement) {
		this.movement = movement;
	}

	public Date getBlDate() {
		return blDate;
	}

	public void setBlDate(Date blDate) {
		this.blDate = blDate;
	}

	public String getBlAmount() {
		return blAmount;
	}

	public void setBlAmount(String blAmount) {
		this.blAmount = blAmount;
	}

	public Company getAgent() {
		return agent;
	}

	public void setAgent(Company agent) {
		this.agent = agent;
	}

	public Company getAgentNomination() {
		return agentNomination;
	}

	public void setAgentNomination(Company agentNomination) {
		this.agentNomination = agentNomination;
	}

	public Company getLcCounterparty() {
		return lcCounterparty;
	}

	public void setLcCounterparty(Company lcCounterparty) {
		this.lcCounterparty = lcCounterparty;
	}

	public Item getLcStatus() {
		return lcStatus;
	}

	public void setLcStatus(Item lcStatus) {
		this.lcStatus = lcStatus;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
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
		LoiDetail other = (LoiDetail) obj;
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
		LoiDetail other = (LoiDetail) obj;
		if (loi == null) {
			if (other.loi != null)
				return false;
		} else if (!loi.equals(other.loi))
			return false;
		if (resource == null) {
			if (other.resource != null)
				return false;
		} else if (!resource.equals(other.resource))
			return false;
		if (deliver == null) {
			if (other.deliver != null)
				return false;
		} else if (!deliver.equals(other.deliver))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (disport == null) {
			if (other.disport != null)
				return false;
		} else if (!disport.equals(other.disport))
			return false;
		if (counterparty == null) {
			if (other.counterparty != null)
				return false;
		} else if (!counterparty.equals(other.counterparty))
			return false;
		if (issuer == null) {
			if (other.issuer != null)
				return false;
		} else if (!issuer.equals(other.issuer))
			return false;
		return true;
	}
}
