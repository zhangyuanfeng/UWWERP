package com.bpt.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.*;


/**
 * The persistent class for the contract_event_file database table.
 * @author 周昌旭
 *
 */
@Entity
@Table(name="contract_event_file")
@NamedQuery(name="ContractEventFile.findAll", query="SELECT c FROM ContractEventFile c")
public class ContractEventFile implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
  
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="event_id")
	private ContractShipmentEvent contractShipmentEvent;
	
	@Column(name="file_name")
	private String fileName;
	
	@Column(name="file_description")
	private String fileDescription;
	
	@Column(name="file_location")
	private String fileLocation;

	@Column(name="event_link_type")
	private String eventLinkType;
	
	@Column(name="event_link_id")
	private Integer eventLinkId;
	
	@Column(name="upload_time")
	private Date uploadTime;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="upload_user")
	private User upLoadUser;
	
	
	public ContractEventFile() {
	}


	public Integer getId() {
		return id;
	}


	public void setId(Integer id) {
		this.id = id;
	}


	public ContractShipmentEvent getContractShipmentEvent() {
		return contractShipmentEvent;
	}


	public void setContractShipmentEvent(ContractShipmentEvent contractShipmentEvent) {
		this.contractShipmentEvent = contractShipmentEvent;
	}


	public String getFileName() {
		return fileName;
	}


	public void setFileName(String fileName) {
		this.fileName = fileName;
	}


	public String getFileDescription() {
		return fileDescription;
	}


	public void setFileDescription(String fileDescription) {
		this.fileDescription = fileDescription;
	}


	public String getFileLocation() {
		return fileLocation;
	}


	public void setFileLocation(String fileLocation) {
		this.fileLocation = fileLocation;
	}


	public String getEventLinkType() {
		return eventLinkType;
	}


	public void setEventLinkType(String eventLinkType) {
		this.eventLinkType = eventLinkType;
	}


	public Integer getEventLinkId() {
		return eventLinkId;
	}


	public void setEventLinkId(Integer eventLinkId) {
		this.eventLinkId = eventLinkId;
	}


	public Date getUploadTime() {
		return uploadTime;
	}


	public void setUploadTime(Date uploadTime) {
		this.uploadTime = uploadTime;
	}


	public User getUpLoadUser() {
		return upLoadUser;
	}


	public void setUpLoadUser(User upLoadUser) {
		this.upLoadUser = upLoadUser;
	}


}