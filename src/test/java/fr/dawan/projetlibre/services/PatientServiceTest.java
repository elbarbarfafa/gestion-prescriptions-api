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

import fr.dawan.projetlibre.dtos.PatientDto;
import fr.dawan.projetlibre.entities.Patient;
import fr.dawan.projetlibre.exceptions.NotFoundException;
import fr.dawan.projetlibre.mappers.IMapper;
import fr.dawan.projetlibre.repositories.ConsultationRepository;
import fr.dawan.projetlibre.repositories.PatientRepository;

/**
 * Tests unitaires pour PatientService.
 * 
 * Cette classe teste toutes les fonctionnalités du service de patient
 * incluant les recherches par nom et/ou numéro de sécurité sociale avec pagination.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests du service Patient")
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private IMapper<Patient, PatientDto> patientMapper;

    @Mock
    private ConsultationRepository consultationRepository;

    @InjectMocks
    private PatientService patientService;

    private Patient patient;
    private PatientDto patientDto;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        patient = new Patient();
        patient.setNumeroSecuriteSociale("123456789012345");
        patient.setNom("MARTIN Pierre");

        patientDto = new PatientDto();
        patientDto.setNumeroSecuriteSociale("123456789012345");
        patientDto.setNom("MARTIN Pierre");

        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("Doit récupérer tous les patients")
    void testReadAll() {
        // Given
        List<Patient> patients = List.of(patient);
        List<PatientDto> patientDtos = List.of(patientDto);
        
        when(patientRepository.findAll()).thenReturn(patients);
        when(patientMapper.toDtos(patients)).thenReturn(patientDtos);

        // When
        Collection<PatientDto> result = patientService.readAll();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(patientDto));
        
        verify(patientRepository).findAll();
        verify(patientMapper).toDtos(patients);
    }

    @Test
    @DisplayName("Doit récupérer un patient par son numéro de sécurité sociale")
    void testRead() {
        // Given
        String numSecu = "123456789012345";
        when(patientRepository.findById(numSecu)).thenReturn(Optional.of(patient));
        when(patientMapper.toDto(patient)).thenReturn(patientDto);

        // When
        PatientDto result = patientService.read(numSecu);

        // Then
        assertNotNull(result);
        assertEquals(patientDto.getNumeroSecuriteSociale(), result.getNumeroSecuriteSociale());
        assertEquals(patientDto.getNom(), result.getNom());
        
        verify(patientRepository).findById(numSecu);
        verify(patientMapper).toDto(patient);
    }

    @Test
    @DisplayName("Doit lever NotFoundException quand le patient n'existe pas")
    void testReadNotFound() {
        // Given
        String numSecu = "999999999999999";
        when(patientRepository.findById(numSecu)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NotFoundException.class, () -> patientService.read(numSecu));
        
        verify(patientRepository).findById(numSecu);
        verify(patientMapper, never()).toDto(any());
    }

    @Test
    @DisplayName("Doit créer un nouveau patient")
    void testAdd() {
        // Given
        when(patientMapper.toEntity(patientDto)).thenReturn(patient);
        when(patientRepository.save(patient)).thenReturn(patient);
        when(patientMapper.toDto(patient)).thenReturn(patientDto);

        // When
        PatientDto result = patientService.add(patientDto);

        // Then
        assertNotNull(result);
        assertEquals(patientDto.getNumeroSecuriteSociale(), result.getNumeroSecuriteSociale());
        
        verify(patientMapper).toEntity(patientDto);
        verify(patientRepository).save(patient);
        verify(patientMapper).toDto(patient);
    }

    @Test
    @DisplayName("Doit mettre à jour un patient existant")
    void testEdit() {
        // Given
        String numSecu = "123456789012345";
        PatientDto updatedDto = new PatientDto();
        updatedDto.setNumeroSecuriteSociale("123456789012345");
        updatedDto.setNom("MARTIN Pierre-Louis");

        when(patientRepository.findById(numSecu)).thenReturn(Optional.of(patient));
        when(patientMapper.updateEntity(updatedDto, patient)).thenReturn(patient);
        when(patientRepository.save(patient)).thenReturn(patient);
        when(patientMapper.toDto(patient)).thenReturn(updatedDto);

        // When
        PatientDto result = patientService.edit(numSecu, updatedDto);

        // Then
        assertNotNull(result);
        assertEquals(updatedDto.getNom(), result.getNom());
        
        verify(patientRepository).findById(numSecu);
        verify(patientMapper).updateEntity(updatedDto, patient);
        verify(patientRepository).save(patient);
        verify(patientMapper).toDto(patient);
    }

    @Test
    @DisplayName("Doit supprimer un patient")
    void testDelete() {
        // Given
        String numSecu = "123456789012345";

        // When
        patientService.delete(numSecu);

        // Then
        verify(patientRepository).deleteById(numSecu);
    }

    @Test
    @DisplayName("Doit rechercher tous les patients quand paramètres vides")
    void testGetAll_AllEmpty() {
        // Given
        String nom = null;
        String numeroSecu = "";
        Page<Patient> patientPage = new PageImpl<>(List.of(patient));
        
        when(patientRepository.findAll(pageable)).thenReturn(patientPage);
        when(patientMapper.toDto(patient)).thenReturn(patientDto);

        // When
        PagedModel<PatientDto> result = patientService.getAll(nom, numeroSecu, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        
        verify(patientRepository).findAll(pageable);
        verify(patientRepository, never()).findByNumeroSecuriteSocialeContains(any(), any());
        verify(patientRepository, never()).findByNomContains(any(), any());
        verify(patientRepository, never()).findByNomOrNumeroSecuriteSociale(any(), any(), any());
    }

    @Test
    @DisplayName("Doit rechercher par numéro de sécurité sociale uniquement")
    void testGetAll_NumeroSecuOnly() {
        // Given
        String nom = "";
        String numeroSecu = "123456";
        Page<Patient> patientPage = new PageImpl<>(List.of(patient));
        
        when(patientRepository.findByNumeroSecuriteSocialeContains(numeroSecu, pageable)).thenReturn(patientPage);
        when(patientMapper.toDto(patient)).thenReturn(patientDto);

        // When
        PagedModel<PatientDto> result = patientService.getAll(nom, numeroSecu, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        
        verify(patientRepository).findByNumeroSecuriteSocialeContains(numeroSecu, pageable);
        verify(patientRepository, never()).findByNomContains(any(), any());
        verify(patientRepository, never()).findByNomOrNumeroSecuriteSociale(any(), any(), any());
    }

    @Test
    @DisplayName("Doit rechercher par nom uniquement")
    void testGetAll_NomOnly() {
        // Given
        String nom = "MARTIN";
        String numeroSecu = null;
        Page<Patient> patientPage = new PageImpl<>(List.of(patient));
        
        when(patientRepository.findByNomContains(nom, pageable)).thenReturn(patientPage);
        when(patientMapper.toDto(patient)).thenReturn(patientDto);

        // When
        PagedModel<PatientDto> result = patientService.getAll(nom, numeroSecu, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        
        verify(patientRepository).findByNomContains(nom, pageable);
        verify(patientRepository, never()).findByNumeroSecuriteSocialeContains(any(), any());
        verify(patientRepository, never()).findByNomOrNumeroSecuriteSociale(any(), any(), any());
    }

    @Test
    @DisplayName("Doit rechercher par nom OU numéro de sécurité sociale")
    void testGetAll_Both() {
        // Given
        String nom = "MARTIN";
        String numeroSecu = "123456";
        Page<Patient> patientPage = new PageImpl<>(List.of(patient));
        
        when(patientRepository.findByNomOrNumeroSecuriteSociale(nom, numeroSecu, pageable)).thenReturn(patientPage);
        when(patientMapper.toDto(patient)).thenReturn(patientDto);

        // When
        PagedModel<PatientDto> result = patientService.getAll(nom, numeroSecu, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        
        verify(patientRepository).findByNomOrNumeroSecuriteSociale(nom, numeroSecu, pageable);
        verify(patientRepository, never()).findByNumeroSecuriteSocialeContains(any(), any());
        verify(patientRepository, never()).findByNomContains(any(), any());
    }

    @Test
    @DisplayName("Doit retourner une page vide quand aucun patient ne correspond aux critères")
    void testGetAll_EmptyResult() {
        // Given
        String nom = "INEXISTANT";
        String numeroSecu = "";
        Page<Patient> emptyPage = new PageImpl<>(List.of());
        
        when(patientRepository.findByNomContains(nom, pageable)).thenReturn(emptyPage);

        // When
        PagedModel<PatientDto> result = patientService.getAll(nom, numeroSecu, pageable);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getContent().size());
        
        verify(patientRepository).findByNomContains(nom, pageable);
    }

    @Test
    @DisplayName("Doit gérer les chaînes avec espaces pour les paramètres vides")
    void testGetAll_WhitespaceHandling() {
        // Given
        String nom = "   ";
        String numeroSecu = "\t\n";
        Page<Patient> patientPage = new PageImpl<>(List.of(patient));
        
        when(patientRepository.findAll(pageable)).thenReturn(patientPage);
        when(patientMapper.toDto(patient)).thenReturn(patientDto);

        // When
        PagedModel<PatientDto> result = patientService.getAll(nom, numeroSecu, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        
        verify(patientRepository).findAll(pageable);
    }
}