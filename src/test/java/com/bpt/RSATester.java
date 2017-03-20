package com.bpt;

import com.bpt.util.RSAUtils;

public class RSATester {


	

	public static void main(String[] args) throws Exception {
		test();
	}

	static void test() throws Exception {
		
		System.err.println("公钥加密——私钥解密");
		String source = "这是一行没有任何意义的文字，你看完了等于没看，不是吗？";
		System.out.println("\r加密前文字：\r\n" + source);
		 String entext = RSAUtils.encrypt(source);
		System.out.println("加密后文字：\r\n" +  entext);
		String plaintext = RSAUtils.decrypt(entext);
	
		System.out.println("解密后文字: \r\n" + plaintext);
	}


}
