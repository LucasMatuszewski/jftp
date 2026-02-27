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
package com.myjavaworld.jftp;

import java.util.Locale;

import javax.swing.UIManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myjavaworld.util.SystemUtil;

/**
 * @author Sai Pullabhotla, psai [at] jMethods [dot] com
 * @version 1.0
 */
public class JFTPApplication {

	private static final Logger logger = LoggerFactory
			.getLogger(JFTPApplication.class);
	private JFTP jftp = null;

	public JFTPApplication() {
		logger.info("JFTP application starting");
		boolean isMac = SystemUtil.isMac();
		logger.info("OS detection: isMac={}, os.name={}",
				isMac, System.getProperty("os.name"));
		if (isMac) {
			System.setProperty("apple.laf.useScreenMenuBar", "true");
			System.setProperty(
					"com.apple.mrj.application.apple.menu.about.name", "JFTP");
			registerForMacOSXEvents();
			logger.info("Registered Mac OS X event handlers");
		}
		Locale locale = JFTP.prefs.getLocale();
		Locale.setDefault(locale);
		logger.info("Locale set to {}", locale);
		String lafClassName = JFTP.prefs.getLookAndFeelClassName();
		try {
			UIManager.setLookAndFeel(lafClassName);
			logger.info("Look and Feel set to {}", lafClassName);
		} catch (Exception exp) {
			logger.warn("Failed to set Look and Feel: {}", lafClassName, exp);
		}

		// SplashWindow splash = new
		// SplashWindow(JFTPUtil.getIcon("splash.gif"));
		// splash.setVisible(true);
		// try {
		// Thread.sleep(2000);
		// } catch (InterruptedException e) {
		// e.printStackTrace();
		// }
		//
		// splash.setVisible(false);
		jftp = new JFTP();
		logger.info("JFTP main window created");

		if (SystemUtil.isMac()) {
			OSXAdapter.enableFullScreenMode(jftp);
		}

		jftp.setVisible(true);
		jftp.newSession();
		logger.info("JFTP application startup complete");
	}

	public static void main(String args[]) {
		new JFTPApplication();
	}

	public void showAboutDialog() {
		if (jftp != null) {
			jftp.showAboutDialog();
		}
	}

	public void showPreferencesDialog() {
		if (jftp != null) {
			jftp.showPreferencesDialog();
		}
	}

	public void quit() {
		if (jftp != null) {
			jftp.exit();
		}
	}

	private void registerForMacOSXEvents() {
		OSXAdapter.init(this);
	}

}