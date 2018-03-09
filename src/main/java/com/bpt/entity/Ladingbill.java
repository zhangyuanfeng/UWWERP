package com.bpt.entity;

import java.io.Serializable;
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
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.bpt.aop.history.BaseEntity;

/**
 * The persistent class for the ladingbill database table.
 *
 */
@Entity
@Table(name = "ladingbill")
@NamedQuery(name = "Ladingbill.findAll", query = "SELECT l FROM Ladingbill l")
public class Ladingbill implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private BigDecimal weight;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "resource_id")
	private Contractresource resource;

	@Column(name = "bl_ref")
	private String blRef;

	@Temporal(TemporalType.DATE)
	@Column(name = "issue_date")
	private Date issueDate;
	
	@Column(name = "issued_place")
	private String issuedPlace;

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
	@Column(name = "status")
	private Integer status;

	private String detail;
	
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

	public Ladingbill() {
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public BigDecimal getWeight() {
		return weight;
	}

	public void setWeight(BigDecimal weight) {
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

	public String getIssuedPlace() {
		return issuedPlace;
	}

	public void setIssuedPlace(String issuedPlace) {
		this.issuedPlace = issuedPlace;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}
//不能随便动，可能会影响到提单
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

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Ladingbill other = (Ladingbill) obj;
		if (blRef == null) {
			if (other.blRef != null)
				return false;
		} else if (!blRef.equals(other.blRef))
			return false;
		if (detail == null) {
			if (other.detail != null)
				return false;
		} else if (!detail.equals(other.detail))
			return false;
		if(status==null){
			if(other.status!=null)
				return false;
		}else if(!status.equals(other.status))
			return false;
		if (dischargePort == null) {
			if (other.dischargePort != null)
				return false;
		} else if (!dischargePort.equals(other.dischargePort))
			return false;
		if (event == null) {
			if (other.event != null)
				return false;
		} else if (!event.equals(other.event))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (issueDate == null) {
			if (other.issueDate != null)
				return false;
		} else if (!issueDate.equals(other.issueDate))
			return false;
		if (issuedPlace == null) {
			if (other.issuedPlace != null)
				return false;
		} else if (!issuedPlace.equals(other.issuedPlace))
			return false;
		if (loadingPort == null) {
			if (other.loadingPort != null)
				return false;
		} else if (!loadingPort.equals(other.loadingPort))
			return false;
		if (resource == null) {
			if (other.resource != null)
				return false;
		} else if (!resource.equals(other.resource))
			return false;
		if (vessel == null) {
			if (other.vessel != null)
				return false;
		} else if (!vessel.equals(other.vessel))
			return false;
		if (weight == null) {
			if (other.weight != null)
				return false;
		} else if (!weight.equals(other.weight))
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
		return true;
	}

}