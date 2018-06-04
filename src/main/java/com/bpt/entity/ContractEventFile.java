package com.bpt.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

/**
 * The persistent class for the contract_event_file database table.
 * 
 * @author 周昌旭
 *
 */
@Entity
@Table(name = "contract_event_file")
@NamedQuery(name = "ContractEventFile.findAll", query = "SELECT c FROM ContractEventFile c")
public class ContractEventFile implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "event_id")
	private ContractShipmentEvent contractShipmentEvent;

	@Column(name = "file_name")
	private String fileName;

	@Column(name = "file_description")
	private String fileDescription;

	@Column(name = "file_location")
	private String fileLocation;

	@Column(name = "event_link_type")
	private String eventLinkType;

	@Column(name = "event_link_id")
	private Integer eventLinkId;

	@Column(name = "upload_time")
	private Date uploadTime;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "upload_user")
	private User upLoadUser;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "attachment_type")
	private Item attachmentType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "status_id")
	private Item status;
	
	@Column(name = "action_date")
	private Date actionDate;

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

	public Item getAttachmentType() {
		return attachmentType;
	}

	public void setAttachmentType(Item attachmentType) {
		this.attachmentType = attachmentType;
	}

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ContractEventFile other = (ContractEventFile) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (fileLocation == null) {
			if (other.fileLocation != null)
				return false;
		} else if (!fileLocation.equals(other.fileLocation))
			return false;
		return true;
	}

	public User getUpLoadUser() {
		return upLoadUser;
	}

	public void setUpLoadUser(User upLoadUser) {
		this.upLoadUser = upLoadUser;
	}

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ContractEventFile other = (ContractEventFile) obj;
		if (contractShipmentEvent == null) {
			if (other.contractShipmentEvent != null)
				return false;
		} else if (!contractShipmentEvent.equals(other.contractShipmentEvent))
			return false;
		if (eventLinkId == null) {
			if (other.eventLinkId != null)
				return false;
		} else if (!eventLinkId.equals(other.eventLinkId))
			return false;
		if (eventLinkType == null) {
			if (other.eventLinkType != null)
				return false;
		} else if (!eventLinkType.equals(other.eventLinkType))
			return false;
		if (fileDescription == null) {
			if (other.fileDescription != null)
				return false;
		} else if (!fileDescription.equals(other.fileDescription))
			return false;
		if (fileLocation == null) {
			if (other.fileLocation != null)
				return false;
		} else if (!fileLocation.equals(other.fileLocation))
			return false;
		if (fileName == null) {
			if (other.fileName != null)
				return false;
		} else if (!fileName.equals(other.fileName))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (uploadTime == null) {
			if (other.uploadTime != null)
				return false;
		} else if (!uploadTime.equals(other.uploadTime))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
			return false;
		if (attachmentType == null) {
			if (other.attachmentType != null)
				return false;
		} else if (!attachmentType.equals(other.attachmentType))
			return false;
		if (actionDate == null) {
			if (other.actionDate != null)
				return false;
		} else if (!actionDate.equals(other.actionDate))
			return false;
		return true;
	}

	public Date getActionDate() {
		return actionDate;
	}

	public void setActionDate(Date actionDate) {
		this.actionDate = actionDate;
	}
	
	

}