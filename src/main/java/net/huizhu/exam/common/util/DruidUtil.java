package net.huizhu.exam.common.util;

import com.alibaba.druid.filter.config.ConfigTools;

public class DruidUtil {

	public static void main(String[] args) throws Exception {
		String password = "hzyjy_test";
		System.out.println(ConfigTools.encrypt(password));
		System.out.println(ConfigTools.decrypt(""));
	}

}