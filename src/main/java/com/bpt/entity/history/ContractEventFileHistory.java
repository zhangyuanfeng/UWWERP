package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Item;

/**
 * The persistent class for the contract_event_file database table.
 * 
 * @author 周昌旭
 *
 */
@Entity
@Table(name = "contract_event_file_history")
public class ContractEventFileHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "event_id")
	private Integer contractShipmentEventId;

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

	@Column(name = "contract_event_file_id")
	private Integer contractEventFileId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "attachment_type")
	private Item attachmentType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "status_id")
	private Item status;

	public ContractEventFileHistory() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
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

	public Integer getContractShipmentEventId() {
		return contractShipmentEventId;
	}

	public void setContractShipmentEventId(Integer contractShipmentEventId) {
		this.contractShipmentEventId = contractShipmentEventId;
	}

	public Integer getContractEventFileId() {
		return contractEventFileId;
	}

	public void setContractEventFileId(Integer contractEventFileId) {
		this.contractEventFileId = contractEventFileId;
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
	public void paste(Object obj) {
		ContractEventFile contractEventFile = (ContractEventFile) obj;
		this.contractEventFileId = contractEventFile.getId();
		if (contractEventFile.getContractShipmentEvent() != null) {
			this.contractShipmentEventId = contractEventFile.getContractShipmentEvent().getId();
		} else {
			this.contractShipmentEventId = null;
		}
		this.eventLinkId = contractEventFile.getEventLinkId();
		this.eventLinkType = contractEventFile.getEventLinkType();
		this.fileDescription = contractEventFile.getFileDescription();
		this.fileLocation = contractEventFile.getFileLocation();
		this.fileName = contractEventFile.getFileName();
		this.status = contractEventFile.getStatus();
		this.attachmentType = contractEventFile.getAttachmentType();
	}

}