package com.bpt.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntity;
@Entity
@Table(name = "user_menu_access")
public class UserMenuAccess implements BaseEntity, Serializable {

	@Override
	public boolean entityEqual(Object obj) {
		if(this.id == ((UserMenuAccess)obj).getId()){
			return true;
		}
		return false;
	}

	@Override
	public Integer getId() {
		return id;
	}

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;
	
	@ManyToOne
	@JoinColumn(name = "function_id")
	private FunctionMenuDef function;
	
	@Column(name = "access_flag")
	private Integer accessFlag;
	
	public UserMenuAccess(){
		
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public FunctionMenuDef getFunction() {
		return function;
	}

	public void setFunction(FunctionMenuDef function) {
		this.function = function;
	}

	public Integer getAccessFlag() {
		return accessFlag;
	}

	public void setAccessFlag(Integer accessFlag) {
		this.accessFlag = accessFlag;
	}
}
