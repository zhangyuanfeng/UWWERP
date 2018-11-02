package com.bpt.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "fin_audit_file")
public class FinAuditFile {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "resource_ref")
	private String resourceRef;
	
	@Column(name = "import_contract_file")
	private Integer importContractFile;
	
	@Column(name = "import_inv_file")
	private Integer importInvFile;
	
	@Column(name = "export_inv_file")
	private Integer exportInvFile;
	
	@Column(name = "bl_file")
	private Integer blFile;
	
	@Column(name = "export_contract_file")
	private Integer exportContractFile;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public Integer getImportContractFile() {
		return importContractFile;
	}

	public void setImportContractFile(Integer importContractFile) {
		this.importContractFile = importContractFile;
	}

	public Integer getImportInvFile() {
		return importInvFile;
	}

	public void setImportInvFile(Integer importInvFile) {
		this.importInvFile = importInvFile;
	}

	public Integer getExportInvFile() {
		return exportInvFile;
	}

	public void setExportInvFile(Integer exportInvFile) {
		this.exportInvFile = exportInvFile;
	}

	public Integer getBlFile() {
		return blFile;
	}

	public void setBlFile(Integer blFile) {
		this.blFile = blFile;
	}

	public Integer getExportContractFile() {
		return exportContractFile;
	}

	public void setExportContractFile(Integer exportContractFile) {
		this.exportContractFile = exportContractFile;
	}

	
	
}
