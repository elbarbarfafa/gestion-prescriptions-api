package fr.dawan.projetlibre.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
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
import org.springframework.web.multipart.MultipartFile;

import fr.dawan.projetlibre.dtos.ConsultationDto;
import fr.dawan.projetlibre.entities.Consultation;
import fr.dawan.projetlibre.entities.Medecin;
import fr.dawan.projetlibre.entities.Patient;
import fr.dawan.projetlibre.exceptions.NotFoundException;
import fr.dawan.projetlibre.mappers.IMapper;
import fr.dawan.projetlibre.repositories.ConsultationRepository;
import fr.dawan.projetlibre.storage.IStorageService;

/**
 * Tests unitaires pour ConsultationServiceImpl.
 * 
 * Cette classe teste toutes les fonctionnalités du service de consultation
 * en utilisant des mocks pour isoler la logique métier.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests du service Consultation")
class ConsultationServiceImplTest {

    @Mock
    private ConsultationRepository consultationRepository;

    @Mock
    private IMapper<Consultation, ConsultationDto> consultationMapper;

    @Mock
    private IStorageService storageService;

    @Mock
    private MultipartFile multipartFile;

    @InjectMocks
    private ConsultationServiceImpl consultationService;

    private Consultation consultation;
    private ConsultationDto consultationDto;
    private Medecin medecin;
    private Patient patient;

    @BeforeEach
    void setUp() {
        // Initialisation des objets de test
        medecin = new Medecin();
        medecin.setMatricule("MED001");
        medecin.setNom("Dr. Martin DUBOIS");

        patient = new Patient();
        patient.setNumeroSecuriteSociale("123456789012345");
        patient.setNom("MARTIN Pierre");

        consultation = new Consultation();
        consultation.setNumero(1);
        consultation.setDate(LocalDateTime.of(2024, 1, 15, 9, 30));
        consultation.setMedecin(medecin);
        consultation.setPatient(patient);

        consultationDto = new ConsultationDto();
        consultationDto.setNumero(1);
        consultationDto.setDate(LocalDateTime.of(2024, 1, 15, 9, 30));
        consultationDto.setMedecinMatricule("MED001");
        consultationDto.setPatientNumeroSecuriteSociale("123456789012345");
    }

    @Test
    @DisplayName("Doit récupérer toutes les consultations")
    void testReadAll() {
        // Given
        List<Consultation> consultations = List.of(consultation);
        List<ConsultationDto> consultationDtos = List.of(consultationDto);
        
        when(consultationRepository.findAll()).thenReturn(consultations);
        when(consultationMapper.toDtos(consultations)).thenReturn(consultationDtos);

        // When
        Collection<ConsultationDto> result = consultationService.readAll();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(consultationDto));
        
        verify(consultationRepository).findAll();
        verify(consultationMapper).toDtos(consultations);
    }

    @Test
    @DisplayName("Doit récupérer une consultation par son ID")
    void testRead() {
        // Given
        Integer id = 1;
        when(consultationRepository.findById(id)).thenReturn(Optional.of(consultation));
        when(consultationMapper.toDto(consultation)).thenReturn(consultationDto);

        // When
        ConsultationDto result = consultationService.read(id);

        // Then
        assertNotNull(result);
        assertEquals(consultationDto.getNumero(), result.getNumero());
        assertEquals(consultationDto.getMedecinMatricule(), result.getMedecinMatricule());
        
        verify(consultationRepository).findById(id);
        verify(consultationMapper).toDto(consultation);
    }

    @Test
    @DisplayName("Doit lever NotFoundException quand la consultation n'existe pas")
    void testReadNotFound() {
        // Given
        Integer id = 999;
        when(consultationRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NotFoundException.class, () -> consultationService.read(id));
        
        verify(consultationRepository).findById(id);
        verify(consultationMapper, never()).toDto(any());
    }

    @Test
    @DisplayName("Doit créer une nouvelle consultation")
    void testAdd() {
        // Given
        when(consultationMapper.toEntity(consultationDto)).thenReturn(consultation);
        when(consultationRepository.save(consultation)).thenReturn(consultation);
        when(consultationMapper.toDto(consultation)).thenReturn(consultationDto);

        // When
        ConsultationDto result = consultationService.add(consultationDto);

        // Then
        assertNotNull(result);
        assertEquals(consultationDto.getNumero(), result.getNumero());
        
        verify(consultationMapper).toEntity(consultationDto);
        verify(consultationRepository).save(consultation);
        verify(consultationMapper).toDto(consultation);
    }

    @Test
    @DisplayName("Doit mettre à jour une consultation existante")
    void testEdit() {
        // Given
        Integer id = 1;
        ConsultationDto updatedDto = new ConsultationDto();
        updatedDto.setDate(LocalDateTime.of(2024, 1, 16, 10, 0));
        updatedDto.setMedecinMatricule("MED002");
        updatedDto.setPatientNumeroSecuriteSociale("123456789012345");

        when(consultationRepository.findById(id)).thenReturn(Optional.of(consultation));
        when(consultationMapper.updateEntity(updatedDto, consultation)).thenReturn(consultation);
        when(consultationRepository.save(consultation)).thenReturn(consultation);
        when(consultationMapper.toDto(consultation)).thenReturn(updatedDto);

        // When
        ConsultationDto result = consultationService.edit(id, updatedDto);

        // Then
        assertNotNull(result);
        assertEquals(updatedDto.getMedecinMatricule(), result.getMedecinMatricule());
        
        verify(consultationRepository).findById(id);
        verify(consultationMapper).updateEntity(updatedDto, consultation);
        verify(consultationRepository).save(consultation);
        verify(consultationMapper).toDto(consultation);
    }

    @Test
    @DisplayName("Doit supprimer une consultation")
    void testDelete() {
        // Given
        Integer id = 1;

        // When
        consultationService.delete(id);

        // Then
        verify(consultationRepository).deleteById(id);
    }

    @Test
    @DisplayName("Doit récupérer les consultations d'un patient avec pagination")
    void testFindByPatientNumeroSecurite() {
        // Given
        String numSecu = "123456789012345";
        Pageable pageable = PageRequest.of(0, 10);
        Page<Consultation> consultationPage = new PageImpl<>(List.of(consultation));
        
        when(consultationRepository.findByPatientNumeroSecuriteSociale(numSecu, pageable))
                .thenReturn(consultationPage);
        when(consultationMapper.toDto(consultation)).thenReturn(consultationDto);

        // When
        PagedModel<ConsultationDto> result = consultationService.findByPatientNumeroSecurite(numSecu, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        
        verify(consultationRepository).findByPatientNumeroSecuriteSociale(numSecu, pageable);
    }

    @Test
    @DisplayName("Doit ajouter un document à une consultation")
    void testSetDocument() throws Exception {
        // Given
        Integer numero = 1;
        String filePath = "/uploads/document.pdf";
        String fileName = "document.pdf";
        String contentType = "application/pdf";
        
        when(multipartFile.getOriginalFilename()).thenReturn(fileName);
        when(multipartFile.getContentType()).thenReturn(contentType);
        when(storageService.store(multipartFile)).thenReturn(filePath);
        when(consultationRepository.findById(numero)).thenReturn(Optional.of(consultation));
        when(consultationRepository.save(consultation)).thenReturn(consultation);
        when(consultationMapper.toDto(consultation)).thenReturn(consultationDto);

        // When
        ConsultationDto result = consultationService.setDocument(numero, multipartFile);

        // Then
        assertNotNull(result);
        assertEquals(filePath, consultation.getDocumentPath());
        assertEquals(fileName, consultation.getDocumentName());
        assertEquals(contentType, consultation.getDocumentType());
        
        verify(storageService).store(multipartFile);
        verify(consultationRepository).findById(numero);
        verify(consultationRepository).save(consultation);
        verify(consultationMapper).toDto(consultation);
    }

    @Test
    @DisplayName("Doit lever NotFoundException lors de l'ajout d'un document à une consultation inexistante")
    void testSetDocumentNotFound() {
        // Given
        Integer numero = 999;
        when(consultationRepository.findById(numero)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NotFoundException.class, 
                () -> consultationService.setDocument(numero, multipartFile));
        
    }
}