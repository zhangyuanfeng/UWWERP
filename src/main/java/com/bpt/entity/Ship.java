package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.List;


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
	private int id;

	private String imo;

	private String mmsi;

	private String name;

	@Column(name="owner_id")
	private int ownerId;

	@Column(name="ship_type_id")
	private int shipTypeId;

	//bi-directional many-to-one association to ContractShipmentInfo
	@OneToMany(mappedBy="ship")
	private List<ContractShipmentInfo> contractShipmentInfos;

	public Ship() {
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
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

	public int getOwnerId() {
		return this.ownerId;
	}

	public void setOwnerId(int ownerId) {
		this.ownerId = ownerId;
	}

	public int getShipTypeId() {
		return this.shipTypeId;
	}

	public void setShipTypeId(int shipTypeId) {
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

}