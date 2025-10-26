package fr.dawan.projetlibre.services;

import java.util.Collection;

import fr.dawan.projetlibre.exceptions.NotFoundException;

/**
 * Interface générique pour les opérations CRUD sur les objets de transfert de
 * données.
 * <p>
 * Cette interface définit les opérations standard Créer, Lire, Mettre à jour,
 * Supprimer qui peuvent être implémentées par les classes de service pour gérer
 * les entités via des DTOs. Elle fournit un contrat cohérent pour la
 * manipulation de données à travers l'application.
 * </p>
 * 
 * @param <K> le type de l'identifiant (clé primaire) utilisé pour identifier de
 *            manière unique les entités
 * @param <D> le type de l'objet de transfert de données qui représente les
 *            données de l'entité
 * 
 * @author Farid
 * @version 1.0
 * @since 1.0
 */
public interface ICrudService<D, K> {

	/**
	 * Récupère toutes les entités sous forme de collection de DTOs.
	 * <p>
	 * Cette méthode retourne toutes les entités disponibles converties en leur
	 * représentation DTO. La collection peut être vide si aucune entité n'existe,
	 * mais ne doit jamais retourner null.
	 * </p>
	 * 
	 * @return une {@link Collection} de tous les DTOs, jamais null mais peut être
	 *         vide
	 */
	Collection<D> readAll();

	/**
	 * Récupère une entité unique par son identifiant.
	 * <p>
	 * Cette méthode récupère une entité en utilisant son identifiant unique et la
	 * convertit en sa représentation DTO.
	 * </p>
	 * 
	 * @param id l'identifiant unique de l'entité à récupérer, ne doit pas être null
	 * @return la représentation DTO de l'entité trouvée
	 * @throws NotFoundException        si aucune entité n'existe avec l'identifiant
	 *                                  spécifié
	 * @throws IllegalArgumentException si le paramètre id est null
	 */
	D read(K id);

	/**
	 * Crée une nouvelle entité à partir du DTO fourni.
	 * <p>
	 * Cette méthode persiste une nouvelle entité basée sur les données fournies
	 * dans le DTO. L'identifiant peut être auto-généré selon l'implémentation.
	 * </p>
	 * 
	 * @param dto le DTO contenant les données pour la nouvelle entité, ne doit pas
	 *            être null
	 * @return la représentation DTO de l'entité créée, incluant tout identifiant
	 *         généré
	 * @throws IllegalArgumentException si le paramètre dto est null ou contient des
	 *                                  données invalides
	 */
	D add(D dto);

	/**
	 * Met à jour une entité existante avec de nouvelles données du DTO fourni.
	 * <p>
	 * Cette méthode modifie une entité existante identifiée par l'id donné avec les
	 * données fournies dans le DTO. L'entité doit exister avant d'appeler cette
	 * méthode.
	 * </p>
	 * 
	 * @param id  l'identifiant unique de l'entité à mettre à jour, ne doit pas être
	 *            null
	 * @param dto le DTO contenant les données mises à jour, ne doit pas être null
	 * @return la représentation DTO de l'entité mise à jour
	 * @throws NotFoundException        si aucune entité n'existe avec l'identifiant
	 *                                  spécifié
	 * @throws IllegalArgumentException si l'un des paramètres id ou dto est null
	 */
	D edit(K id, D dto);

	/**
	 * Supprime une entité par son identifiant.
	 * <p>
	 * Cette méthode supprime une entité de la couche de persistance en utilisant
	 * son identifiant unique. L'opération est idempotente - appeler cette méthode
	 * plusieurs fois avec le même identifiant ne doit pas causer d'erreurs, même si
	 * l'entité a déjà été supprimée.
	 * </p>
	 * 
	 * @param id l'identifiant unique de l'entité à supprimer, ne doit pas être null
	 * @throws IllegalArgumentException si le paramètre id est null
	 */
	void delete(K id);

}