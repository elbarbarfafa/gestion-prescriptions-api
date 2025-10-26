package fr.dawan.projetlibre.storage;

import org.springframework.web.multipart.MultipartFile;

public interface IStorageService {

	/**
	 * Créer les répertoires nécessaires pour stocker les fichiers.
	 */
	void init();

	/**
	 * Stocke le fichier dans le système de fichiers et retourne son chemin d'accès.
	 * 
	 * @param file - Le fichier à stocker
	 * @return Le chemin d'accès du fichier stocké
	 */
	String store(MultipartFile file);

}