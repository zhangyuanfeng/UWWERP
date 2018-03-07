package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.DisportDeclaration;

/**
 * The persistent class for the ladingbill database table.
 * 
 */
@Entity
@Table(name = "disport_declaration_history")
public class DisportDeclarationHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private BigDecimal quantity;

	@Column(name = "resource_id")
	private Integer resourceId;

	@Column(name = "port_id")
	private Integer portId;

	@Temporal(TemporalType.DATE)
	@Column(name = "create_time")
	private Date createTime;

	@Column(name = "disport_agent")
	private Integer disportAgentId;

	@Column(name = "agent_nominator")
	private Integer agentNominatorId;

	@Column(name = "create_by")
	private Integer createBy;

	@Column(name = "disport_declaration_id")
	private Integer disportDeclarationId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public DisportDeclarationHistory() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	public Integer getResourceId() {
		return resourceId;
	}

	public void setResourceId(Integer resourceId) {
		this.resourceId = resourceId;
	}

	public Integer getPortId() {
		return portId;
	}

	public void setPortId(Integer portId) {
		this.portId = portId;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Integer getDisportAgentId() {
		return disportAgentId;
	}

	public void setDisportAgentId(Integer disportAgentId) {
		this.disportAgentId = disportAgentId;
	}

	public Integer getAgentNominatorId() {
		return agentNominatorId;
	}

	public void setAgentNominatorId(Integer agentNominatorId) {
		this.agentNominatorId = agentNominatorId;
	}

	public Integer getCreateBy() {
		return createBy;
	}

	public void setCreateBy(Integer createBy) {
		this.createBy = createBy;
	}

	public Integer getDisportDeclarationId() {
		return disportDeclarationId;
	}

	public void setDisportDeclarationId(Integer disportDeclarationId) {
		this.disportDeclarationId = disportDeclarationId;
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
		DisportDeclaration disportDeclaration = (DisportDeclaration) obj;
		this.quantity = disportDeclaration.getQuantity();
		if (disportDeclaration.getResource() != null) {
			this.resourceId = disportDeclaration.getResource().getId();
		} else {
			this.resourceId = null;
		}
		if (disportDeclaration.getPort() != null) {
			this.portId = disportDeclaration.getPort().getId();
		} else {
			this.portId = null;
		}
		this.createTime = disportDeclaration.getCreateTime();
		if (disportDeclaration.getDisportAgent() != null) {
			this.disportAgentId = disportDeclaration.getDisportAgent().getId();
		} else {
			this.disportAgentId = null;
		}
		if (disportDeclaration.getAgentNominator() != null) {
			this.agentNominatorId = disportDeclaration.getAgentNominator().getId();
		} else {
			this.agentNominatorId = null;
		}
		if (disportDeclaration.getCreateBy() != null) {
			this.createBy = disportDeclaration.getCreateBy().getId();
		} else {
			this.createBy = null;
		}
		this.disportDeclarationId = disportDeclaration.getId();
	}

}