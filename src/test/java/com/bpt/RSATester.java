package com.bpt;

import com.bpt.util.RSAUtils;

public class RSATester {

	static void test() throws Exception {

		String source = "这是一行没有任何意义的文字，你看完了等于没看，不是吗？";
		String entext = RSAUtils.encrypt(source);
		String plaintext = RSAUtils.decrypt(entext);
	}

}
