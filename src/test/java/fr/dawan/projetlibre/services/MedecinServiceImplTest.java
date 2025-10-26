package fr.dawan.projetlibre.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;

import fr.dawan.projetlibre.dtos.MedecinDto;
import fr.dawan.projetlibre.entities.Medecin;
import fr.dawan.projetlibre.exceptions.NotFoundException;
import fr.dawan.projetlibre.mappers.IMapper;
import fr.dawan.projetlibre.repositories.MedecinRepository;

/**
 * Tests unitaires pour MedecinServiceImpl.
 * 
 * Cette classe teste toutes les fonctionnalités du service de médecin
 * incluant les recherches par matricule et/ou nom avec pagination.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests du service Médecin")
class MedecinServiceImplTest {

    @Mock
    private MedecinRepository medecinRepository;

    @Mock
    private IMapper<Medecin, MedecinDto> medecinMapper;

    @InjectMocks
    private MedecinServiceImpl medecinService;

    private Medecin medecin;
    private MedecinDto medecinDto;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        medecin = new Medecin();
        medecin.setMatricule("MED001");
        medecin.setNom("Dr. Martin DUBOIS");

        medecinDto = new MedecinDto();
        medecinDto.setMatricule("MED001");
        medecinDto.setNom("Dr. Martin DUBOIS");

        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("Doit récupérer tous les médecins")
    void testReadAll() {
        // Given
        List<Medecin> medecins = List.of(medecin);
        List<MedecinDto> medecinDtos = List.of(medecinDto);
        
        when(medecinRepository.findAll()).thenReturn(medecins);
        when(medecinMapper.toDtos(medecins)).thenReturn(medecinDtos);

        // When
        Collection<MedecinDto> result = medecinService.readAll();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(medecinDto));
        
        verify(medecinRepository).findAll();
        verify(medecinMapper).toDtos(medecins);
    }

    @Test
    @DisplayName("Doit récupérer un médecin par son matricule")
    void testRead() {
        // Given
        String matricule = "MED001";
        when(medecinRepository.findById(matricule)).thenReturn(Optional.of(medecin));
        when(medecinMapper.toDto(medecin)).thenReturn(medecinDto);

        // When
        MedecinDto result = medecinService.read(matricule);

        // Then
        assertNotNull(result);
        assertEquals(medecinDto.getMatricule(), result.getMatricule());
        assertEquals(medecinDto.getNom(), result.getNom());
        
        verify(medecinRepository).findById(matricule);
        verify(medecinMapper).toDto(medecin);
    }

    @Test
    @DisplayName("Doit lever NotFoundException quand le médecin n'existe pas")
    void testReadNotFound() {
        // Given
        String matricule = "INEXISTANT";
        when(medecinRepository.findById(matricule)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NotFoundException.class, () -> medecinService.read(matricule));
        
        verify(medecinRepository).findById(matricule);
        verify(medecinMapper, never()).toDto(any());
    }

    @Test
    @DisplayName("Doit créer un nouveau médecin")
    void testAdd() {
        // Given
        when(medecinMapper.toEntity(medecinDto)).thenReturn(medecin);
        when(medecinRepository.save(medecin)).thenReturn(medecin);
        when(medecinMapper.toDto(medecin)).thenReturn(medecinDto);

        // When
        MedecinDto result = medecinService.add(medecinDto);

        // Then
        assertNotNull(result);
        assertEquals(medecinDto.getMatricule(), result.getMatricule());
        
        verify(medecinMapper).toEntity(medecinDto);
        verify(medecinRepository).save(medecin);
        verify(medecinMapper).toDto(medecin);
    }

    @Test
    @DisplayName("Doit mettre à jour un médecin existant")
    void testEdit() {
        // Given
        String matricule = "MED001";
        MedecinDto updatedDto = new MedecinDto();
        updatedDto.setMatricule("MED001");
        updatedDto.setNom("Dr. Sophie BERNARD");

        when(medecinRepository.findById(matricule)).thenReturn(Optional.of(medecin));
        when(medecinMapper.updateEntity(updatedDto, medecin)).thenReturn(medecin);
        when(medecinRepository.save(medecin)).thenReturn(medecin);
        when(medecinMapper.toDto(medecin)).thenReturn(updatedDto);

        // When
        MedecinDto result = medecinService.edit(matricule, updatedDto);

        // Then
        assertNotNull(result);
        assertEquals(updatedDto.getNom(), result.getNom());
        
        verify(medecinRepository).findById(matricule);
        verify(medecinMapper).updateEntity(updatedDto, medecin);
        verify(medecinRepository).save(medecin);
        verify(medecinMapper).toDto(medecin);
    }

    @Test
    @DisplayName("Doit supprimer un médecin")
    void testDelete() {
        // Given
        String matricule = "MED001";

        // When
        medecinService.delete(matricule);

        // Then
        verify(medecinRepository).deleteById(matricule);
    }

    @Test
    @DisplayName("Doit rechercher par matricule et nom - tous les médecins quand paramètres vides")
    void testGetByNumeroMatriculeOuNom_AllEmpty() {
        // Given
        String matricule = null;
        String nom = "";
        Page<Medecin> medecinPage = new PageImpl<>(List.of(medecin));
        
        when(medecinRepository.findAll(pageable)).thenReturn(medecinPage);
        when(medecinMapper.toDto(medecin)).thenReturn(medecinDto);

        // When
        PagedModel<MedecinDto> result = medecinService.getByNumeroMatriculeOuNom(matricule, nom, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        
        verify(medecinRepository).findAll(pageable);
        verify(medecinRepository, never()).findByMatriculeContains(any(), any());
        verify(medecinRepository, never()).findByNomContaining(any(), any());
        verify(medecinRepository, never()).findByNomContainsOrMatriculeContains(any(), any(), any());
    }

    @Test
    @DisplayName("Doit rechercher par matricule uniquement")
    void testGetByNumeroMatriculeOuNom_MatriculeOnly() {
        // Given
        String matricule = "MED001";
        String nom = "";
        Page<Medecin> medecinPage = new PageImpl<>(List.of(medecin));
        
        when(medecinRepository.findByMatriculeContains(matricule, pageable)).thenReturn(medecinPage);
        when(medecinMapper.toDto(medecin)).thenReturn(medecinDto);

        // When
        PagedModel<MedecinDto> result = medecinService.getByNumeroMatriculeOuNom(matricule, nom, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        
        verify(medecinRepository).findByMatriculeContains(matricule, pageable);
        verify(medecinRepository, never()).findByNomContaining(any(), any());
        verify(medecinRepository, never()).findByNomContainsOrMatriculeContains(any(), any(), any());
    }

    @Test
    @DisplayName("Doit rechercher par nom uniquement")
    void testGetByNumeroMatriculeOuNom_NomOnly() {
        // Given
        String matricule = null;
        String nom = "DUBOIS";
        Page<Medecin> medecinPage = new PageImpl<>(List.of(medecin));
        
        when(medecinRepository.findByNomContaining(nom, pageable)).thenReturn(medecinPage);
        when(medecinMapper.toDto(medecin)).thenReturn(medecinDto);

        // When
        PagedModel<MedecinDto> result = medecinService.getByNumeroMatriculeOuNom(matricule, nom, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        
        verify(medecinRepository).findByNomContaining(nom, pageable);
        verify(medecinRepository, never()).findByMatriculeContains(any(), any());
        verify(medecinRepository, never()).findByNomContainsOrMatriculeContains(any(), any(), any());
    }

    @Test
    @DisplayName("Doit rechercher par nom OU matricule")
    void testGetByNumeroMatriculeOuNom_Both() {
        // Given
        String matricule = "MED001";
        String nom = "DUBOIS";
        Page<Medecin> medecinPage = new PageImpl<>(List.of(medecin));
        
        when(medecinRepository.findByNomContainsOrMatriculeContains(nom, matricule, pageable)).thenReturn(medecinPage);
        when(medecinMapper.toDto(medecin)).thenReturn(medecinDto);

        // When
        PagedModel<MedecinDto> result = medecinService.getByNumeroMatriculeOuNom(matricule, nom, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        
        verify(medecinRepository).findByNomContainsOrMatriculeContains(nom, matricule, pageable);
        verify(medecinRepository, never()).findByMatriculeContains(any(), any());
        verify(medecinRepository, never()).findByNomContaining(any(), any());
    }

    @Test
    @DisplayName("Doit retourner une page vide quand aucun médecin ne correspond aux critères")
    void testGetByNumeroMatriculeOuNom_EmptyResult() {
        // Given
        String matricule = "INEXISTANT";
        String nom = "";
        Page<Medecin> emptyPage = new PageImpl<>(List.of());
        
        when(medecinRepository.findByMatriculeContains(matricule, pageable)).thenReturn(emptyPage);

        // When
        PagedModel<MedecinDto> result = medecinService.getByNumeroMatriculeOuNom(matricule, nom, pageable);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getContent().size());
        
        verify(medecinRepository).findByMatriculeContains(matricule, pageable);
    }
}