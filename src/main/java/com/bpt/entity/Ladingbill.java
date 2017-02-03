package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.Date;


/**
 * The persistent class for the ladingbill database table.
 * 
 */
@Entity
@NamedQuery(name="Ladingbill.findAll", query="SELECT l FROM Ladingbill l")
public class Ladingbill implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private Double weight;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="bill_type_id")
	private Item billType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="resource_id")
	private Contractresource resource;

	@Column(name="bl_ref")
	private String blRef;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="shipper")
	private Company shipper;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="carrier")
	private Company carrier;

	@Temporal(TemporalType.DATE)
	@Column(name="issue_date")
	private Date issueDate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="issue_place")
	private Place issuePlace;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="vessel")
	private Ship vessel;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="loading_port")
	private Port loadingPort;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="discharge_port")
	private Port dischargePort;
	
	@Column(name="total_package")
	private Integer totalPackage;
	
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

	public Item getBillType() {
		return billType;
	}

	public void setBillType(Item billType) {
		this.billType = billType;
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

	public Company getShipper() {
		return shipper;
	}

	public void setShipper(Company shipper) {
		this.shipper = shipper;
	}

	public Company getCarrier() {
		return carrier;
	}

	public void setCarrier(Company carrier) {
		this.carrier = carrier;
	}

	public Date getIssueDate() {
		return issueDate;
	}

	public void setIssueDate(Date issueDate) {
		this.issueDate = issueDate;
	}

	public Place getIssuePlace() {
		return issuePlace;
	}

	public void setIssuePlace(Place issuePlace) {
		this.issuePlace = issuePlace;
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

	public Integer getTotalPackage() {
		return totalPackage;
	}

	public void setTotalPackage(Integer totalPackage) {
		this.totalPackage = totalPackage;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}



}