package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.FileTemplate;

@Entity
@Table(name = "file_template_history")
public class FileTemplateHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private String name;

	private String path;

	@Column(name = "file_template_id")
	private Integer fileTemplateId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public Integer getFileTemplateId() {
		return fileTemplateId;
	}

	public void setFileTemplateId(Integer fileTemplateId) {
		this.fileTemplateId = fileTemplateId;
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

	@Override
	public void paste(Object obj) {
		FileTemplate fileTemplate = (FileTemplate) obj;
		this.name = fileTemplate.getName();
		this.path = fileTemplate.getPath();
		this.fileTemplateId = fileTemplate.getId();
	}

}
