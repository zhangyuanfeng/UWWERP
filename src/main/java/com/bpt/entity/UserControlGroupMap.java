package com.bpt.entity;

import java.io.Serializable;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntity;
@SuppressWarnings("serial")
@Entity
@Table(name = "user_control_group_map")
public class UserControlGroupMap implements Serializable, BaseEntity {

	@Override
	public boolean entityEqual(Object obj) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public Integer getId() {
		// TODO Auto-generated method stub
		return null;
	}
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "user_id")
	private User user;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "control_group_id")
	private ControlGroup controlGroup;
	
	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public ControlGroup getControlGroup() {
		return controlGroup;
	}

	public void setControlGroup(ControlGroup controlGroup) {
		this.controlGroup = controlGroup;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public UserControlGroupMap(){
		
	}
}
