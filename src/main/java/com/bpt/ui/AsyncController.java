package com.bpt.ui;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bpt.service.AsyncService;

@RestController
public class AsyncController {
	 @Autowired
	    private AsyncService asyncService;

	    @GetMapping("/open/something")
	    public String something() {
	        int count = 10;
	        for (int i = 0; i < count; i++) {
	            asyncService.doSomething("index = " + i);
	        }
	        
	        return "success";
	    }
}


