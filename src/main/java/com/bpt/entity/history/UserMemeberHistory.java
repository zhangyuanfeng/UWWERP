package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.UserMemeber;

@Entity
@Table(name = "user_memeber_history")
public class UserMemeberHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "user_id")
	private Integer userId;

	@Column(name = "team_id")
	private Integer teamId;

	@Column(name = "role_id")
	private Integer roleId;

	@Column(name = "user_memeber_id")
	private Integer userMemeberId;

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

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public Integer getTeamId() {
		return teamId;
	}

	public void setTeamId(Integer teamId) {
		this.teamId = teamId;
	}

	public Integer getRoleId() {
		return roleId;
	}

	public void setRoleId(Integer roleId) {
		this.roleId = roleId;
	}

	public Integer getUserMemeberId() {
		return userMemeberId;
	}

	public void setUserMemeberId(Integer userMemeberId) {
		this.userMemeberId = userMemeberId;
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

	public void setId(Integer id) {
		this.id = id;
	}

	@Override
	public void paste(Object obj) {
		UserMemeber userMemeber = (UserMemeber) obj;
		if (userMemeber.getUser() != null) {
			this.userId = userMemeber.getUser().getId();
		}
		if (userMemeber.getTeam() != null) {
			this.teamId = userMemeber.getTeam().getId();
		}
		if (userMemeber.getRole() != null) {
			this.roleId = userMemeber.getRole().getId();
		}
		this.userMemeberId = userMemeber.getId();
	}

}
