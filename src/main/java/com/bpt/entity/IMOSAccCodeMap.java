package com.bpt.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "imos_acc_map")
@NamedQuery(name = "IMOSAccCodeMap.findAll", query = "SELECT l FROM IMOSAccCodeMap l")
public class IMOSAccCodeMap {
	
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "company_code")
	private String companyCode;

	@Column(name = "imos_acc")
	private String imosAcc;

	@Column(name = "myob_acc")
	private String myobAcc;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getCompanyCode() {
		return companyCode;
	}

	public void setCompanyCode(String companyCode) {
		this.companyCode = companyCode;
	}

	public String getImosAcc() {
		return imosAcc;
	}

	public void setImosAcc(String imosAcc) {
		this.imosAcc = imosAcc;
	}

	public String getMyobAcc() {
		return myobAcc;
	}

	public void setMyobAcc(String myobAcc) {
		this.myobAcc = myobAcc;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((companyCode == null) ? 0 : companyCode.hashCode());
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((imosAcc == null) ? 0 : imosAcc.hashCode());
		result = prime * result + ((myobAcc == null) ? 0 : myobAcc.hashCode());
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
		IMOSAccCodeMap other = (IMOSAccCodeMap) obj;
		if (companyCode == null) {
			if (other.companyCode != null)
				return false;
		} else if (!companyCode.equals(other.companyCode))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (imosAcc == null) {
			if (other.imosAcc != null)
				return false;
		} else if (!imosAcc.equals(other.imosAcc))
			return false;
		if (myobAcc == null) {
			if (other.myobAcc != null)
				return false;
		} else if (!myobAcc.equals(other.myobAcc))
			return false;
		return true;
	}


}
