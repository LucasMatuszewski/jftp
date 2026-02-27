/*
 * Copyright 2012 jMethods, Inc. 
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *      http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.myjavaworld.jftp.ssl;

import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;

import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myjavaworld.jftp.JFTP;

/**
 * @author Sai Pullabhotla, psai [at] jMethods [dot] com
 * 
 *         To change the template for this generated type comment go to
 *         Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
public class JFTPSSLContext {

	private static final Logger logger = LoggerFactory
			.getLogger(JFTPSSLContext.class);

	public static SSLContext getSSLContext(JFTP jftp, String hostName)
			throws KeyManagementException, KeyStoreException,
			NoSuchAlgorithmException, UnrecoverableKeyException {
		logger.info("Creating SSL context for host={}", hostName);
		SSLContext ctx = SSLContext.getInstance("SSL");
		ctx.init(new KeyManager[] { new JFTPKeyManager() },
				new TrustManager[] { new JFTPTrustManager(jftp, hostName) },
				null);
		logger.info("SSL context created successfully for host={}", hostName);
		return ctx;
	}
}
