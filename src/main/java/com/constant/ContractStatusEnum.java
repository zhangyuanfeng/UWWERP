package com.constant;
 
import org.springframework.beans.factory.annotation.Autowired;
 
import com.bpt.entity.ContractStatus;
import com.bpt.listener.AutowireHelper;
import com.bpt.service.ContractStatusService;
 
public class ContractStatusEnum {
 
    private static final  ContractStatusEnum INSTANCE = new  ContractStatusEnum();
    
    // Contract Status
    public Content Contract_Draft = new Content("Contract Draft");
    public Content Contract_Posted = new Content("Contract Posted");
    public Content Contract_Confirmed = new Content("Contract Confirmed");
    public Content Contract_Signed = new Content("Contract Signed");
    public Content Contract_Delivered = new Content("Contract Delivered");
    public Content Contract_Closed = new Content("Contract Closed");
    public Content Contract_Rejected = new Content("Contract Rejected");
    public Content Contract_Amend = new Content("Contract Amend");
    public Content Contract_Amend_Posted = new Content("Contract Amend Posted");
    public Content Contract_Amend_Rejected = new Content("Contract Amend Rejected");
    public Content Contract_Terminated = new Content("Contract Terminated");
    public Content Contract_Hedged = new Content("Contract Hedged");
 
    // Long Term Status
    public Content Long_Term_Draft = new Content("Long Term Draft");
    public Content Long_Term_Posted = new Content("Long Term Posted");
    public Content Long_Term_Confirm = new Content("Long Term Confirm");
    public Content Long_Term_Rejected = new Content("Long Term Rejected");
    public Content Long_Term_Cancel = new Content("Long Term Cancel");
    public Content Long_Term_Amend = new Content("Long Term Amend");
    public Content Long_Term_Amend_Cancel = new Content("Long Term Amend Cancel");
    public Content Long_Term_Amend_Posted = new Content("Long Term Amend Posted");
    public Content Long_Term_Amend_Rejected = new Content("Long Term Amend Rejected");
    
    @Autowired
    private ContractStatusService contractStatusService;
 
    public static ContractStatusEnum getInstance() {
        return INSTANCE;
    }
 
    private ContractStatusEnum() {
        if (contractStatusService == null) {
            AutowireHelper.autowire(this, contractStatusService);
        }
    };
 
    public class Content {
        private int id = -1;
        private String name;
        private ContractStatus status;
 
        public Content(String n) {
            this.name = n;
        }
 
        public String getName() {
            return name;
        }
 
        public void setN(String n) {
            this.name = n;
        }
 
        public int getId() {
            if (id == -1) {
                ContractStatus s = contractStatusService.findByName( getName());
                if (s == null) {
                    s = new ContractStatus();
                    s.setId(-1);
                }
                
                int id = s.getId();
                setId(id);
                setStatus(s);
            }
            return id;
        }
 
        public void setId(int id) {
            this.id = id;
        }
 
        public ContractStatus getStatus() {
            if (status == null) {
                ContractStatus s = contractStatusService.findByName( getName());
                if (s == null) {
                    s = new ContractStatus();
                    s.setId(-1);
                }
                
                setId(s == null ? -1 : s.getId());
                setStatus(s);
            }
            return status;
        }
 
        public void setStatus(ContractStatus status) {
            this.status = status;
        }
    }
}