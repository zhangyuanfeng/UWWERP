package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.Date;

/**
 * The persistent class for the ladingbill database table.
 * 
 */
@Entity
@Table(name = "ladingbill")
@NamedQuery(name = "Ladingbill.findAll", query = "SELECT l FROM Ladingbill l")
public class Ladingbill implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private Double weight;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "resource_id")
	private Contractresource resource;

	@Column(name = "bl_ref")
	private String blRef;

	@Temporal(TemporalType.DATE)
	@Column(name = "issue_date")
	private Date issueDate;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "vessel")
	private Ship vessel;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "loading_port")
	private Port loadingPort;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "discharge_port")
	private Port dischargePort;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "event_id")
	private ContractShipmentEvent event;

	private String detail;

	public Ladingbill() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Double getWeight() {
		return weight;
	}

	public void setWeight(Double weight) {
		this.weight = weight;
	}

	public Contractresource getResource() {
		return resource;
	}

	public void setResource(Contractresource resource) {
		this.resource = resource;
	}

	public String getBlRef() {
		return blRef;
	}

	public void setBlRef(String blRef) {
		this.blRef = blRef;
	}

	public Date getIssueDate() {
		return issueDate;
	}

	public void setIssueDate(Date issueDate) {
		this.issueDate = issueDate;
	}

	public Ship getVessel() {
		return vessel;
	}

	public void setVessel(Ship vessel) {
		this.vessel = vessel;
	}

	public Port getLoadingPort() {
		return loadingPort;
	}

	public void setLoadingPort(Port loadingPort) {
		this.loadingPort = loadingPort;
	}

	public Port getDischargePort() {
		return dischargePort;
	}

	public void setDischargePort(Port dischargePort) {
		this.dischargePort = dischargePort;
	}

	public ContractShipmentEvent getEvent() {
		return event;
	}

	public void setEvent(ContractShipmentEvent event) {
		this.event = event;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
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
		Ladingbill other = (Ladingbill) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

}