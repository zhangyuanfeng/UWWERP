package com.bpt.entity;

import java.io.Serializable;
import java.util.List;

import javax.persistence.*;

/**
 * The persistent class for the user database table.
 * 
 */
@Entity
@NamedQuery(name = "User.findAll", query = "SELECT u FROM User u")
public class User implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private String firstname;

	private String lastname;

	private String mobile;

	private String email;

	private String password;

	// @ManyToOne(fetch = FetchType.EAGER)
	// @JoinColumn(name = "role_id")
	// private Item role;

	@Column(name = "userid")
	private String userid;

	// 2017-02-16 BE-44
	// @ManyToOne(fetch = FetchType.EAGER)
	// @JoinColumn(name = "team_id")
	// private CompanyTeam team;

	@OneToMany(mappedBy = "user")
	private List<UserMemeber> UserMemebers;

	private String picture;
	
	@Column(name = "is_actived")
	private Boolean isActived;

	public User() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getFirstname() {
		return this.firstname;
	}

	public void setFirstname(String firstname) {
		this.firstname = firstname;
	}

	public String getPassword() {
		return this.password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getUserid() {
		return this.userid;
	}

	public void setUserid(String userId) {
		this.userid = userId;
	}

	public String getLastname() {
		return lastname;
	}

	public void setLastname(String lastname) {
		this.lastname = lastname;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String moblie) {
		this.mobile = moblie;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public List<UserMemeber> getUserMemebers() {
		return UserMemebers;
	}

	public void setUserMemebers(List<UserMemeber> userMemebers) {
		UserMemebers = userMemebers;
	}

	public UserMemeber addUserMemeber(UserMemeber userMemeber) {
		getUserMemebers().add(userMemeber);
		userMemeber.setUser(this);

		return userMemeber;
	}

	public UserMemeber removeUserMemeber(UserMemeber userMemeber) {
		getUserMemebers().remove(userMemeber);
		userMemeber.setUser(null);

		return userMemeber;
	}

	public String getPicture() {
		return picture;
	}

	public void setPicture(String picture) {
		this.picture = picture;
	}
	
	public Boolean getIsActived() {
		return isActived;
	}

	public void setIsActived(Boolean isActived) {
		this.isActived = isActived;
	}

	@Override
	public int hashCode() {
		final int prime = 33;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		User other = (User) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}
}