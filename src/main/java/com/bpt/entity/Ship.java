package com.bpt.entity;

import java.io.Serializable;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;


/**
 * The persistent class for the ship database table.
 * 
 */
@Entity
@NamedQuery(name="Ship.findAll", query="SELECT s FROM Ship s")
public class Ship implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private String imo;

	private String mmsi;

	private String name;

	@Column(name="owner_id")
	private Integer ownerId;

	@Column(name="ship_type_id")
	private Integer shipTypeId;

	//bi-directional many-to-one association to ContractShipmentInfo
	@OneToMany(mappedBy="ship")
	private List<ContractShipmentInfo> contractShipmentInfos;

	public Ship() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getImo() {
		return this.imo;
	}

	public void setImo(String imo) {
		this.imo = imo;
	}

	public String getMmsi() {
		return this.mmsi;
	}

	public void setMmsi(String mmsi) {
		this.mmsi = mmsi;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getOwnerId() {
		return this.ownerId;
	}

	public void setOwnerId(Integer ownerId) {
		this.ownerId = ownerId;
	}

	public Integer getShipTypeId() {
		return this.shipTypeId;
	}

	public void setShipTypeId(Integer shipTypeId) {
		this.shipTypeId = shipTypeId;
	}

	public List<ContractShipmentInfo> getContractShipmentInfos() {
		return this.contractShipmentInfos;
	}

	public void setContractShipmentInfos(List<ContractShipmentInfo> contractShipmentInfos) {
		this.contractShipmentInfos = contractShipmentInfos;
	}

	public ContractShipmentInfo addContractShipmentInfo(ContractShipmentInfo contractShipmentInfo) {
		getContractShipmentInfos().add(contractShipmentInfo);
		contractShipmentInfo.setShip(this);

		return contractShipmentInfo;
	}

	public ContractShipmentInfo removeContractShipmentInfo(ContractShipmentInfo contractShipmentInfo) {
		getContractShipmentInfos().remove(contractShipmentInfo);
		contractShipmentInfo.setShip(null);

		return contractShipmentInfo;
	}

	@Override
	public int hashCode() {
		final int prime = 33;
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
		Ship other = (Ship) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}
}