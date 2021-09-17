package com.bpt.entity;

import java.math.BigDecimal;
import java.util.Date;

public class IMOSFinaceData {
	
	private String coName;
	
	private String addrLine1;
	
	private String addrLine2;
	
	private String addrLine3;
	
	private String country;
	
	private Integer vType;
	
	private String vDate;
	
	private BigDecimal amout;
	
	private String currCode;
	
	private BigDecimal xRate;
	
	private String account;
	
	private String payaccount;
	
	private String companyCode;
	
	private String blank0;
	
	private String reference;
	
	private String tranNo;
	
	private String invNo;
	
	private String vessel;
		
	private String voyNo;
	
	

	public String getVessel() {
		return vessel;
	}

	public void setVessel(String vessel) {
		this.vessel = vessel;
	}

	public String getVoyNo() {
		return voyNo;
	}

	public void setVoyNo(String voyNo) {
		this.voyNo = voyNo;
	}

	public String getTranNo() {
		return tranNo;
	}

	public void setTranNo(String tranNo) {
		this.tranNo = tranNo;
	}

	public String getCoName() {
		return coName;
	}

	public void setCoName(String coName) {
		this.coName = coName;
	}

	public String getAddrLine1() {
		return addrLine1;
	}

	public void setAddrLine1(String addrLine1) {
		this.addrLine1 = addrLine1;
	}

	public String getAddrLine2() {
		return addrLine2;
	}

	public void setAddrLine2(String addrLine2) {
		this.addrLine2 = addrLine2;
	}

	public String getAddrLine3() {
		return addrLine3;
	}

	public void setAddrLine3(String addrLine3) {
		this.addrLine3 = addrLine3;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public Integer getvType() {
		return vType;
	}

	public void setvType(Integer vType) {
		this.vType = vType;
	}

	public String getvDate() {
		return vDate;
	}

	public void setvDate(String vDate) {
		this.vDate = vDate;
	}

	public BigDecimal getAmout() {
		return amout;
	}

	public void setAmout(BigDecimal amout) {
		this.amout = amout;
	}

	public String getCurrCode() {
		return currCode;
	}

	public void setCurrCode(String currCode) {
		this.currCode = currCode;
	}

	public BigDecimal getxRate() {
		return xRate;
	}

	public void setxRate(BigDecimal xRate) {
		this.xRate = xRate;
	}

	public String getAccount() {
		return account;
	}

	public void setAccount(String account) {
		this.account = account;
	}

	public String getCompanyCode() {
		return companyCode;
	}

	public void setCompanyCode(String companyCode) {
		this.companyCode = companyCode;
	}

	public String getBlank0() {
		return blank0;
	}

	public void setBlank0(String blank0) {
		this.blank0 = blank0;
	}

	public String getReference() {
		return reference;
	}

	public void setReference(String reference) {
		this.reference = reference;
	}

	
	public String getPayaccount() {
		return payaccount;
	}

	public void setPayaccount(String payaccount) {
		this.payaccount = payaccount;
	}

	
	public String getInvNo() {
		return invNo;
	}

	public void setInvNo(String invNo) {
		this.invNo = invNo;
	}

	@Override
	public String toString() {
		return "IMOSFinaceData [coName=" + coName + ", addrLine1=" + addrLine1 + ", addrLine2=" + addrLine2
				+ ", addrLine3=" + addrLine3 + ", country=" + country + ", vType=" + vType + ", vDate=" + vDate
				+ ", amout=" + amout + ", currCode=" + currCode + ", xRate=" + xRate + ", account=" + account
				+ ", companyCode=" + companyCode + ", blank0=" + blank0 + ", reference=" + reference + "]";
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((account == null) ? 0 : account.hashCode());
		result = prime * result + ((addrLine1 == null) ? 0 : addrLine1.hashCode());
		result = prime * result + ((addrLine2 == null) ? 0 : addrLine2.hashCode());
		result = prime * result + ((addrLine3 == null) ? 0 : addrLine3.hashCode());
		result = prime * result + ((amout == null) ? 0 : amout.hashCode());
		result = prime * result + ((blank0 == null) ? 0 : blank0.hashCode());
		result = prime * result + ((coName == null) ? 0 : coName.hashCode());
		result = prime * result + ((companyCode == null) ? 0 : companyCode.hashCode());
		result = prime * result + ((country == null) ? 0 : country.hashCode());
		result = prime * result + ((currCode == null) ? 0 : currCode.hashCode());
		result = prime * result + ((reference == null) ? 0 : reference.hashCode());
		result = prime * result + ((vDate == null) ? 0 : vDate.hashCode());
		result = prime * result + ((vType == null) ? 0 : vType.hashCode());
		result = prime * result + ((xRate == null) ? 0 : xRate.hashCode());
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
		IMOSFinaceData other = (IMOSFinaceData) obj;
		if (account == null) {
			if (other.account != null)
				return false;
		} else if (!account.equals(other.account))
			return false;
		if (addrLine1 == null) {
			if (other.addrLine1 != null)
				return false;
		} else if (!addrLine1.equals(other.addrLine1))
			return false;
		if (addrLine2 == null) {
			if (other.addrLine2 != null)
				return false;
		} else if (!addrLine2.equals(other.addrLine2))
			return false;
		if (addrLine3 == null) {
			if (other.addrLine3 != null)
				return false;
		} else if (!addrLine3.equals(other.addrLine3))
			return false;
		if (amout == null) {
			if (other.amout != null)
				return false;
		} else if (!amout.equals(other.amout))
			return false;
		if (blank0 == null) {
			if (other.blank0 != null)
				return false;
		} else if (!blank0.equals(other.blank0))
			return false;
		if (coName == null) {
			if (other.coName != null)
				return false;
		} else if (!coName.equals(other.coName))
			return false;
		if (companyCode == null) {
			if (other.companyCode != null)
				return false;
		} else if (!companyCode.equals(other.companyCode))
			return false;
		if (country == null) {
			if (other.country != null)
				return false;
		} else if (!country.equals(other.country))
			return false;
		if (currCode == null) {
			if (other.currCode != null)
				return false;
		} else if (!currCode.equals(other.currCode))
			return false;
		if (reference == null) {
			if (other.reference != null)
				return false;
		} else if (!reference.equals(other.reference))
			return false;
		if (vDate == null) {
			if (other.vDate != null)
				return false;
		} else if (!vDate.equals(other.vDate))
			return false;
		if (vType == null) {
			if (other.vType != null)
				return false;
		} else if (!vType.equals(other.vType))
			return false;
		if (xRate == null) {
			if (other.xRate != null)
				return false;
		} else if (!xRate.equals(other.xRate))
			return false;
		return true;
	}
	
	
}
