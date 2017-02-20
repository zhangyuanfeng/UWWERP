package com.bpt.ui.view.physical.Contract.MainDetail;

import java.io.Serializable;

import com.bpt.entity.CompanyTeam;
import com.bpt.entity.UserMemeber;

public class UserMemeberItem implements Serializable {
	private static final long serialVersionUID = 1L;

	private Integer id;
	private CompanyTeam team;
	private String desc;
	
	public UserMemeberItem() {
		
	}
	
	public UserMemeberItem (UserMemeber tmp) {
		if (tmp != null) {
			
			id = tmp.getId();
			
			team = tmp.getTeam();
			
			StringBuffer sb = new StringBuffer();
			
			if (tmp.getRole() != null) {
				sb.append(tmp.getRole().getName());
			}
			
			if (tmp.getTeam() != null) {
				sb.append(sb.toString().equals("") ? "" : " ")
				.append(tmp.getTeam().getName());
				
				if (tmp.getTeam().getDepartment() != null 
						&& tmp.getTeam().getDepartment().getCompany() != null) {
					sb.append(" (")
					.append(tmp.getTeam().getDepartment().getCompany().getCompanyName())
					.append(")");
				}
			}
			
			desc = sb.toString();
		}
	}
	
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public CompanyTeam getTeam() {
		return team;
	}

	public void setTeam(CompanyTeam team) {
		this.team = team;
	}

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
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
		UserMemeberItem other = (UserMemeberItem) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}
}
