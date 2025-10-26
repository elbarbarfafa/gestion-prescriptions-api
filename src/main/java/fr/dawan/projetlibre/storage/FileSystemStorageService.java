package fr.dawan.projetlibre.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import fr.dawan.projetlibre.exceptions.StorageException;

@Service
public class FileSystemStorageService implements IStorageService {

	private final Path rootLocation;

	public FileSystemStorageService(StorageProperties properties) {
		if (properties.getLocation().trim().isEmpty()) {
			throw new StorageException("File upload location can not be Empty.");
		}
		this.rootLocation = Paths.get(properties.getLocation());
	}

	@Override
	public String store(MultipartFile file) {
		try {
			if (file.isEmpty()) {
				throw new StorageException("Failed to store empty file.");
			}			
			// Cela permet de générer un UUID pour compléter le nom du fichier et de ce
			// fait, rendre le nom unique.
			String randomUUID = UUID.randomUUID().toString();
			while (!Files.notExists(Path.of(String.join("_", file.getOriginalFilename(), randomUUID)))) {
				randomUUID = UUID.randomUUID().toString();
			}
			Path destinationFile = this.rootLocation
					.resolve(Paths.get(String.join("_", file.getOriginalFilename(), randomUUID))).normalize()
					.toAbsolutePath();
			if (!destinationFile.getParent().equals(this.rootLocation.toAbsolutePath())) {
				// Check de sécurité
				throw new StorageException("Cannot store file outside current directory.");
			}
			try (InputStream inputStream = file.getInputStream()) {
				Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
			}
			return destinationFile.toString();
		} catch (IOException e) {
			throw new StorageException("Failed to store file.", e);
		}
	}

	@Override
	public void init() {
		try {
			Files.createDirectories(rootLocation);
		} catch (IOException e) {
			throw new StorageException("Could not initialize storage", e);
		}
	}

}
