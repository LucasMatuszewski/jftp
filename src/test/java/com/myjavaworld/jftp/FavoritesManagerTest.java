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

import static org.assertj.core.api.Assertions.assertThat;

import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.crypto.SealedObject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FavoritesManagerTest {

	@TempDir
	Path tmpDir;

	@BeforeEach
	void setUp() {
		FavoritesManager.setFavoritesFile(
				tmpDir.resolve("test-favs.ser").toFile());
	}

	@Test
	void saveAndLoadEmptyList() throws Exception {
		FavoritesManager.saveFavorites(new ArrayList());
		List loaded = FavoritesManager.getFavorites();
		assertThat(loaded).isEmpty();
	}

	@Test
	void saveAndLoadOneFavorite() throws Exception {
		Favorite fav = new Favorite();
		fav.setName("My Server");
		fav.setHostName("ftp.example.com");
		fav.setPort(21);
		fav.setUser("admin");

		List favorites = new ArrayList();
		favorites.add(fav);
		FavoritesManager.saveFavorites(favorites);

		List loaded = FavoritesManager.getFavorites();
		assertThat(loaded).hasSize(1);

		Favorite retrieved = (Favorite) loaded.get(0);
		assertThat(retrieved.getName()).isEqualTo("My Server");
		assertThat(retrieved.getHostName()).isEqualTo("ftp.example.com");
		assertThat(retrieved.getPort()).isEqualTo(21);
		assertThat(retrieved.getUser()).isEqualTo("admin");
	}

	@Test
	void saveAndLoadMultipleFavorites() throws Exception {
		List favorites = new ArrayList();
		for (int i = 1; i <= 3; i++) {
			Favorite fav = new Favorite();
			fav.setName("Server " + i);
			fav.setHostName("ftp" + i + ".example.com");
			fav.setPort(21);
			fav.setUser("user" + i);
			favorites.add(fav);
		}
		FavoritesManager.saveFavorites(favorites);

		List loaded = FavoritesManager.getFavorites();
		assertThat(loaded).hasSize(3);

		for (int i = 0; i < 3; i++) {
			Favorite retrieved = (Favorite) loaded.get(i);
			assertThat(retrieved.getName()).isEqualTo("Server " + (i + 1));
			assertThat(retrieved.getHostName())
					.isEqualTo("ftp" + (i + 1) + ".example.com");
		}
	}

	@Test
	void addFavoriteIncrementsSize() throws Exception {
		FavoritesManager.saveFavorites(new ArrayList());

		Favorite fav1 = new Favorite();
		fav1.setName("First");
		fav1.setHostName("first.example.com");
		fav1.setPort(21);
		fav1.setUser("user1");
		FavoritesManager.addFavorite(fav1);

		assertThat(FavoritesManager.getFavorites()).hasSize(1);

		Favorite fav2 = new Favorite();
		fav2.setName("Second");
		fav2.setHostName("second.example.com");
		fav2.setPort(21);
		fav2.setUser("user2");
		FavoritesManager.addFavorite(fav2);

		assertThat(FavoritesManager.getFavorites()).hasSize(2);
	}

	@Test
	void getFavoritesReturnsEmptyListWhenFileDoesNotExist() throws Exception {
		// FAV_FILE points to test-favs.ser which does not exist yet
		// (no saveFavorites call was made)
		List loaded = FavoritesManager.getFavorites();
		assertThat(loaded).isEmpty();
	}

	@Test
	void savedFileContainsSealedObject() throws Exception {
		Favorite fav = new Favorite();
		fav.setName("Encrypted");
		fav.setHostName("encrypted.example.com");
		fav.setPort(21);
		fav.setUser("secret");

		List favorites = new ArrayList();
		favorites.add(fav);
		FavoritesManager.saveFavorites(favorites);

		// Read the raw object from the file — it should be a SealedObject,
		// not a plain List, confirming the data is encrypted.
		java.io.File favFile = tmpDir.resolve("test-favs.ser").toFile();
		try (ObjectInputStream ois = new ObjectInputStream(
				new FileInputStream(favFile))) {
			Object raw = ois.readObject();
			assertThat(raw).isInstanceOf(SealedObject.class);
		}
	}
}
