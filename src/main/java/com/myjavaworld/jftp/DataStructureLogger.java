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

import java.util.Arrays;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility class for logging the exact state of key data structures at DEBUG
 * level. Used at load/save boundaries to verify data integrity during refactors.
 *
 * All methods are no-ops when DEBUG is disabled, so there is zero production
 * overhead.
 */
public final class DataStructureLogger {

	private static final Logger logger = LoggerFactory
			.getLogger(DataStructureLogger.class);

	private DataStructureLogger() {
	}

	/**
	 * Logs every field of the given JFTPPreferences instance at DEBUG level.
	 *
	 * @param prefs the preferences to log
	 * @param context a label describing when this snapshot was taken (e.g.
	 *            "after load", "before save")
	 */
	public static void logPreferences(JFTPPreferences prefs, String context) {
		if (!logger.isDebugEnabled() || prefs == null) {
			return;
		}
		logger.debug("=== JFTPPreferences [{}] ===", context);
		logger.debug("  locale={}", prefs.getLocale());
		logger.debug("  laf={}", prefs.getLookAndFeelClassName());
		logger.debug("  theme={}", prefs.getTheme());
		logger.debug("  localDirectory={}", prefs.getLocalDirectory());
		logger.debug("  email={}", prefs.getEmail());
		logger.debug("  client={}", prefs.getClient());
		logger.debug("  listParser={}", prefs.getListParser());
		logger.debug("  timeout={}", prefs.getTimeout());
		logger.debug("  bufferSize={}", prefs.getBufferSize());
		logger.debug("  dateFormat={}", prefs.getDateFormat());
		logger.debug("  timeFormat={}", prefs.getTimeFormat());
		logger.debug("  defaultTransferType={}", prefs.getDefaultTransferType());
		Map transferTypes = prefs.getTransferTypes();
		logger.debug("  transferTypes.size={}",
				transferTypes != null ? transferTypes.size() : "null");
		logger.debug("  passive={}", prefs.isPassive());
		logger.debug("  useJavaWindows={}", prefs.getUseJavaWindows());
		logger.debug("  toolBarType={}", prefs.getToolBarType());
		logger.debug("  serverCertificateStore={}",
				prefs.getServerCertificateStore());
		logger.debug("  clientCertificateStore={}",
				prefs.getClientCertificateStore());
		// Do NOT log passwords/keys - only log whether they are set
		logger.debug("  serverCertificateStorePassword.length={}",
				prefs.getServerCertificateStorePassword() != null
						? prefs.getServerCertificateStorePassword().length
						: "null");
		logger.debug("  clientCertificateStorePassword.length={}",
				prefs.getClientCertificateStorePassword() != null
						? prefs.getClientCertificateStorePassword().length
						: "null");
		logger.debug("  useProxy={}", prefs.isUseProxy());
		logger.debug("  proxyHost={}", prefs.getProxyHost());
		logger.debug("  proxyPort={}", prefs.getProxyPort());
		logger.debug("  proxyUser={}", prefs.getProxyUser());
		logger.debug("  proxyPassword.length={}",
				prefs.getProxyPassword() != null
						? prefs.getProxyPassword().length
						: "null");
		logger.debug("  sslUsage={}", prefs.getSSLUsage());
		logger.debug("  implicitSSLPort={}", prefs.getImplicitSSLPort());
		logger.debug("  dataChannelUnencrypted={}",
				prefs.isDataChannelUnencrypted());
		logger.debug("  windowBounds={}", prefs.getWindowBounds());
		logger.debug("  licenseAgreed={}", prefs.isLicenseAgreed());
		logger.debug("  licenseAgreedForVersion={}",
				prefs.getLicenseAgreedForVersion());
		logger.debug("  checkForUpdates={}", prefs.getCheckForUpdates());
		logger.debug("=== End JFTPPreferences [{}] ===", context);
	}

	/**
	 * Logs every field of the given RemoteHost instance at DEBUG level.
	 *
	 * @param host the remote host to log
	 * @param context a label describing when this snapshot was taken
	 */
	public static void logRemoteHost(RemoteHost host, String context) {
		if (!logger.isDebugEnabled() || host == null) {
			return;
		}
		logger.debug("=== RemoteHost [{}] ===", context);
		logger.debug("  name={}", host.getName());
		logger.debug("  hostName={}", host.getHostName());
		logger.debug("  port={}", host.getPort());
		logger.debug("  user={}", host.getUser());
		// Do NOT log password value - only log whether it is set
		logger.debug("  password.length={}",
				host.getPassword() != null ? host.getPassword().length() : "null");
		logger.debug("  account={}", host.getAccount());
		logger.debug("  ftpClientClassName={}", host.getFTPClientClassName());
		logger.debug("  listParserClassName={}", host.getListParserClassName());
		logger.debug("  passive={}", host.isPassive());
		logger.debug("  commands={}", host.getCommands() != null
				? Arrays.toString(host.getCommands()) : "null");
		logger.debug("  initialLocalDirectory={}",
				host.getInitialLocalDirectory());
		logger.debug("  initialRemoteDirectory={}",
				host.getInitialRemoteDirectory());
		logger.debug("  sslUsage={}", host.getSSLUsage());
		logger.debug("  dataChannelUnencrypted={}",
				host.isDataChannelUnencrypted());
		logger.debug("  implicitSSLPort={}", host.getImplicitSSLPort());
		logger.debug("=== End RemoteHost [{}] ===", context);
	}

	/**
	 * Logs a Favorite instance. Since Favorite extends RemoteHost with no
	 * additional fields, this delegates to logRemoteHost.
	 *
	 * @param favorite the favorite to log
	 * @param context a label describing when this snapshot was taken
	 */
	public static void logFavorite(Favorite favorite, String context) {
		if (!logger.isDebugEnabled() || favorite == null) {
			return;
		}
		logger.debug("=== Favorite [{}] (extends RemoteHost) ===", context);
		logRemoteHost(favorite, context);
	}
}
