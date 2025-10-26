package fr.dawan.projetlibre.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties("storage")
@Component
public class StorageProperties {

	/*
	 * Chemin de stockage des fichiers
	 */
	private String location = "P:\\Perso\\Etudes\\Mastère Expert IT\\Mastère II\\Projets\\CC-AIBD-10-ProjetLibre-SpringBoot-Individuel\\projetlibre\\storage-repo";

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}
}